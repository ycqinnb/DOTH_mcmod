package yc.ycqin.doth.proxy;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.IGuiHandler;
import yc.ycqin.doth.common.capability.CapabilityShadow;
import yc.ycqin.doth.common.container.ContainerAltarEditor;
import yc.ycqin.doth.common.entity.EntityRegister;
import yc.ycqin.doth.common.entity.LatchCapabilityHandler;
import yc.ycqin.doth.common.item.ItemReg;
import yc.ycqin.doth.common.skill.SkillDragonSlash;
import yc.ycqin.doth.config.ModConfig;
import yc.ycqin.doth.event.CapabilityHandler;
import yc.ycqin.doth.event.DOTHEvent;
import yc.ycqin.doth.network.NetworkHandler;

public class CommonProxy implements IGuiHandler {
    /** GUI ID：祭坛配方编辑器 */
    public static final int GUI_ALTAR_EDITOR = 10;

    public void preInit(FMLPreInitializationEvent event){
        // 初始化配置文件
        ModConfig.init(event.getSuggestedConfigurationFile());
        MinecraftForge.EVENT_BUS.register(ModConfig.class);

        CapabilityHandler.register();
        NetworkHandler.registerMessages();
        MinecraftForge.EVENT_BUS.register(new DOTHEvent());
        MinecraftForge.EVENT_BUS.register(new SkillDragonSlash());
        CapabilityShadow.register();
        LatchCapabilityHandler.register();
        new ItemReg();
        EntityRegister.registerTileEntities();

    }

    public void init(FMLInitializationEvent event){
    }

    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        if (ID == GUI_ALTAR_EDITOR) {
            return new ContainerAltarEditor(player);
        }
        return null;
    }

    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }
}
