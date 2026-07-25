package yc.ycqin.doth.common.entity;


import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityLodo;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;

public class EntityWormProjectile extends EntityThrowable {
    public EntityWormProjectile(World worldIn) {
        super(worldIn);
    }

    public EntityWormProjectile(World worldIn, EntityLivingBase thrower) {
        super(worldIn, thrower);
    }

    public EntityWormProjectile(World worldIn, double x, double y, double z) {
        super(worldIn, x, y, z);
    }

    @Override
    protected void onImpact(RayTraceResult result) {
        if (!world.isRemote) {
            if (result.typeOfHit == RayTraceResult.Type.ENTITY && result.entityHit instanceof EntityLivingBase) {
                EntityLivingBase target = (EntityLivingBase) result.entityHit;
                ParasiteEventEntity.convertEntity(target, target.getEntityData(), false, SRPConfigSystems.COTHVictimParasite);
            } else if (result.typeOfHit == RayTraceResult.Type.BLOCK) {
                EntityLodo lodo = new EntityLodo(world);
                lodo.setPosition(this.posX, this.posY, this.posZ);
                world.spawnEntity(lodo);
            }
            this.setDead();
        }
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (world.isRemote) {
            // 生成紫黑色粒子
            for (int i = 0; i < 2; i++) {
                world.spawnParticle(EnumParticleTypes.SMOKE_NORMAL, this.posX, this.posY, this.posZ, 0, 0, 0);
                world.spawnParticle(EnumParticleTypes.REDSTONE, this.posX, this.posY, this.posZ, 0, 0, 0);
            }
        }
    }
}