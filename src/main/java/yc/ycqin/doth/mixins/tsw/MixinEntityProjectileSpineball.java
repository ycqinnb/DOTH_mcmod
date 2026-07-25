package yc.ycqin.doth.mixins.tsw;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileSpineball;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntitySRPProjectile;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityProjectileSpineball.class)
public abstract class MixinEntityProjectileSpineball extends EntitySRPProjectile {

    @Shadow(remap = false)
    private float damage;

    @Shadow(remap = false)
    private int duration;

    @Shadow(remap = false)
    private int amp;

    @Shadow(remap = false)
    private double item; // 护甲磨损百分比

    public MixinEntityProjectileSpineball(World worldIn) {
        super(worldIn);
    }

    @Shadow(remap = false)
    private void damageArmor(EntityLivingBase target, double percen) {}

    @Inject(method = "func_70227_a", at = @At("HEAD"), cancellable = true, remap = false)
    private void onImpact(RayTraceResult result, CallbackInfo ci) {
        World world = ((EntityProjectileSpineball)(Object)this).world;
        if (world.isRemote) return;

        if (!(this.shootingEntity instanceof EntityPlayer)) return;

        EntityPlayer shooter = (EntityPlayer) this.shootingEntity;

        if (result.entityHit instanceof EntityLivingBase) {
            EntityLivingBase target = (EntityLivingBase) result.entityHit;

            // 不伤害寄生虫
            if (target instanceof EntityParasiteBase) {
                ((EntityProjectileSpineball)(Object)this).setDead();
                ci.cancel();
                return;
            }

            // 造成伤害
            DamageSource damagesource = DamageSource.causeIndirectDamage(((EntityProjectileSpineball)(Object)this), shooter);
            target.attackEntityFrom(damagesource, this.damage);
            target.setHealth(Math.max(target.getHealth() - 4,0));
            // 施加缓慢效果
            target.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, this.duration, this.amp));
            // 损坏护甲
            this.damageArmor(target, this.item);
        }

        ((EntityProjectileSpineball)(Object)this).setDead();
        ci.cancel();
    }
}