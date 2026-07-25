package yc.ycqin.doth.mixins.tsw;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectilePullball;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntitySRPProjectile;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yc.ycqin.doth.common.Iplayer.IPlayerPullball;
import yc.ycqin.doth.common.Iplayer.IPlayerPuller;
import yc.ycqin.doth.common.capability.PlayerPuller;
import yc.ycqin.doth.event.CapabilityHandler;
import yc.ycqin.doth.network.MessagePullBeam;
import yc.ycqin.doth.network.NetworkHandler;

import java.util.List;

@Mixin(EntityProjectilePullball.class)
public abstract class MixinEntityProjectilePullball extends EntitySRPProjectile implements IPlayerPullball {

    @Shadow(remap = false)
    private void setWebsAround() {}


    @Unique
    private static final DataParameter<Integer> PLAYER_SHOOTER_ID =
            EntityDataManager.createKey(EntityProjectilePullball.class, DataSerializers.VARINT);
    @Unique
    private static final DataParameter<Integer> PULL_TARGET_ID =
            EntityDataManager.createKey(EntityProjectilePullball.class, DataSerializers.VARINT);

    @Unique
    private EntityPlayer playerShooter = null;
    @Unique
    private EntityLivingBase pullingTarget = null;
    @Unique
    private int pullTicks = 0;
    @Unique
    private boolean isPulling = false;
    @Unique
    private boolean dataManagerReady = false;

    @Shadow(remap = false)
    protected abstract void func_70227_a(RayTraceResult result);

    public MixinEntityProjectilePullball(World worldIn) {
        super(worldIn);
    }

    @Inject(method = "func_70088_a", at = @At("RETURN"), remap = false)
    private void onEntityInit(CallbackInfo ci) {
        EntityDataManager manager = ((EntityProjectilePullball)(Object)this).getDataManager();
        manager.register(PLAYER_SHOOTER_ID, 0);
        manager.register(PULL_TARGET_ID, 0);
        this.dataManagerReady = true;
        // 同步暂存的发射者和目标
        if (this.playerShooter != null) {
            setPlayerShooter(this.playerShooter);
        }
        if (this.pullingTarget != null) {
            setPullingTarget(this.pullingTarget);
        }
    }

    @Override
    public void setPlayerShooter(EntityPlayer player) {
        this.playerShooter = player;
        if (!((EntityProjectilePullball)(Object)this).world.isRemote && dataManagerReady) {
            ((EntityProjectilePullball)(Object)this).getDataManager().set(PLAYER_SHOOTER_ID, player.getEntityId());
        }
    }

    @Override
    public EntityPlayer getPlayerShooter() {
        if (this.playerShooter == null && ((EntityProjectilePullball)(Object)this).world.isRemote && dataManagerReady) {
            int id = ((EntityProjectilePullball)(Object)this).getDataManager().get(PLAYER_SHOOTER_ID);
            if (id != 0) {
                Entity e = ((EntityProjectilePullball)(Object)this).world.getEntityByID(id);
                if (e instanceof EntityPlayer) this.playerShooter = (EntityPlayer) e;
            }
        }
        return this.playerShooter;
    }

    @Override
    public void setPullingTarget(EntityLivingBase target) {
        this.pullingTarget = target;
        if (!((EntityProjectilePullball)(Object)this).world.isRemote && dataManagerReady) {
            ((EntityProjectilePullball)(Object)this).getDataManager().set(PULL_TARGET_ID, target.getEntityId());
        }
    }

    @Override
    public EntityLivingBase getPullingTarget() {
        if (this.pullingTarget == null && ((EntityProjectilePullball)(Object)this).world.isRemote && dataManagerReady) {
            int id = ((EntityProjectilePullball)(Object)this).getDataManager().get(PULL_TARGET_ID);
            if (id != 0) {
                Entity e = ((EntityProjectilePullball)(Object)this).world.getEntityByID(id);
                if (e instanceof EntityLivingBase) this.pullingTarget = (EntityLivingBase) e;
            }
        }
        return this.pullingTarget;
    }

    @Override
    public boolean isPulling() {
        return this.isPulling;
    }

