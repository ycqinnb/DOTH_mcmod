package yc.ycqin.doth.client.render;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.client.model.ModelCushion;
import yc.ycqin.doth.common.entity.EntityCushion;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Map;

/**
 * 坐垫实体渲染器 —— 对标 26.3 的 CushionRenderer
 * 16×4×16 模型盒子（匹配纹理 UV），渲染时 scale 压到物理尺寸
 */
@SideOnly(Side.CLIENT)
public class RenderCushion extends Render<EntityCushion> {

    private static final Map<EnumDyeColor, ResourceLocation> TEXTURES = new EnumMap<>(EnumDyeColor.class);

    static {
        for (EnumDyeColor color : EnumDyeColor.values()) {
            String name = color.getUnlocalizedName();
            if ("silver".equals(name)) name = "light_gray";
            TEXTURES.put(color, new ResourceLocation("doth",
                    "textures/cushion/" + name + "_cushion.png"));
        }
    }

    private final ModelCushion model = new ModelCushion();

    public RenderCushion(RenderManager renderManager) {
        super(renderManager);
    }

    @Nullable
    @Override
    protected ResourceLocation getEntityTexture(EntityCushion entity) {
        return TEXTURES.getOrDefault(entity.getColor(), TEXTURES.get(EnumDyeColor.WHITE));
    }

    @Override
    public void doRender(EntityCushion entity, double x, double y, double z,
                         float entityYaw, float partialTicks) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.disableLighting();

        // 模型 16×4×16 像素 → 1.0×0.25 方块（满格大小）
        // 居中盒子，上移半个高度对齐 AABB 底部
        GlStateManager.translate(0.0F, 0.125F, 0.0F);

        bindEntityTexture(entity);
        this.model.render(0.0625F);

        GlStateManager.enableLighting();
        GlStateManager.popMatrix();

        super.doRender(entity, x, y, z, entityYaw, partialTicks);
    }
}
