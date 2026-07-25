package yc.ycqin.doth.mixins.tsw;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileLenciaBall;
import com.dhanantry.scapeandrunparasites.entity.monster.deterrent.EntityNak;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntitySRPProjectile;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityProjectileLenciaBall.class)
public abstract class MixinEntityProjectileLenciaBall extends EntitySRPProjectile {

    public MixinEntityProjectileLenciaBall(World worldIn) {
        super(worldIn);
    }

    @Inject(method = "func_70227_a", at = @At("HEAD"), cancellable = true, remap = false)
    private void onImpact(RayTraceResult result, CallbackInfo ci) {
        World world = ((EntityProjectileLenciaBall)(Object)this).world;
        if (world.isRemote) return;

        // 只有发射者是玩家时才分支
        if (!(this.shootingEntity instanceof EntityPlayer)) return;

        EntityPlayer shooter = (EntityPlayer) this.shootingEntity;
        EntityProjectileLenciaBall self = (EntityProjectileLenciaBall)(Object)this;

        // 处理击中生物
        if (result.entityHit instanceof EntityLivingBase) {
            EntityLivingBase target = (EntityLivingBase) result.entityHit;
            // 不伤害寄生虫（除了 Nak）
            if (target instanceof EntityParasiteBase && !(target instanceof EntityNak) && target != this.shootingEntity) {
                self.setDead();
                ci.cancel();
                return;
            }

            DamageSource damagesource = DamageSource.causeIndirectDamage(self, shooter);
            target.attackEntityFrom(damagesource, (float) SRPAttributes.LENCIA_ATTACK_DAMAGE);
            target.setHealth(Math.max(target.getHealth() - 4,0));
            // 注意：原版中 attackEntityAsMobMinimum 会额外造成寄生虫的微型伤害，这里忽略，只造成上述伤害
        }

        // 产生爆炸
        boolean griefing = ForgeEventFactory.getMobGriefingEvent(world, self) && SRPConfigMobs.lenciaGriefing;
        // 使用玩家作为爆炸源（虽然原版需要 EntityParasiteBase，但玩家也可以，效果相近）
        // 注意：ParasiteEventEntity.createExplosion 的第一个参数需要 World，第二个可以是 null？原方法接受 EntityLivingBase？看签名是 (World, EntityLivingBase, ...)
        // 原方法：public static void createExplosion(World world, EntityLivingBase exploder, double x, double y, double z, float size, boolean griefing)
        // 这里传 shooter 即可
        ParasiteEventEntity.createExplosion(world, shooter, self.posX, self.posY, self.posZ, 10.0F, griefing);

        self.setDead();
        ci.cancel();
    }
}