    @Inject(method = "func_70227_a", at = @At("HEAD"), cancellable = true, remap = false)
    private void onImpact(RayTraceResult result, CallbackInfo ci) {
        World world = ((EntityProjectilePullball)(Object)this).world;
        if (world.isRemote) return;
        EntityPlayer shooter = getPlayerShooter();
        if (shooter == null) return;

        // 命中发射者本人：忽略
        if (result.entityHit == shooter) {
            ci.cancel();
            return;
        }

        // 命中其他实体
        if (result.entityHit instanceof EntityLivingBase) {
            EntityLivingBase target = (EntityLivingBase) result.entityHit;
            if (!(target instanceof EntityParasiteBase) && target != shooter) {
                IPlayerPuller puller = shooter.getCapability(CapabilityHandler.PLAYER_PULLER, null);
                if (puller != null) {
                    puller.setRemainingTicks(60);
                    puller.setPullingTarget(target);
                    // 持续3秒
                    if (puller instanceof PlayerPuller) {
                        ((PlayerPuller) puller)
                                .setSyncedTargetId(target.getEntityId());
                    }

                    NetworkHandler.INSTANCE.sendTo(
                            new MessagePullBeam(
                                    shooter.getEntityId(),
                                    target.getEntityId(),
                                    60
                            ),
                            (EntityPlayerMP) shooter
                    );
                    NetworkHandler.INSTANCE.sendToAllTracking(
                            new MessagePullBeam(
                                    shooter.getEntityId(),
                                    target.getEntityId(),
                                    60
                            ),
                            shooter
                    );
                }
            }
            // 弹射物击中后消失（不需要再存在）
            setDead();
            ci.cancel();
        }
        // 命中方块：生成蜘蛛网并消失（原逻辑）
        else if (result.typeOfHit == RayTraceResult.Type.BLOCK) {
            setWebsAround();
            setDead();
            ci.cancel();
        }
    }

    @Inject(method = "func_70071_h_", at = @At("HEAD"), cancellable = true, remap = false)
    private void onUpdate(CallbackInfo ci) {
        EntityPlayer shooter = getPlayerShooter();
        if (shooter == null) return; // 非玩家发射，保持原逻辑

        ci.cancel();
        World world = ((EntityProjectilePullball)(Object)this).world;
        if (world.isRemote) {
            // 客户端可添加粒子效果（可选）
            return;
        }

        // 匀速移动（加速度为0）
        ((EntityProjectilePullball)(Object)this).posX += ((EntityProjectilePullball)(Object)this).motionX;
        ((EntityProjectilePullball)(Object)this).posY += ((EntityProjectilePullball)(Object)this).motionY;
        ((EntityProjectilePullball)(Object)this).posZ += ((EntityProjectilePullball)(Object)this).motionZ;

        // 更新边界框
        ((EntityProjectilePullball)(Object)this).setPosition(((EntityProjectilePullball)(Object)this).posX, ((EntityProjectilePullball)(Object)this).posY, ((EntityProjectilePullball)(Object)this).posZ);

        AxisAlignedBB aabb = ((EntityProjectilePullball)(Object)this).getEntityBoundingBox();
        List<EntityLivingBase> entities = world.getEntitiesWithinAABB(EntityLivingBase.class, aabb, e -> e != shooter);
        if (!entities.isEmpty()) {
            EntityLivingBase hit = entities.get(0);
            RayTraceResult result = new RayTraceResult(hit);
            this.func_70227_a(result);
            return;
        }

        // 再检测方块碰撞
        Vec3d start = new Vec3d(((EntityProjectilePullball)(Object)this).prevPosX, ((EntityProjectilePullball)(Object)this).prevPosY, ((EntityProjectilePullball)(Object)this).prevPosZ);
        Vec3d end = new Vec3d(((EntityProjectilePullball)(Object)this).posX, ((EntityProjectilePullball)(Object)this).posY, ((EntityProjectilePullball)(Object)this).posZ);
        RayTraceResult blockResult = world.rayTraceBlocks(start, end, false, true, false);
        if (blockResult != null) {
            this.func_70227_a(blockResult);
        }
    }
}
