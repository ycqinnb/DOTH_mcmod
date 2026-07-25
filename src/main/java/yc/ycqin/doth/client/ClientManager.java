package yc.ycqin.doth.client;

import com.dhanantry.scapeandrunparasites.client.SRPClientParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.client.particle.ParticleIceMagic;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@SideOnly(Side.CLIENT)
public class ClientManager {
    private static final Map<BlockPos, FrameEntry> activeFrames = new HashMap<>();

    // 内部类，存储法阵类型和剩余时间
    private static class FrameEntry {
        FrameType type;
        int ticksLeft;

        FrameEntry(FrameType type, int ticksLeft) {
            this.type = type;
            this.ticksLeft = ticksLeft;
        }
    } // 坐标 -> 剩余tick数

    public enum FrameType {
        KIRIN,      // 原版麒麟蓄力法阵（使用 SRPClientParticles.spawnKirinWarning）
        ICE_MAGIC   // 新的冰霜魔法阵（使用 ParticleIceMagic.spawnIceMagic）
    }

    public static void addFrame(BlockPos center, int duration, FrameType type) {
        activeFrames.put(center, new FrameEntry(type, duration));
    }


    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        World world = Minecraft.getMinecraft().world;
        if (world == null) return;

        Iterator<Map.Entry<BlockPos, FrameEntry>> it = activeFrames.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<BlockPos, FrameEntry> entry = it.next();
            BlockPos pos = entry.getKey();
            FrameEntry data = entry.getValue();

            // 根据类型渲染对应的法阵
            renderFrame(world, pos, data.type, data.ticksLeft);

            // 减少剩余时间
            data.ticksLeft--;
            if (data.ticksLeft <= 0) {
                it.remove();
            }
        }
    }

    /**
     * 渲染单个法阵
     */
    private void renderFrame(World world, BlockPos pos, FrameType type, int ticksLeft) {
        switch (type) {
            case KIRIN:
                renderKirinFrame(world, pos, ticksLeft);
                break;
            case ICE_MAGIC:
                renderIceMagicFrame(world, pos, ticksLeft);
                break;
            default:
                // 未知类型，忽略
        }
    }

    /**
     * 麒麟法阵（原版效果）
     */
    private void renderKirinFrame(World world, BlockPos pos, int ticksLeft) {
        // 与原版一致：t 从 1.0 递减到 0，高度上升
        float t = (float) ticksLeft / 60.0f;
        double y = pos.getY() + 1.5 + t;
        double cx = pos.getX() + 0.5;
        double cz = pos.getZ() + 0.5;
        float radiusBig = 6.0F;
        float radiusSmall = 5.5F;
        double base = 0.35;
        double accel = 1.25;
        double spd = base + t * accel;
        long worldTime = world.getTotalWorldTime();
        float angSmall = (float) ((worldTime * spd) % (Math.PI * 2));
        float angBig = (float) ((worldTime * -spd) % (Math.PI * 2));

        // 调用原版寄生虫模组的粒子方法（确保在客户端）
        SRPClientParticles.spawnKirinWarning(world, cx, y, cz, radiusSmall, angSmall, 1);
        SRPClientParticles.spawnKirinWarning(world, cx, y, cz, radiusBig, angBig, 1);
    }

    /**
     * 冰霜魔法阵（新粒子）
     */
    private void renderIceMagicFrame(World world, BlockPos pos, int ticksLeft) {
        // 这里可以自定义参数：大小、旋转角度、持续时间等
        float t = (float) ticksLeft / 60.0f;
        double y = pos.getY() + 1.0 + t * 0.5;   // 也可以上升，但幅度不同
        double cx = pos.getX() + 0.5;
        double cz = pos.getZ() + 0.5;

        // 两个同心圆环，大小可调
        float radiusBig = 6F;
        float radiusSmall = 5.5F;
        double base = 0.35;
        double accel = 1.25;
        double spd = base + t * accel;
        long worldTime = world.getTotalWorldTime();
        float angSmall = (float) ((worldTime * spd) % (Math.PI * 2));
        float angBig = (float) ((worldTime * -spd) % (Math.PI * 2));

        // 调用我们新的粒子静态方法（需要实现）
        ParticleIceMagic.spawnIceMagic(world, cx, y, cz, radiusSmall, angSmall, 1);
        ParticleIceMagic.spawnIceMagic(world, cx, y, cz, radiusBig, angBig, 1);
    }

    /**
     * 清空所有法阵（例如切换维度时）
     */
    public static void clear() {
        activeFrames.clear();
    }

    @SubscribeEvent
    public static void onWorldUnload(WorldEvent.Unload event) {
        if (event.getWorld().isRemote) {
            ClientManager.clear();
        }
    }
}
