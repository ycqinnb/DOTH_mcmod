package yc.ycqin.doth.common.capability;

import net.minecraft.nbt.NBTTagCompound;
import yc.ycqin.doth.IPlayerShadow;

public class PlayerShadow implements IPlayerShadow {
    private boolean active = false;
    private float shadowDamageR = 0.0F;
    private int shadowType = 1;

    @Override public boolean isShadowActive() { return active; }
    @Override public void setShadowActive(boolean active) { this.active = active; }
    @Override public float getShadowDamageR() { return shadowDamageR; }
    @Override public void setShadowDamageR(float damage) { this.shadowDamageR = Math.min(1.0F, damage); }
    @Override public void updateDamageR() {
        if (shadowDamageR > 0) shadowDamageR = Math.max(0, shadowDamageR - 0.02F);
    }

    @Override
    public int getShadowType() {
        return shadowType;
    }

    @Override
    public void setShadowType(int type) {
        this.shadowType = type;
    }
}
