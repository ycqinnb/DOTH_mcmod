package yc.ycqin.doth;

public interface IPlayerShadow {
    boolean isShadowActive();
    void setShadowActive(boolean active);
    float getShadowDamageR();
    void setShadowDamageR(float damage);
    void updateDamageR();
    // 在 IPlayerShadow
    int getShadowType();
    void setShadowType(int type);
}
