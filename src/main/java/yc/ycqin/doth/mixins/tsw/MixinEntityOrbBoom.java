package yc.ycqin.doth.mixins.tsw;

import com.dhanantry.scapeandrunparasites.entity.EntityOrbBoom;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yc.ycqin.doth.common.Iplayer.IPlayerOrb;


@Mixin(EntityOrbBoom.class)
public abstract class MixinEntityOrbBoom extends Entity implements IPlayerOrb {

    @Shadow(remap = false)
    private EntityPMalleable father;

    @Shadow(remap = false)
    private double poosX;
    @Shadow(remap = false)
    private double poosY;
    @Shadow(remap = false)
    private double poosZ;

    public MixinEntityOrbBoom(World p_i1582_1_) {
        super(p_i1582_1_);
    }

    @Shadow(remap = false)
    protected abstract int getStartState();

    @Shadow(remap = false)
    protected abstract void setSelfeState(int state);

    @Shadow(remap = false)
    protected abstract void dyingBurst(boolean fromDeath, int value);

    @Unique
    private EntityPlayer playerFollowing = null;

    @Override
    public void setPlayerFollowing(EntityPlayer player) {
        this.playerFollowing = player;
    }

    /**
     * 玩家发射的 orb 专用的持续伤害逻辑（替代原 orbDoing）
     */
    @Unique
    private void doOrbEffectsForPlayer() {
        if (this.ticksExisted % 10 != 0) return;
        float f = this.width / 2.0F;
        float f1 = this.height;
        AxisAlignedBB aabb = new AxisAlignedBB(this.posX - f, this.posY - f1, this.posZ - f,
                this.posX + f, this.posY + f1, this.posZ + f);
        for (EntityLivingBase target : this.world.getEntitiesWithinAABB(EntityLivingBase.class, aabb)) {
            if (!(target instanceof EntityParasiteBase) && target != this.playerFollowing) {
                // 伤害值参考原 orbDoing 中 father.attackEntityAsMobMinimum 的伤害（miniDamage * 2 ≈ 6~8）
                float damage = 8.0F;
                target.attackEntityFrom(DamageSource.causePlayerDamage(this.playerFollowing), damage);
                SRPPotions.applyStackPotion(SRPPotions.DLER_E, target, 40, 0);
            }
        }
    }

    /**
     * 处理爆炸阶段
     */
    @Inject(method = "selfExplode", at = @At("HEAD"), cancellable = true, remap = false)
    private void onSelfExplode(CallbackInfo ci) {
        if (this.playerFollowing != null && this.father == null && !this.world.isRemote) {
            // 爆炸伤害
            float f = this.width / 2.0F;
            float f1 = this.height;
            AxisAlignedBB aabb = new AxisAlignedBB(this.posX - f, this.posY - f1, this.posZ - f,
                    this.posX + f, this.posY + f1, this.posZ + f);
            for (EntityLivingBase target : this.world.getEntitiesWithinAABB(EntityLivingBase.class, aabb)) {
                if (!(target instanceof EntityParasiteBase) && target != this.playerFollowing) {
                    float damage = SRPConfig.derivedMinDamage * 5;
                    target.setHealth(Math.max(target.getHealth() - damage,0));
                    SRPPotions.applyStackPotion(SRPPotions.DLER_E, target, 100, 0);
                }
            }
            // 音效和粒子
            this.world.playSound(null, this.posX, this.posY, this.posZ, SRPSounds.ORB_E, SoundCategory.HOSTILE, 1.0F, 1.0F);
            this.world.spawnParticle(EnumParticleTypes.EXPLOSION_HUGE, this.posX, this.posY, this.posZ, 0, 0, 0);
            this.setDead();
            ci.cancel();
        }
    }

    /**
     * 重写 onUpdate，处理等待阶段的持续伤害
     */
    @Inject(method = "func_70071_h_", at = @At("HEAD"), cancellable = true, remap = false)
    private void onPlayerUpdate(CallbackInfo ci) {
        if (this.playerFollowing != null && this.father == null && !this.world.isRemote) {
            ci.cancel();
            super.onUpdate(); // 增加 ticksExisted

            if (this.ticksExisted <= this.getStartState()) {
                // 等待阶段：调用玩家版本的持续伤害
                this.poosX = this.posX;
                this.poosY = this.posY;
                this.poosZ = this.posZ;

                this.doOrbEffectsForPlayer();
            } else {
                // 引爆阶段
                this.setPosition(this.poosX, this.poosY - this.rand.nextDouble() * 0.1, this.poosZ);
                this.setSelfeState(1);
                this.dyingBurst(true, 1);
            }
        }
    }
}