package yc.ycqin.doth.common.entity.ai;

import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.google.common.base.Predicate;
import com.google.common.base.Predicates;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.EntitySelectors;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.event.ForgeEventFactory;
import yc.ycqin.doth.common.entity.EntityLatchDOTH;
import yc.ycqin.doth.common.entity.LatchParasiteHelper;

import java.util.Arrays;
import java.util.List;

/**
 * 寄染索 AI — 逐行翻译自 Fernflower 反编译的 EntityAILatchAttack
 */
public class EntityAILatchAttackDOTH extends EntityAIBase {

    private final EntityLatchDOTH latch;
    private static final Predicate<Entity> LATCH_TARGETS;
    private static final String[] NO_ATTACH = new String[]{"minecraft:ender_dragon", "srpcotesia:factory"};
    private static final boolean NO_ATTACH_WHITELIST = false;

    static {
        LATCH_TARGETS = Predicates.and(Arrays.asList(
                EntitySelectors.IS_ALIVE,
                EntitySelectors.NOT_SPECTATING,
                target -> target instanceof EntityLivingBase && target.isNonBoss()
        ));
    }

    public EntityAILatchAttackDOTH(EntityLatchDOTH latch) {
        this.latch = latch;
    }

    @Override
    public void updateTask() {
        if (this.latch.getVictim() == null || !this.latch.getVictim().isEntityAlive() || !this.latch.getVictim().isAddedToWorld()) {
            this.latch.setVictim(null);
        }

        if (this.canAttack(this.latch.getVictim())) {
            this.latch.setAttackTarget(this.latch.getVictim());
        }

        AxisAlignedBB testBB = this.latch.getEntityBoundingBox()
                .grow(0.25D)
                .offset(this.latch.motionX, this.latch.motionY, this.latch.motionZ);
        List<EntityLivingBase> entities = this.latch.world.getEntitiesWithinAABB(EntityLivingBase.class, testBB, LATCH_TARGETS);
        entities.remove(this.latch);

        for (EntityLivingBase living : entities) {
            if (this.latch.isRetracting()) {
                if (this.latch.getOwner() == living) {
                    this.latch.setDead();
                }
            } else if (this.latch.getOwner() != living
                    && this.latch.getVictim() == null
                    && !(living instanceof EntityLatchDOTH)
                    && !ParasiteEventEntity.checkEntity(living, NO_ATTACH, NO_ATTACH_WHITELIST)
                    && living.isEntityAlive()
                    && (!this.canAttack(living) || this.trySnare(living))) {
                this.latch.setVictim(living);
                if (this.canAttack(living)) {
                    this.latch.setAttackTarget(living);
                    this.latch.setAttackCooldownAni(10);
                }
                break;
            }
        }

        if (!this.latch.isRetracting() && this.latch.getAttackCooldownAni() == 0) {
            this.attack();
        }
    }

    private void attack() {
        EntityLivingBase target = this.latch.getAttackTarget();
        if (target != null && this.latch.getVictim() == target && this.canAttack(target)) {
            this.latch.attackEntityAsMob(target);
        }
    }

    private boolean trySnare(EntityLivingBase living) {
        if (this.latch.getAttackCooldownAni() > 0) {
            return false;
        }
        boolean flag = !ForgeEventFactory.onProjectileImpact(this.latch, new RayTraceResult(living))
                && this.latch.attackEntityAsMob(living);
        if (!flag && this.latch.getVictim() == null) {
            this.latch.knockBack(living, 0.5F,
                    MathHelper.sin(this.latch.rotationYaw * 0.017453292F),
                    -MathHelper.cos(this.latch.rotationYaw * 0.017453292F));
            this.latch.velocityChanged = true;
        }
        this.latch.setAttackCooldownAni(10);
        return flag;
    }

    @Override
    public boolean shouldExecute() {
        return this.latch.getOwner() != null;
    }

    private boolean canAttack(EntityLivingBase in) {
        return in != null && this.latch.canAttackClass(in.getClass()) && !LatchParasiteHelper.isParasite(in);
    }
}
