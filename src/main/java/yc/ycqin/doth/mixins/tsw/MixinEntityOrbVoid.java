package yc.ycqin.doth.mixins.tsw;

import com.dhanantry.scapeandrunparasites.entity.EntityOrbVoid;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.*;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yc.ycqin.doth.common.Iplayer.IPlayerOrbVoid;

import java.util.Collections;
import java.util.List;

@Mixin(EntityOrbVoid.class)
public abstract class MixinEntityOrbVoid extends Entity implements IPlayerOrbVoid {

    @Shadow(remap = false)
    private EntityPMalleable father;

    public MixinEntityOrbVoid(World p_i1582_1_) {
        super(p_i1582_1_);
    }

    @Shadow(remap = false)
    protected abstract int getStartState();

    @Shadow(remap = false)
    protected abstract void setSelfeState(int state);

    @Shadow(remap = false)
    protected abstract void dyingBurst(boolean fromDeath, int value);

    @Shadow(remap = false)
    private boolean followF;

    @Shadow(remap = false)
    public double offsetOrb;

    @Shadow(remap = false)
    protected abstract void orbDoing();

    @Unique
    private EntityPlayer playerFollowing = null;

    @Override
    public void setPlayerOwner(EntityPlayer player) {
        this.playerFollowing = player;
    }

    @Override
    public void setOffsetOrb(double offset){
        this.offsetOrb = offset;
    }

    @Override
    public void setFollowPlayer(boolean follow){
        this.followF = follow;
    }


    // 重写拉拽时的伤害逻辑，使玩家发射时也能造成伤害
    @Unique
    private void pullEntityForPlayer(EntityLivingBase target) {
        double distance = target.getDistance(this);
        if (distance < 4.0D) {
            target.setPosition(this.posX, this.posY, this.posZ);
            target.motionX = 0;
            target.motionY = 0;
            target.motionZ = 0;
        } else {
            double dx = this.posX - target.posX;
            double dy = this.posY - target.posY;
            double dz = this.posZ - target.posZ;
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist != 0) {
                dx /= dist;
                dy /= dist;
                dz /= dist;
                target.motionX += dx * 0.2; // 原 str 值一般为 0.2
                target.motionY += dy * 0.2;
                target.motionZ += dz * 0.2;
            }
        }
        if (distance < 25.0D) {
            target.setHealth(Math.max(target.getHealth() - (SRPConfig.derivedMinDamage/10),0));
            target.attackEntityFrom(DamageSource.MAGIC,10);
            SRPPotions.applyStackPotion(SRPPotions.DLER_E, target, 40, 0);
        }
    }

    // 修改 orbDoing，让玩家发射时不依赖 father 也能拉拽目标
    @Inject(method = "orbDoing", at = @At("HEAD"), cancellable = true, remap = false)
    private void onOrbDoing(CallbackInfo ci) {
        if (this.playerFollowing != null && this.father == null) {
            ci.cancel();
            // 获取范围内的生物
            float radius = this.width / 2.0F;
            float halfHeight = this.height;
            AxisAlignedBB aabb = (new AxisAlignedBB(
                    this.posX - radius, this.posY - halfHeight, this.posZ - radius,
                    this.posX + radius, this.posY + halfHeight, this.posZ + radius))
                    .grow(40.0); // 原 rad = 40
            for (EntityLivingBase target : this.world.getEntitiesWithinAABB(EntityLivingBase.class, aabb)) {
                if (target == this.playerFollowing) continue; // 不拉拽发射者
                if (target instanceof EntityPPreeminent || target instanceof EntityPStationary || target instanceof EntityPCosmical) continue;
                this.pullEntityForPlayer(target);
            }
        }
    }

    @ModifyVariable(method = "selfExplode", at = @At("STORE"), name = "moblist", remap = false)
    private List<EntityLivingBase> modifyMobList(List<EntityLivingBase> original) {
        if (this.playerFollowing != null && this.father == null && !this.world.isRemote) {
            // 移除发射者自己
            original.remove(this.playerFollowing);
            // 移除寄生虫目标（原版也不伤害寄生虫）
            original.removeIf(e -> e instanceof EntityParasiteBase);
            // 对剩余目标应用玩家伤害
            for (EntityLivingBase target : original) {
                target.setHealth(Math.max(target.getHealth() - (SRPConfig.derivedMinDamage*5),0));
                SRPPotions.applyStackPotion(SRPPotions.DLER_E, target, 100, 0);
            }
            // 返回空列表，使原循环跳过（因为伤害已经施加）
            return Collections.emptyList();
        }
        return original;
    }

    // 修改 onUpdate，使黑洞跟随玩家（位于玩家上方 offsetOrb 处）
    @Inject(method = "func_70071_h_", at = @At("HEAD"), cancellable = true, remap = false)
    private void onPlayerUpdate(CallbackInfo ci) {
        if (this.playerFollowing != null && this.father == null && !this.world.isRemote) {
            ci.cancel();
            // 原 Entity.onUpdate 会增加 ticksExisted 等，我们手动调用并重写位置
            super.onUpdate();
            if (this.ticksExisted > this.getStartState()) {
                // 等待阶段：跟随玩家
                this.orbDoing();
                this.setSelfeState(1);
                this.dyingBurst(true, 1);
                // 每 tick 执行 orbDoing（拉拽逻辑已在上面的注入中处理，这里不需要额外调用）
                // 但需要调用原版的 orbDoing 吗？上面已覆盖，所以留空
            }
            if (this.followF && this.playerFollowing.isEntityAlive()) {
                this.setPosition(this.playerFollowing.posX,
                        this.playerFollowing.posY + this.playerFollowing.height + this.offsetOrb,
                        this.playerFollowing.posZ);
            }
        }
    }
}