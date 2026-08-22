package yc.ycqin.doth;

import net.minecraft.init.Blocks;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppedEvent;
import org.apache.logging.log4j.Logger;
import yc.ycqin.doth.proxy.CommonProxy;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Mod(modid = DOTHMod.MODID, name = DOTHMod.NAME, version = DOTHMod.VERSION,dependencies = "required-after:ebwizardry")
public class DOTHMod
{
    public static final String MODID = "doth";
    public static final String NAME = "Diary-Of-The-Hive";
    public static final String VERSION = "1.2.4";

    public static ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    @Mod.Instance(DOTHMod.MODID)
    public static DOTHMod instance;
    @SidedProxy
            (clientSide = "yc.ycqin.doth.proxy.ClientProxy",
                    serverSide = "yc.ycqin.doth.proxy.CommonProxy"
            )
    private static CommonProxy proxy;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event)
    {
        proxy.preInit(event);
    }

    @EventHandler
    public void init(FMLInitializationEvent event)
    {
        // 注册 GUI 处理器（祭坛配方编辑器）
        net.minecraftforge.fml.common.network.NetworkRegistry.INSTANCE.registerGuiHandler(DOTHMod.instance, proxy);
        proxy.init(event);
    }

    @Mod.EventHandler
    public void onServerStopped(FMLServerStoppedEvent event) {
        scheduler.shutdownNow();
    }
}
