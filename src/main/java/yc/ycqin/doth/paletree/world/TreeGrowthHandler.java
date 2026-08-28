package yc.ycqin.doth.paletree.world;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.SoundEvents;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import yc.ycqin.doth.paletree.tile.TilePaleCore;

/**
 * 巨树渐进生长：每 tick 放 600 个方块，避免一次性放置卡服。
 * 放置时无视原有方块，直接覆盖（基岩/屏障除外）——对应"有方块遮盖直接顶过去覆盖"。
 * tick 由 PaleTreeRegistry.onWorldTick 转发进来。
 */
public class TreeGrowthHandler {

    private static final int BLOCKS_PER_TICK = 600;
    private static final Map<World, GrowthJob> JOBS = new HashMap<>();

    private static class GrowthJob {
        World world;
        BlockPos origin;
        Deque<WorldGenPaleTree.BlockEntry> queue;
        BlockPos corePos;
    }

    /** 雪球右键树苗时调用；返回是否成功开始生长 */
    public static boolean tryGrow(World world, BlockPos saplingPos) {
        if (world.isRemote) {
            return false;
        }
        for (GrowthJob j : JOBS.values()) {
            if (j.world == world && j.origin.equals(saplingPos)) {
                return false; // 同位置已有生长任务
            }
        }
        return WorldGenPaleTree.build(world, saplingPos);
    }

    public static void start(World world, BlockPos saplingPos, List<WorldGenPaleTree.BlockEntry> blocks, BlockPos corePos) {
        GrowthJob job = new GrowthJob();
        job.world = world;
        job.origin = saplingPos;
        job.queue = new ArrayDeque<>(blocks);
        job.corePos = corePos;
        JOBS.put(world, job);
        world.playSound(null, saplingPos, SoundEvents.BLOCK_ENCHANTMENT_TABLE_USE, SoundCategory.BLOCKS, 1.0F, 0.7F);
    }

    public static void tick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        World world = event.world;
        if (world.isRemote) {
            return;
        }
        GrowthJob job = JOBS.get(world);
        if (job == null) {
            return;
        }
        int placed = 0;
        while (placed < BLOCKS_PER_TICK && !job.queue.isEmpty()) {
            WorldGenPaleTree.BlockEntry entry = job.queue.poll();
            BlockPos p = entry.pos;
            if (world.isBlockLoaded(p)) {
                IBlockState cur = world.getBlockState(p);
                if (cur.getBlock() != Blocks.BEDROCK && cur.getBlock() != Blocks.BARRIER) {
                    world.setBlockState(p, entry.state, 2);
                }
            }
            placed++;
        }
        if (job.queue.isEmpty()) {
            TileEntity te = world.getTileEntity(job.corePos);
            if (te instanceof TilePaleCore) {
                ((TilePaleCore) te).init(job.origin.getY());
            }
            world.playSound(null, job.corePos, SoundEvents.ENTITY_ELDER_GUARDIAN_CURSE, SoundCategory.BLOCKS, 2.0F, 0.8F);
            JOBS.remove(world);
        }
    }
}
