package yc.ycqin.doth.proxy;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import yc.ycqin.doth.common.capability.CapabilityShadow;
import yc.ycqin.doth.common.entity.EntityRegister;
import yc.ycqin.doth.common.item.ItemReg;
import yc.ycqin.doth.common.skill.SkillDragonSlash;
import yc.ycqin.doth.config.ModConfig;
import yc.ycqin.doth.event.CapabilityHandler;
import yc.ycqin.doth.event.DOTHEvent;
import yc.ycqin.doth.network.NetworkHandler;

public class CommonProxy {
    public void preInit(FMLPreInitializationEvent event){
        // 初始化配置文件
        ModConfig.init(event.getSuggestedConfigurationFile());
        MinecraftForge.EVENT_BUS.register(ModConfig.class);

        CapabilityHandler.register();
        NetworkHandler.registerMessages();
        MinecraftForge.EVENT_BUS.register(new DOTHEvent());
        MinecraftForge.EVENT_BUS.register(new SkillDragonSlash());
        CapabilityShadow.register();
        new ItemReg();
        EntityRegister.registerTileEntities();

    }

    public void init(FMLInitializationEvent event){
    }
}
