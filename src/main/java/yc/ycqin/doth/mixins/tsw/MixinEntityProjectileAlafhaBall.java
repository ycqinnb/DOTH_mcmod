package yc.ycqin.doth.mixins.tsw;
import com.dhanantry.scapeandrunparasites.entity.EntityOrbBoom;
import com.dhanantry.scapeandrunparasites.entity.EntityToxicCloud;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileAlafhaBall;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntitySRPProjectile;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.util.SRPAttributes;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yc.ycqin.doth.common.Iplayer.IPlayerOrb;

@Mixin(EntityProjectileAlafhaBall.class)
public abstract class MixinEntityProjectileAlafhaBall extends EntitySRPProjectile {
    public MixinEntityProjectileAlafhaBall(World worldIn) {
        super(worldIn);
    }

    @Shadow(remap = false)
    protected abstract void spawnLingeringCloud();

    @Inject(method = "func_70227_a", at = @At("HEAD"), cancellable = true, remap = false)
    private void onImpact(RayTraceResult result, CallbackInfo ci) {
        World world = ((EntityProjectileAlafhaBall)(Object)this).world;
        if (world.isRemote) return;

        if (!(this.shootingEntity instanceof EntityPlayer)) return;

        EntityPlayer shooter = (EntityPlayer) this.shootingEntity;
        DamageSource damagesource = DamageSource.causeIndirectDamage(((EntityProjectileAlafhaBall)(Object)this), shooter);

        // 伤害范围
        for (EntityLivingBase entity : world.getEntitiesWithinAABB(EntityLivingBase.class, ((EntityProjectileAlafhaBall)(Object)this).getEntityBoundingBox().grow(3.0D, 3.0D, 3.0D))) {
            if (!(entity instanceof EntityParasiteBase) && entity != this.shootingEntity) {
                SRPPotions.applyStackPotion(SRPPotions.DLER_E, entity, 300, 0);
                entity.attackEntityFrom(damagesource, (float) SRPAttributes.ALAFHA_ATTACK_DAMAGE);
            }
        }

        // 生成加强版毒雾云 + orb（模拟 Heblu 分支）
        EntityToxicCloud cloud = new EntityToxicCloud(world,
                ((EntityProjectileAlafhaBall)(Object)this).posX,
                ((EntityProjectileAlafhaBall)(Object)this).posY,
                ((EntityProjectileAlafhaBall)(Object)this).posZ);
        cloud.setRadius(5.0F, 0.9F);
        cloud.setDuration(60);
        cloud.setRadiusPerTick(-cloud.getRadius() / (float)cloud.getDuration());
        cloud.addEffect(new PotionEffect(SRPPotions.COTH_E, 300, 0, false, true));
        world.spawnEntity(cloud);
        world.setEntityState(cloud, (byte)77);
        // 在 onImpact 中生成 orb 的代码替换为：
        // 创建 orb 后
        EntityOrbBoom orb = new EntityOrbBoom(world);
        orb.setPosition(cloud.posX, cloud.posY, cloud.posZ);
        orb.setFuseState(15);
        orb.setStartState(1);
        orb.motionX = 0;
        orb.motionY = 0;
        orb.motionZ = 0;
// 通过接口调用，而非强制转换 Mixin 类
        ((IPlayerOrb) orb).setPlayerFollowing(shooter);
        world.spawnEntity(orb);

        // 播放音效
        world.playSound(null, ((EntityProjectileAlafhaBall)(Object)this).posX, ((EntityProjectileAlafhaBall)(Object)this).posY, ((EntityProjectileAlafhaBall)(Object)this).posZ,
                SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.BLOCKS, 4.0F, (1.0F + (world.rand.nextFloat() - world.rand.nextFloat()) * 0.2F) * 0.7F);

        ((EntityProjectileAlafhaBall)(Object)this).setDead();
        ci.cancel();
    }
}