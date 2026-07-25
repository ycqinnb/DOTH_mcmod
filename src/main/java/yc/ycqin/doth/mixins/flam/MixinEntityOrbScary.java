package yc.ycqin.doth.mixins.flam;

import com.dhanantry.scapeandrunparasites.entity.EntityOrbScary;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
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
import yc.ycqin.doth.common.Iplayer.IPlayerOrbScary;

import javax.annotation.Nullable;
import java.util.List;

@Mixin(EntityOrbScary.class)
public abstract class MixinEntityOrbScary extends Entity implements IPlayerOrbScary {

    public MixinEntityOrbScary(World p_i1582_1_) {
        super(p_i1582_1_);
    }

    @Shadow(remap = false) protected abstract void selfExplode();
    @Shadow(remap = false) protected abstract void dyingBurst(boolean fromDeath, int value);
    @Shadow(remap = false) public abstract int getStartState();
    @Shadow(remap = false) public abstract void setSelfeState(int state);
    @Shadow(remap = false) private boolean followF;
    @Shadow(remap = false) private double poosX, poosY, poosZ;
    @Shadow(remap = false)
    EntityPMalleable father;
    @Shadow(remap = false) public float prevRenderYawOffset, renderYawOffset, prevRotationYawHead, rotationYawHead;

    @Unique private EntityPlayer playerFollowing = null;

    @Override
    public void setPlayerFollowing(@Nullable EntityPlayer player, boolean follow) {
        this.playerFollowing = player;
        this.followF = follow;
    }
    @Override @Nullable public EntityPlayer getPlayerFollowing() { return playerFollowing; }
    @Override public boolean isFollowing() { return followF; }

    // 重写 onUpdate，使 orb 在等待阶段跟随玩家（如果 followF = true）
    @Inject(method = "func_70071_h_", at = @At("HEAD"), cancellable = true, remap = false)
    private void onUpdate(CallbackInfo ci) {
        if (this.playerFollowing != null) {
            ci.cancel();
            super.onUpdate();

            if (this.ticksExisted > this.getStartState()) {
                this.setSelfeState(1);
                this.dyingBurst(true, 1);
                if (this.world.isRemote) {
                    if (this.followF) {
                        this.prevRenderYawOffset = this.playerFollowing.renderYawOffset;
                        this.renderYawOffset = this.playerFollowing.renderYawOffset;
                        this.prevRotationYawHead = this.playerFollowing.rotationYawHead;
                        this.rotationYawHead = this.playerFollowing.rotationYawHead;
                    }
                    ((EntityOrbScary)(Object)this).spawnOrbEffects(4);
                    return;
                }

                if (this.followF && this.playerFollowing.isEntityAlive()) {
                    this.posX = this.playerFollowing.posX;
                    this.posY = this.playerFollowing.posY - rand.nextDouble() * 0.1;
                    this.posZ = this.playerFollowing.posZ;
                } else {
                    this.posX = this.poosX;
                    this.posY = this.poosY - rand.nextDouble() * 0.1;
                    this.posZ = this.poosZ;
                    if (this.followF) this.setDead();
                }
            } else {
                if (this.world.isRemote) {
                    ((EntityOrbScary)(Object)this).spawnOrbEffects(4);
                    return;
                }
                if (this.followF && this.playerFollowing.isEntityAlive()) {
                    this.poosX = this.playerFollowing.posX;
                    this.poosY = this.playerFollowing.posY;
                    this.poosZ = this.playerFollowing.posZ;
                    this.posX = this.playerFollowing.posX;
                    this.posY = this.playerFollowing.posY - rand.nextDouble() * 0.1;
                    this.posZ = this.playerFollowing.posZ;
                } else {
                    if (this.followF) this.setDead();
                    this.poosX = this.posX;
                    this.poosY = this.posY;
                    this.poosZ = this.posZ;
                }
            }
        }
    }


    /**
     * 修改 selfExplode 中的伤害列表，将 father == null 时的玩家版本替换为自定义伤害
     */
    @ModifyVariable(method = "selfExplode", at = @At("STORE"), name = "moblist", ordinal = 0, remap = false)
    private List<? extends EntityLivingBase> modifyDamageList(List<? extends EntityLivingBase> original) {
        if (this.playerFollowing != null && this.father == null) {
            float f = this.width / 2.0F;
            float f1 = this.height;
            AxisAlignedBB aabb = new AxisAlignedBB(this.posX - f, this.posY - f1, this.posZ - f,
                    this.posX + f, this.posY + f1, this.posZ + f);
            List<EntityLivingBase> list = this.world.getEntitiesWithinAABB(EntityLivingBase.class, aabb);
            list.removeIf(e -> e instanceof EntityParasiteBase);
            for (EntityLivingBase target : list) {
                //target.attackEntityFrom(DamageSource.causePlayerDamage(this.playerFollowing), 15.0F);
                //target.setHealth(Math.max(target.getHealth() - 20,0));
                SRPPotions.applyStackPotion(SRPPotions.DLER_E, target, 100, 0);
            }
            return java.util.Collections.emptyList();
        }
        return original;
    }
    @Inject(method = "orbDoing", at = @At("HEAD"), cancellable = true, remap = false)
    private void onOrbDoing(CallbackInfo ci) {
        if (this.playerFollowing != null && this.father == null) {
            ci.cancel();
            if (!this.world.isRemote && this.ticksExisted % 10 == 0) {
                float f = this.width / 2.0F;
                float f1 = this.height;
                AxisAlignedBB aabb = new AxisAlignedBB(this.posX - f, this.posY - f1, this.posZ - f,
                        this.posX + f, this.posY + f1, this.posZ + f);
                for (EntityLivingBase target : this.world.getEntitiesWithinAABB(EntityLivingBase.class, aabb)) {
                    if (!(target instanceof EntityParasiteBase) && target != this.playerFollowing) {
                        float damage = 8.0F;
                        target.attackEntityFrom(DamageSource.causePlayerDamage(this.playerFollowing), damage);
                        target.setHealth(Math.max(target.getHealth() - 4,0));
                        SRPPotions.applyStackPotion(SRPPotions.DLER_E, target, 40, 0);
                    }
                }
            }
        }
    }
}