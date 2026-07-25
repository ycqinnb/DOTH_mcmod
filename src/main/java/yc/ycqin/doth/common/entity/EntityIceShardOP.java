package yc.ycqin.doth.common.entity;

import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import electroblob.wizardry.entity.projectile.EntityIceShard;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import yc.ycqin.doth.common.potion.PotionArmorBreak;
import yc.ycqin.doth.common.skill.KirinSkillHelper;

public class EntityIceShardOP extends EntityIceShard {
    /**
     * Creates a new ice shard in the given world.
     * @param world
     */
    public EntityIceShardOP(World world) {
        super(world);
    }

    @Override
    public void onEntityHit(EntityLivingBase entityHit) {
        entityHit.attackEntityFrom(DamageSource.MAGIC,8);
        entityHit.addPotionEffect(new PotionEffect(SRPPotions.RES_E, 900, 0));
        entityHit.addPotionEffect(new PotionEffect(PotionArmorBreak.INSTANCE, 900, 9));
    }
}
