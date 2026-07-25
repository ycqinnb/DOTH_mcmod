package yc.ycqin.doth.common.skill;

import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;

import java.lang.reflect.Field;
import java.util.List;

public class KirinSkillHelper {
    /**
     * 执行麒麟的吸血效果
     * @param world 世界
     * @param centerX 中心X
     * @param centerY 中心Y
     * @param centerZ 中心Z
     * @param caster 施法者（用于恢复血量）
     * @return 是否成功吸血
     */
    public static boolean doLifeSteal(World world, double centerX, double centerY, double centerZ, EntityPlayer caster) {
        if (world.isRemote) return false;

        double radius = 5.0;
        AxisAlignedBB box = new AxisAlignedBB(
                centerX - radius, centerY - radius, centerZ - radius,
                centerX + radius, centerY + radius, centerZ + radius
        );
        List<EntityLivingBase> nearby = world.getEntitiesWithinAABB(
                EntityLivingBase.class,
                box,
                e -> e != null && e != caster && e.isEntityAlive() && !isSRPEntity(e)
        );

        if (nearby.isEmpty()) {
            // 无目标，播放失败音效
            world.playSound(null, centerX, centerY, centerZ,
                    SRPSounds.ALAFHA_HURT, SoundCategory.PLAYERS,
                    0.7F, 0.9F + world.rand.nextFloat() * 0.2F);
            return false;
        } else {
            EntityLivingBase target = nearby.get(0);
            float currentHealth = target.getHealth();
            if (currentHealth <= 0.0F) return false;

            float stolen = currentHealth * 0.5F;
            float newHealth = currentHealth - stolen;
            if (Float.isNaN(newHealth)) newHealth = 0;
            if (newHealth < 0.25F) newHealth = 0.0F;
            nbSetHealth(target,newHealth);
            forceHurtAnim(target);
            world.playSound(null, target.posX, target.posY, target.posZ,
                    SRPSounds.CRUX_HURT, SoundCategory.PLAYERS,
                    1.0F, 0.8F + world.rand.nextFloat() * 0.4F);

            if (stolen > 0.0F) {
                caster.heal(stolen);
            }
            return true;
        }
    }

    public static void nbSetHealth(EntityLivingBase target,float newHealth) {
        try {
            Field field = EntityLivingBase.class.getDeclaredField("field_184632_c");
            if (field == null) {
                field = EntityLivingBase.class.getDeclaredField("HEALTH");
            }
            field.setAccessible(true);
            DataParameter<Float> key = (DataParameter<Float>) field.get(null);
            target.getDataManager().set(key,newHealth);
        } catch (Exception e) {
            target.setHealth(newHealth);
        }
    }

    private static boolean isSRPEntity(EntityLivingBase entity) {
        String name = entity.getClass().getName();
        return name.startsWith("com.dhanantry.scapeandrunparasites.entity");
    }

    private static void forceHurtAnim(EntityLivingBase target) {
        target.hurtTime = 10;
        target.maxHurtTime = 10;
        target.attackedAtYaw = 0.0F;
    }
}
