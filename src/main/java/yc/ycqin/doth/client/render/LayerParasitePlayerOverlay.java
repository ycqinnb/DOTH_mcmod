package yc.ycqin.doth.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.IPlayerModelParts;
import yc.ycqin.doth.client.model.ModelVagrant;
import yc.ycqin.doth.event.CapabilityHandler;

@SideOnly(Side.CLIENT)
public class LayerParasitePlayerOverlay implements LayerRenderer<AbstractClientPlayer> {
    private final ModelVagrant parasiteModel;
    private final RenderPlayer renderer;
    private static final ResourceLocation TEXTURE_A = new ResourceLocation("doth", "textures/entity/vagrant.png"); // 复制纹理
    private static final ResourceLocation TEXTURE_B = new ResourceLocation("doth", "textures/entity/vagrant2.png");
    public LayerParasitePlayerOverlay(RenderPlayer renderer, boolean slim) {
        this.renderer = renderer;
        this.parasiteModel = new ModelVagrant(); // 注意构造参数
    }

    @Override
    public void doRenderLayer(AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                              float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        IPlayerModelParts parts = player.getCapability(CapabilityHandler.PLAYER_MODEL_PARTS, null);
        if (parts == null || !parts.useMonsterParts()) return;

        parasiteModel.pushModelPlayer(renderer.getMainModel());
        ResourceLocation tex = parts.getTextureVariant() == 0 ? TEXTURE_A : TEXTURE_B;
        Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
        parasiteModel.render(player, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
        parasiteModel.popModelPlayer();
    }

    @Override
    public boolean shouldCombineTextures() { return false; }
}