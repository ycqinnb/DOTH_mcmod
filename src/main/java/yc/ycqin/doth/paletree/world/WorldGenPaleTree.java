package yc.ycqin.doth.paletree.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import yc.ycqin.doth.paletree.PaleTreeRegistry;
import yc.ycqin.doth.paletree.block.BlockPaleLog;

/**
 * 苍白巨树结构生成器 v2 —— 宏伟版（告别"棒棒糖"）
 *
 * 结构：
 * - 主干：粗壮巨塔，自下而上半径 5→4→3→2，直通世界最高点 y=255
 * - 树冠：三层层叠云冠（下宽上窄的阶梯式穹顶），开阔宏伟
 * - 大枝：4 个高度层 × 6 条粗枝，斜上扫出 14-20 格，枝头挂大叶球
 * - 根部板根：底部两圈向外隆起的根座
 * - 树心：树冠正顶，承载光柱渲染
 *
 * 生成只产出方块清单，实际放置交给 TreeGrowthHandler 渐进执行（不卡服）
 */
public class WorldGenPaleTree {

    public static final int TOP_Y = 255;

    private static final Random RND = new Random();

    public static boolean build(World world, BlockPos saplingPos) {
        int x = saplingPos.getX();
        int z = saplingPos.getZ();
        int baseY = saplingPos.getY();
        int topY = TOP_Y;
        int height = topY - baseY;
        if (height < 20) {
            return false;
        }

        List<BlockEntry> blocks = new ArrayList<>();
        IBlockState log = PaleTreeRegistry.PALE_LOG.getDefaultState().withProperty(BlockPaleLog.AXIS, EnumFacing.Axis.Y);
        IBlockState leaves = PaleTreeRegistry.PALE_LEAVES.getDefaultState();
        IBlockState core = PaleTreeRegistry.PALE_CORE.getDefaultState();
        BlockPos corePos = new BlockPos(x, topY, z);

        // ===== 1) 主干：粗壮巨塔，半径 5→4→3→2 =====
        for (int y = baseY; y <= topY - 6; y++) {
            int dy = y - baseY;
            double f = (double) dy / Math.max(height, 1);
            int r;
            if (f < 0.18) {
                r = 5;
            } else if (f < 0.42) {
                r = 4;
            } else if (f < 0.68) {
                r = 3;
            } else {
                r = 2;
            }
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (dx * dx + dz * dz <= r * r + 0.5) {
                        blocks.add(new BlockEntry(new BlockPos(x + dx, y, z + dz), log));
                    }
                }
            }
        }

        // ===== 2) 三层层叠云冠（下宽上窄的阶梯式穹顶）=====
        // 每层：扁椭球。top 层窄高、下层渐宽渐低，形成层叠感
        int[][] tiers = {
            {-16, 0, 15, 8},     // 顶层：dy -16..0，半径15
            {-34, -18, 21, 8},   // 中层：dy -34..-18，半径21
            {-54, -36, 26, 8}    // 底层：dy -54..-36，半径26
        };
        for (int[] t : tiers) {
            int dy0 = t[0], dy1 = t[1], R = t[2], RY = t[3];
            int dyC = (dy0 + dy1) / 2;
            for (int dy = dy0; dy <= dy1; dy++) {
                double e = 1.0 - Math.pow((double) (dy - dyC) / RY, 2.0);
                if (e <= 0) {
                    continue;
                }
                int r = (int) Math.round(R * Math.sqrt(e));
                int y = topY + dy;
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        double d = Math.sqrt(dx * dx + dz * dz);
                        if (d > r + 0.5) {
                            continue;
                        }
                        // 边缘稀疏 + 局部起伏，自然感
                        if (d > r - 2.5 && RND.nextDouble() < 0.28) {
                            continue;
                        }
                        if (RND.nextDouble() < 0.03) {
                            continue;
                        }
                        BlockPos p = new BlockPos(x + dx, y, z + dz);
                        if (p.equals(corePos)) {
                            continue;
                        }
                        blocks.add(new BlockEntry(p, leaves));
                    }
                }
            }
        }

        // ===== 树心（树冠正顶）=====
        blocks.add(new BlockEntry(corePos, core));

        // ===== 3) 大枝：4 个高度层 × 6 条粗枝，斜上扫出 =====
        double[][] branchDefs = {
            {0.72, 15, 3},   // 高层：较短较细
            {0.52, 18, 3},
            {0.32, 21, 3},
            {0.16, 17, 2}    // 低层：最长最粗，斜上探出
        };
        for (double[] bd : branchDefs) {
            double frac = bd[0];
            int armLen = (int) bd[1];
            int armR = (int) bd[2];
            int by = baseY + (int) (height * frac);
            int count = 6;
            for (int i = 0; i < count; i++) {
                double ang = i * Math.PI * 2.0 / count + frac * 2.0;
                double cx = Math.cos(ang), sz = Math.sin(ang);
                IBlockState branchLog = log.withProperty(BlockPaleLog.AXIS,
                        Math.abs(cx) >= Math.abs(sz) ? EnumFacing.Axis.X : EnumFacing.Axis.Z);
                // 枝干：从树身斜上扫出
                for (int s = 1; s <= armLen; s++) {
                    int bx = x + (int) Math.round(cx * s);
                    int bz = z + (int) Math.round(sz * s);
                    int byy = by + (int) (s * 0.5); // 上翘明显
                    int rr = Math.max(1, (int) Math.round(armR * (1.0 - 0.55 * (double) s / armLen)));
                    for (int dxx = -rr; dxx <= rr; dxx++) {
                        for (int dzz = -rr; dzz <= rr; dzz++) {
                            if (dxx * dxx + dzz * dzz <= rr * rr + 0.5) {
                                blocks.add(new BlockEntry(new BlockPos(bx + dxx, byy, bz + dzz), branchLog));
                            }
                        }
                    }
                }
                // 枝头大叶球
                int tipY = by + (int) (armLen * 0.5);
                int ex = x + (int) Math.round(cx * armLen);
                int ez = z + (int) Math.round(sz * armLen);
                int ballR = armR >= 3 ? 6 : 5;
                for (int ddx = -ballR; ddx <= ballR; ddx++) {
                    for (int ddz = -ballR; ddz <= ballR; ddz++) {
                        for (int ddy = -3; ddy <= 3; ddy++) {
                            double d = Math.sqrt(ddx * ddx + ddz * ddz + ddy * ddy * 2.0);
                            if (d <= ballR + 0.5 && RND.nextDouble() > 0.12) {
                                blocks.add(new BlockEntry(new BlockPos(ex + ddx, tipY + ddy, ez + ddz), leaves));
                            }
                        }
                    }
                }
            }
        }

        // ===== 4) 根部板根：两圈向外隆起的根座 =====
        for (int dx = -8; dx <= 8; dx++) {
            for (int dz = -8; dz <= 8; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d <= 8.5 && d >= 4.5) {
                    blocks.add(new BlockEntry(new BlockPos(x + dx, baseY, z + dz), log));
                }
            }
        }
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d <= 6.5 && d >= 3.5 && RND.nextDouble() < 0.7) {
                    blocks.add(new BlockEntry(new BlockPos(x + dx, baseY + 1, z + dz), log));
                }
            }
        }

        TreeGrowthHandler.start(world, saplingPos, blocks, corePos);
        return true;
    }

    public static class BlockEntry {
        public final BlockPos pos;
        public final IBlockState state;

        public BlockEntry(BlockPos pos, IBlockState state) {
            this.pos = pos;
            this.state = state;
        }
    }
}
