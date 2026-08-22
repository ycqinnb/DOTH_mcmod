package yc.ycqin.doth.common.entity;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

/**
 * EntityLatchDOTH 的父类。
 * 在 EntityPMalleable 基础上添加 {@code canAdapt} 开关 ——
 * {@code canAdapt=false} 时每 tick 清除所有 damage resistance，阻止实体获得伤害适应性。
 *
 * <p>完整移植自 srpcotesia 的 EntityPConditionalMalleable。</p>
 */
public abstract class EntityPConditionalMalleableDOTH extends EntityPMalleable {

    /** 是否允许获得伤害适应性。 */
    protected boolean canAdapt;

    public EntityPConditionalMalleableDOTH(World worldIn) {
        super(worldIn);
        this.canAdapt = false;
    }

    /**
     * 根据 bloom 等级设置 tier 相关字段。
     * 仅当 {@code canAdapt == true} 时才真正设置（否则保持默认值）。
     */
    protected void setMallFields(byte bloom) {
        if (!this.canAdapt) {
            return;
        }
        byte tier = (byte) (bloom - 1);
        if (tier < 1) tier = 1;
        this.fuseOrb         = 3 * tier;
        this.orbStartTimer   = 20 * tier;
        this.foodSteal       = SRPConfig.primitiveFoodSteal * tier;
        this.orbItemCool     = SRPConfig.primitiveItemOrbCooldown * 20 * tier;
        this.pointCap        = SRPConfig.primitivePointCap * tier;
        this.pointReduction  = SRPConfig.primitivePointRed * tier;
        this.chanceLearn     = SRPConfig.primitiveChanceLe * tier;
        this.chanceLearnFire = SRPConfig.primitiveChanceLeFire * tier;
        this.DamageTypeCap   = SRPConfig.primitivePointDamCap * tier;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (!this.canAdapt && !this.world.isRemote) {
            this.removeAllResistance(1000);
        }
    }

    /**
     * 当 canAdapt 为 false 时始终返回 0，阻止适应。
     */
    @Override
    public int hasResistance(String dType, byte bloom) {
        if (!this.canAdapt) {
            return 0;
        }
        return super.hasResistance(dType, bloom);
    }

    /**
     * 当 canAdapt 为 false 时不记录任何伤害类型。
     */
    @Override
    public void addResistance(String dType) {
        if (!this.canAdapt) {
            return;
        }
        super.addResistance(dType);
    }

    // ── Accessors ──────────────────────────────────────

    public boolean canAdapt() {
        return this.canAdapt;
    }

    public void setCanAdapt(boolean canAdapt) {
        this.canAdapt = canAdapt;
    }

    // ── NBT ────────────────────────────────────────────

    @Override
    public void writeEntityToNBT(NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setBoolean("canAdapt", this.canAdapt);
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        this.canAdapt = compound.getBoolean("canAdapt");
    }
}
