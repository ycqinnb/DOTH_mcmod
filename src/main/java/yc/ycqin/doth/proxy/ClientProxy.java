package yc.ycqin.doth.proxy;


import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import yc.ycqin.doth.client.ClientManager;
import yc.ycqin.doth.client.CommandFilter;
import yc.ycqin.doth.client.CommandKirinSlash;
import yc.ycqin.doth.client.DOTHKeyBind;
import yc.ycqin.doth.client.gui.GuiAltarEditor;
import yc.ycqin.doth.client.render.LayerParasitePlayerOverlay;
import yc.ycqin.doth.client.render.NeuroLinkWorldRenderer;
import yc.ycqin.doth.client.render.RenderBladeSlash;
import yc.ycqin.doth.client.render.RenderPullBeam;
import yc.ycqin.doth.client.render.shader.ShaderHelper;
import yc.ycqin.doth.common.container.ContainerAltarEditor;
import yc.ycqin.doth.common.entity.EntityRegister;
import yc.ycqin.doth.common.item.ModelReg;
import yc.ycqin.doth.event.ClientEvent;

import java.util.Map;


public class ClientProxy extends CommonProxy {

    public void preInit(FMLPreInitializationEvent event){
        super.preInit(event);
        // 客户端滤镜命令 /dothfilter（纯客户端，不发服务端）
        net.minecraftforge.client.ClientCommandHandler.instance.registerCommand(new CommandFilter());
        // 客户端次元斩命令 /dothslash（纯客户端，只影响当前玩家）
        net.minecraftforge.client.ClientCommandHandler.instance.registerCommand(new CommandKirinSlash());
        EntityRegister.registerRenderers();
        MinecraftForge.EVENT_BUS.register(new ClientEvent());
        MinecraftForge.EVENT_BUS.register(new RenderPullBeam());
        MinecraftForge.EVENT_BUS.register(new NeuroLinkWorldRenderer());
        MinecraftForge.EVENT_BUS.register(new ClientManager());
        MinecraftForge.EVENT_BUS.register(new RenderBladeSlash());
        new ModelReg();
        // 初始化宇宙着色器
        ShaderHelper.initShaders();

    }

    public void init(FMLInitializationEvent event){
        super.init(event);
        // 注册按键
        DOTHKeyBind.register(event);
        Map<String, RenderPlayer> skinMap = Minecraft.getMinecraft().getRenderManager().getSkinMap();
        skinMap.get("default").addLayer(new LayerParasitePlayerOverlay(skinMap.get("default"), false));
        skinMap.get("slim").addLayer(new LayerParasitePlayerOverlay(skinMap.get("slim"), true));

        // 获取动画管理器;


    }

    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (ID == GUI_ALTAR_EDITOR) {
            return new GuiAltarEditor(new ContainerAltarEditor(player));
        }
        return super.getClientGuiElement(ID, player, world, x, y, z);
    }

}
