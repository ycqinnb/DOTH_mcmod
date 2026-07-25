package yc.ycqin.doth.client.render;

import yc.ycqin.doth.IPlayerModelParts;

public class PlayerModelParts implements IPlayerModelParts {
    private int textureVariant = 0; // 0=纹理A, 1=纹理B
    private boolean useMonsterParts = false;
    @Override public void setUseMonsterParts(boolean use) { useMonsterParts = use; }
    @Override public boolean useMonsterParts() { return useMonsterParts; }
    @Override public int getTextureVariant() { return textureVariant; }
    @Override public void setTextureVariant(int variant) { textureVariant = variant; }
}
