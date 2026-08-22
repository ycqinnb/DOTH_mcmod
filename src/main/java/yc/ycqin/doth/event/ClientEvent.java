package yc.ycqin.doth.event;

import codechicken.lib.util.TransformUtils;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.RayTraceResult;
import net.minecraftforge.client.event.*;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.BufferUtils;
import yc.ycqin.doth.DOTHMod;
import yc.ycqin.doth.IPlayerModelParts;
import yc.ycqin.doth.IPlayerShadow;
import yc.ycqin.doth.client.render.ShadowHebluRenderer;
import yc.ycqin.doth.client.render.ShadowKirinRenderer;
import yc.ycqin.doth.client.render.item.CosmicItemRender;
import yc.ycqin.doth.client.render.shader.CosmicShaderHelper;
import yc.ycqin.doth.common.capability.CapabilityShadow;
import yc.ycqin.doth.common.entity.EntityLatchDOTH;
import yc.ycqin.doth.config.ModConfig;

import java.nio.FloatBuffer;

@SideOnly(Side.CLIENT)
public class ClientEvent {

    public static FloatBuffer cosmicUVs = BufferUtils.createFloatBuffer(4 * 10);

    @SubscribeEvent
    @SideOnly(Side.CLIENT)
    public void onModelBake(ModelBakeEvent event) {
        if (!ModConfig.cosmicRenderEnabled) return;
        ModelResourceLocation swordLocation = new ModelResourceLocation(
                new ResourceLocation(DOTHMod.MODID, "blue_creeper_sword"),
                "inventory"
        );

        IBakedModel originalModel = event.getModelRegistry().getObject(swordLocation);
        if (originalModel == null) {
            System.err.println("[doth] Failed to find model for blue_creeper_sword!");
            return;
        }

        CosmicItemRender cosmicModel = new CosmicItemRender(
                TransformUtils.DEFAULT_ITEM,
                originalModel
        );

        event.getModelRegistry().putObject(swordLocation, cosmicModel);
        System.out.println("[doth] Blue Creeper Sword model replaced with CosmicItemRender!");
    }

    @SubscribeEvent
    public void onDrawScreenPre(GuiScreenEvent.DrawScreenEvent.Pre event) {
        CosmicShaderHelper.inventoryRender = true;
    }

    @SubscribeEvent
    public void onDrawScreenPost(GuiScreenEvent.DrawScreenEvent.Post event) {
        CosmicShaderHelper.inventoryRender = false;
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;

        if (COSMIC_SLOTS == null || COSMIC_SLOTS[0] == null) {
            return;
        }

        cosmicUVs = BufferUtils.createFloatBuffer(4 * COSMIC_SLOTS.length);
        for (TextureAtlasSprite sprite : COSMIC_SLOTS) {
            cosmicUVs.put(sprite.getMinU());
            cosmicUVs.put(sprite.getMinV());
            cosmicUVs.put(sprite.getMaxU());
            cosmicUVs.put(sprite.getMaxV());
        }
        cosmicUVs.flip();
    }

    public static TextureAtlasSprite NEBULA;
    public static TextureAtlasSprite RRWSCX_STAR;
    public static TextureAtlasSprite RED_STAR;
    public static TextureAtlasSprite BLANK;
    public static TextureAtlasSprite[] COSMIC_SLOTS = new TextureAtlasSprite[10];


    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        AbstractClientPlayer player = (AbstractClientPlayer) event.getEntityPlayer();
        IPlayerModelParts parts = player.getCapability(CapabilityHandler.PLAYER_MODEL_PARTS, null);
        if (parts == null || !parts.useMonsterParts()) {
            return;
        }

        RenderPlayer renderer = event.getRenderer();
        ModelPlayer model = renderer.getMainModel();

        // 隐藏原版头部和身体（避免与寄生虫模型重叠）
        model.bipedHead.showModel = false;
        model.bipedHeadwear.showModel = false;  // 头盔层也隐藏
        model.bipedBody.showModel = false;

