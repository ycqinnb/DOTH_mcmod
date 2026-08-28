package yc.ycqin.doth.paletree;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import yc.ycqin.doth.DOTHMod;
import yc.ycqin.doth.paletree.block.BlockPaleCore;
import yc.ycqin.doth.paletree.block.BlockPaleLeaves;
import yc.ycqin.doth.paletree.block.BlockPaleLog;
import yc.ycqin.doth.paletree.block.BlockPaleSapling;
import yc.ycqin.doth.paletree.tile.TilePaleCore;
import yc.ycqin.doth.paletree.world.TreeGrowthHandler;

/**
 * 苍白巨树 —— 极寒雪国主能源（整合进 DOTH 模组）
 *
 * 方块/物品/方块实体注册 + 巨树渐进生长 tick 处理。
 * 特性：
 * 1. 树苗种下后用【雪球】右键催熟，可长到世界最高点 y=255
 * 2. 生长时无视沿途方块，直接顶过去覆盖（基岩/屏障除外）
 * 3. 树冠之上有淡蓝色光柱直冲天际（渲染实现，突破 255 限制）
 * 4. 树身由顶端向四周飘散淡蓝色光点特效，树体本身发光
 * 5. 全部方块（原木/树叶/树苗/树心）均为自制贴图
 */
@Mod.EventBusSubscriber(modid = DOTHMod.MODID)
public class PaleTreeRegistry {

    public static final BlockPaleLog PALE_LOG = new BlockPaleLog();
    public static final BlockPaleLeaves PALE_LEAVES = new BlockPaleLeaves();
    public static final BlockPaleSapling PALE_SAPLING = new BlockPaleSapling();
    public static final BlockPaleCore PALE_CORE = new BlockPaleCore();

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().registerAll(PALE_LOG, PALE_LEAVES, PALE_SAPLING, PALE_CORE);
        GameRegistry.registerTileEntity(TilePaleCore.class, new ResourceLocation(DOTHMod.MODID, "pale_core"));
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(
                new ItemBlock(PALE_LOG).setRegistryName(PALE_LOG.getRegistryName()),
                new ItemBlock(PALE_LEAVES).setRegistryName(PALE_LEAVES.getRegistryName()),
                new ItemBlock(PALE_SAPLING).setRegistryName(PALE_SAPLING.getRegistryName()),
                new ItemBlock(PALE_CORE).setRegistryName(PALE_CORE.getRegistryName())
        );
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        TreeGrowthHandler.tick(event);
    }
}
