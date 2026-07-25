package yc.ycqin.doth.common.block;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import yc.ycqin.doth.DOTHMod;

@Mod.EventBusSubscriber(modid = DOTHMod.MODID)
public class BlockReg {
    public static final BlockAltarController ALTAR_CONTROLLER = new BlockAltarController();
    public static final BlockWhiteVerticalSlab WHITE_VERTICAL_SLAB = new BlockWhiteVerticalSlab();
    public static final BlockBlueCreeper BLUE_CREEPER_BLOCK = new BlockBlueCreeper();
    public static final BlockRrwscx RRWSCX_BLOCK = new BlockRrwscx();
    public static final BlockGazeOfOrigin GAZE_OF_ORIGIN = new BlockGazeOfOrigin();

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().register(ALTAR_CONTROLLER);
        event.getRegistry().register(WHITE_VERTICAL_SLAB);
        event.getRegistry().register(BLUE_CREEPER_BLOCK);
        event.getRegistry().register(RRWSCX_BLOCK);
        event.getRegistry().register(GAZE_OF_ORIGIN);
    }

    // 同样需要注册 ItemBlock，否则方块无法在物品栏显示
    @SubscribeEvent
    public static void registerItemBlocks(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(new ItemBlock(ALTAR_CONTROLLER).setRegistryName(ALTAR_CONTROLLER.getRegistryName()));
        event.getRegistry().register(new ItemBlock(WHITE_VERTICAL_SLAB).setRegistryName(WHITE_VERTICAL_SLAB.getRegistryName()));
        event.getRegistry().register(new ItemBlock(BLUE_CREEPER_BLOCK).setRegistryName(BLUE_CREEPER_BLOCK.getRegistryName()));
        event.getRegistry().register(new ItemBlock(RRWSCX_BLOCK).setRegistryName(RRWSCX_BLOCK.getRegistryName()));
        event.getRegistry().register(new ItemBlock(GAZE_OF_ORIGIN).setRegistryName(GAZE_OF_ORIGIN.getRegistryName()));
    }
}