        // 手臂和腿不隐藏，因为它们会被寄生虫模型的 parent 机制借用
    }


    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onRenderPlayerLowest(RenderPlayerEvent.Pre event) {
        AbstractClientPlayer player = (AbstractClientPlayer) event.getEntityPlayer();
        IPlayerModelParts parts = player.getCapability(CapabilityHandler.PLAYER_MODEL_PARTS, null);
        if (parts == null || !parts.useMonsterParts()) {
            return;
        }

        RenderPlayer renderer = event.getRenderer();
        ModelPlayer model = renderer.getMainModel();

        // 再次确保隐藏（如果其他 mod 不小心恢复了）
        model.bipedHead.showModel = false;
        model.bipedHeadwear.showModel = false;
        model.bipedBody.showModel = false;
    }

    @SubscribeEvent
    public void onRenderGameOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        if (player == null) return;

        // 检查条件：空手、蹲下、准星指向寄生虫实体
        boolean emptyHand = player.getHeldItemMainhand().isEmpty();
        RayTraceResult rayTrace = mc.objectMouseOver;
        boolean targetingParasite = rayTrace != null && rayTrace.typeOfHit == RayTraceResult.Type.ENTITY
                && rayTrace.entityHit instanceof EntityParasiteBase && !(rayTrace.entityHit instanceof EntityLatchDOTH);
        IPlayerModelParts parts = player.getCapability(CapabilityHandler.PLAYER_MODEL_PARTS, null);
        boolean isIn = parts != null && parts.useMonsterParts();
        if (emptyHand && targetingParasite &&isIn) {
            // 获取屏幕分辨率
            ScaledResolution res = event.getResolution();
            int centerX = res.getScaledWidth() / 2;
            int centerY = res.getScaledHeight() / 2;
            FontRenderer font = mc.fontRenderer;
            String text = "潜行+鼠标右键以溶解";
            int textWidth = font.getStringWidth(text);
            int textX = centerX - textWidth / 2;
            // 绘制白色文字
            font.drawString(text, textX, centerY, 0xFFFFFF, true);
        }
    }

    private final ShadowHebluRenderer shadowRenderer =
            new ShadowHebluRenderer();
    private final ShadowKirinRenderer shadowRendererKL =
            new ShadowKirinRenderer();

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        EntityPlayer player = event.player;
        if (player.world.isRemote) {
            IPlayerShadow shadow = player.getCapability(CapabilityShadow.PLAYER_SHADOW, null);
            if (shadow != null) {
                shadow.updateDamageR();
                if (shadow.isShadowActive()){
                    if (shadow.getShadowType() == 1){
                        shadowRenderer.getFakeEntity(player).onUpdate();
                    } else {
                        shadowRendererKL.getFakeEntity(player).onUpdate();
                    }
                }
            }
        }
    }


    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onGuiOpen(GuiOpenEvent event) {
        if (event.getGui() instanceof GuiGameOver) {
            EntityPlayerSP player = Minecraft.getMinecraft().player;
            IPlayerShadow shadow = player.getCapability(CapabilityShadow.PLAYER_SHADOW, null);
            if (shadow != null) {
                if (shadow.isShadowActive()){
                    event.setCanceled(true);
                }
            }
        }
    }


    @SubscribeEvent
    public void onRenderPlayerPost(RenderPlayerEvent.Post event) {

        EntityPlayer player = event.getEntityPlayer();

        IPlayerShadow shadow =
                player.getCapability(CapabilityShadow.PLAYER_SHADOW, null);

        if (shadow == null || !shadow.isShadowActive()) {
            return;
        }

        if (Minecraft.getMinecraft().player == player && Minecraft.getMinecraft().gameSettings.thirdPersonView == 0) {
            return;
        }

        if (shadow.getShadowType() == 1){
            shadowRenderer.render(
                    player,
                    event.getX(),
                    event.getY(),
                    event.getZ(),
                    event.getPartialRenderTick()
            );
        } else {
            shadowRendererKL.render(
                    player,
                    event.getX(),
                    event.getY(),
                    event.getZ(),
                    event.getPartialRenderTick()
            );
        }
    }

    @SubscribeEvent
    public void onTextureStitch(TextureStitchEvent.Pre event) {
        System.out.println("[doth] Registering textures");

        event.getMap().registerSprite(new ResourceLocation("doth", "blocks/jitan"));
        event.getMap().registerSprite(new ResourceLocation(DOTHMod.MODID, "items/blue_creeper_sword_mask"));
        event.getMap().registerSprite(new ResourceLocation(DOTHMod.MODID, "textures/gui/tooltip_decor.png"));

        NEBULA = event.getMap().registerSprite(new ResourceLocation(DOTHMod.MODID, "shader/blue_creeper"));
        RRWSCX_STAR = event.getMap().registerSprite(new ResourceLocation(DOTHMod.MODID, "shader/rrwscx"));
        RED_STAR = event.getMap().registerSprite(new ResourceLocation(DOTHMod.MODID, "shader/red_star"));
        BLANK = event.getMap().registerSprite(new ResourceLocation(DOTHMod.MODID, "shader/blank"));

        for (int i = 0; i < 10; i++) {
            COSMIC_SLOTS[i] = NEBULA;
        }
    }
}
