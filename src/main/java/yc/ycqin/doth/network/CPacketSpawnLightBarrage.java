package yc.ycqin.doth.network;

import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileHebluLight;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigMobs;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class CPacketSpawnLightBarrage implements IMessage {
    private boolean forceTarget;

    public CPacketSpawnLightBarrage() {}

    public CPacketSpawnLightBarrage(boolean forceTarget) {
        this.forceTarget = forceTarget;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.forceTarget = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.forceTarget);
    }

    // ===================== 重点：Handler 里直接写逻辑 =====================
    public static class Handler implements IMessageHandler<CPacketSpawnLightBarrage, IMessage> {

        @Override
        public IMessage onMessage(CPacketSpawnLightBarrage msg, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                World world = player.world;

                // ----- 服务端射线追踪（完全在服务端执行）-----
                Vec3d origin = player.getPositionEyes(1.0F);
                Vec3d lookVec = player.getLook(1.0F);
                double range = 64.0; // 可调
                Vec3d end = origin.add(lookVec.scale(range));

                // 先检测方块（看是否被挡住）
                RayTraceResult blockHit = world.rayTraceBlocks(origin, end, false, true, true);
                double blockDist = blockHit != null ? origin.distanceTo(blockHit.hitVec) : range;

                // 检测实体（遍历路径上的实体）
                EntityLivingBase target = null;
                double closestDist = Double.MAX_VALUE;

                // 获取一定范围内的所有实体
                for (Entity entity : world.getEntitiesWithinAABB(EntityLivingBase.class,
                        player.getEntityBoundingBox().grow(range))) {
                    if (entity == player) continue;
                    // 过滤创造/旁观（除非强制）
                    if (!msg.forceTarget && entity instanceof EntityPlayerMP) {
                        EntityPlayerMP p = (EntityPlayerMP) entity;
                        if (p.isCreative() || p.isSpectator()) continue;
                    }
                    // 检测射线与实体碰撞箱的交点
                    RayTraceResult entityHit = entity.getEntityBoundingBox().calculateIntercept(origin, end);
                    if (entityHit != null) {
                        double dist = origin.distanceTo(entityHit.hitVec);
                        // 实体必须在方块之前（如果没撞方块，dist < range）
                        if (dist <= blockDist && dist < closestDist) {
                            closestDist = dist;
                            target = (EntityLivingBase) entity;
                        }
                    }
                }

                // 如果没找到目标，target 为 null，弹幕将沿视线方向盲射
                // 下面调用生成弹幕的代码（沿用之前写的静态方法或直接内联）
                spawnBarrage(world, player, target, msg.forceTarget);
            });
            return null;
        }

        private void spawnBarrage(World world, EntityPlayerMP player, EntityLivingBase target, boolean forceTarget) {
            Vec3d look = player.getLookVec();
            double startX = player.posX + look.x * 2.5;
            double startY = player.posY + player.height * 0.7 + 1.2;
            double startZ = player.posZ + look.z * 2.5;

            world.playSound(null, player.posX, player.posY + player.height * 0.6, player.posZ,
                    SRPSounds.HEBLU_BELL_CHARGEUP, SoundCategory.PLAYERS, 5.0F,
                    0.75F + world.rand.nextFloat() * 0.08F);

            int count = Math.max(1, SRPConfigMobs.hebluLightBarrageCount);

            for (int i = 0; i < count; i++) {
                double x = startX + (world.rand.nextDouble() - 0.5) * 3.5;
                double y = startY + (world.rand.nextDouble() - 0.5) * 2.5;
                double z = startZ + (world.rand.nextDouble() - 0.5) * 3.5;

                EntityProjectileHebluLight shard = new EntityProjectileHebluLight(world, player, target, x, y, z, forceTarget);
                world.spawnEntity(shard);
            }
        }
    }
}
