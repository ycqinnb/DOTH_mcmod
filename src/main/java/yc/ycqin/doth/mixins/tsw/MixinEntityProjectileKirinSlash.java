package yc.ycqin.doth.mixins.tsw;

import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileKirinSlash;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 麒麟次元斩：
 * 1. 跳过对 SRP 寄生兽的免疫判定，让次元斩可以伤害寄生兽；
 * 2. 保证命中必造成伤害：SRP 原版对非玩家目标只调一次 attackEntityFrom，
 *    目标免疫/被挡时斩击照样做 hitPop 消失但目标毫无反应，
 *    这里在伤害结算后兑底：攻击无效则换通用伤害源重试，再不行直接扣血。
 */
@Mixin(EntityProjectileKirinSlash.class)
public abstract class MixinEntityProjectileKirinSlash {

    @Redirect(
            method = "checkEntityImpact",
            at = @At(value = "INVOKE",
                    target = "Lcom/dhanantry/scapeandrunparasites/entity/projectile/EntityProjectileKirinSlash;isSRParasitesMob(Lnet/minecraft/entity/EntityLivingBase;)Z"),
            remap = false
    )
    private static boolean dothSkipSRPImmunity(EntityLivingBase entity) {
        // 免疫判定直接放行 → SRP 寄生兽也会被次元斩命中
        return false;
    }

    @Redirect(
            method = "onSliceTouched",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/entity/EntityLivingBase;func_70097_a(Lnet/minecraft/util/DamageSource;F)Z"),
            remap = false
    )
    private boolean dothGuaranteeDamage(EntityLivingBase target, DamageSource source, float amount) {
        boolean ok = target.attackEntityFrom(source, amount);
        if (!ok && target.isEntityAlive()) {
            // 免疫该伤害源 → 换通用伤害源重试（基本没有生物免疫 generic）
            ok = target.attackEntityFrom(DamageSource.GENERIC, amount);
        }
        if (!ok && target.isEntityAlive()) {
            // 最后兑底：直接扣血，保证打出反应
            target.setHealth(Math.max(0.0F, target.getHealth() - amount));
        }
        return ok;
    }
}
