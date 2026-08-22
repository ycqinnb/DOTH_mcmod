package yc.ycqin.doth.network;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileKirinSlash;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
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

/**
 * 麒麟次元斩（EntityProjectileKirinSlash）释放请求。
 *
 * 瞄准逻辑：
 *  - 永远以准星指向的生物为目标（服务端射线追踪，参照集束星弹），不允许自动索敌；
 *  - 按住 Shift：允许以任何生物为目标，包括 SRP 寄生兽、创造/旁观玩家；
 *  - 准星没有指向有效目标：沿准心方向放一波大范围扇形次元斩（观赏用）。
 */
public class CPacketKirinSlashRelease implements IMessage {
    private boolean allowAny; // true = shift 按住：允许以任何生物为目标（含寄生兽/创造）
    private float damage;    // 客户端设置的斩击伤害（只影响当前玩家）
    private int count;       // 客户端设置的扇形斩数量（激光网密度）

    public CPacketKirinSlashRelease() {}

    public CPacketKirinSlashRelease(boolean allowAny, float damage, int count) {
        this.allowAny = allowAny;
        this.damage = damage;
        this.count = count;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.allowAny = buf.readBoolean();
        this.damage = buf.readFloat();
        this.count = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(this.allowAny);
        buf.writeFloat(this.damage);
        buf.writeInt(this.count);
    }

    public static class Handler implements IMessageHandler<CPacketKirinSlashRelease, IMessage> {
        @Override
        public IMessage onMessage(CPacketKirinSlashRelease message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                World world = player.world;

                // 永远用准星射线追踪目标；shift 只是放开"任何目标"过滤
                EntityLivingBase target = rayTraceTarget(world, player, 64.0, message.allowAny);

                // 有目标：激光网以目标为中心（带追踪，保证切到目标）
                // 没目标：以准心前方一点为中心，效果相同
                spawnSlashWeb(world, player, message.damage, message.count, target);
            });
            return null;
        }

        /**
         * 从玩家准星射线获取目标实体（被方块挡住的不算）。
         * allowAny=false：跳过 SRP 寄生兽和创造/旁观玩家；
         * allowAny=true：任何 EntityLivingBase 都可以是目标。
         */
        private static EntityLivingBase rayTraceTarget(World world, EntityPlayerMP player, double range, boolean allowAny) {
            Vec3d origin = player.getPositionEyes(1.0F);
            Vec3d lookVec = player.getLook(1.0F);
            Vec3d end = origin.add(lookVec.scale(range));

            RayTraceResult blockHit = world.rayTraceBlocks(origin, end, false, true, true);
            double blockDist = blockHit != null ? origin.distanceTo(blockHit.hitVec) : range;

            EntityLivingBase target = null;
            double closest = Double.MAX_VALUE;
            for (Entity entity : world.getEntitiesWithinAABB(EntityLivingBase.class, player.getEntityBoundingBox().grow(range))) {
                if (entity == player || !entity.isEntityAlive()) continue;
                if (!allowAny) {
                    if (entity instanceof EntityParasiteBase) continue; // 寄生兽需要 shift 才能锁定
                    if (entity instanceof EntityPlayerMP) {
                        EntityPlayerMP p = (EntityPlayerMP) entity;
                        if (p.isSpectator() || p.isCreative()) continue; // 创造/旁观需要 shift 才能锁定
                    }
                }
                RayTraceResult entityHit = entity.getEntityBoundingBox().calculateIntercept(origin, end);
                if (entityHit != null) {
                    double dist = origin.distanceTo(entityHit.hitVec);
                    if (dist <= blockDist && dist < closest) {
                        closest = dist;
                        target = (EntityLivingBase) entity;
                    }
                }
            }
            return target;
        }

        /**
         * 以指定中心点铺一片密集分散的次元斩激光网（蛛网状）。
         * 有目标：中心为目标位置，用带追踪的构造（延迟期跟随目标，保证切到目标）；
         * 无目标：中心为准心前方 14 格，用固定位置构造。
         * 算法参照 SRP 麒麟本体 spawnJudgementCuts：随机角度/距离/俯仰/延迟，
         * 每道斩的轴向与径向偏移垂直（切向），铺成密集网状。
         */
        private static void spawnSlashWeb(World world, EntityPlayerMP player, float damage, int count, EntityLivingBase target) {
            double cx, cy, cz;
            if (target != null) {
                cx = target.posX;
                cy = target.getEntityBoundingBox().minY + target.height * 0.55;
                cz = target.posZ;
            } else {
                Vec3d look = player.getLookVec();
                cx = player.posX + look.x * 14.0;
                cy = player.posY + player.getEyeHeight() * 0.9 + look.y * 14.0;
                cz = player.posZ + look.z * 14.0;
            }

            for (int i = 0; i < count; i++) {
                // 随机角度 → 径向偏移方向
                double angle = world.rand.nextDouble() * Math.PI * 2.0;
                double dirX = Math.cos(angle);
                double dirZ = Math.sin(angle);

                double beforeTarget = 2.0 + world.rand.nextDouble() * 14.0;          // 离中心距离
                double sideOffset = (world.rand.nextDouble() - 0.5) * 8.0;            // 侧向偏移
                double verticalOffset = -4.0 + world.rand.nextDouble() * 10.0;        // 纵向铺开

                double sx = cx - dirX * beforeTarget + (-dirZ) * sideOffset;
                double sy = cy + verticalOffset;
                double sz = cz - dirZ * beforeTarget + dirX * sideOffset;

                // 轴向沿切线方向 → 网状交错
                float yaw = (float) (angle * 180.0 / Math.PI);
                float pitch = -30.0F + world.rand.nextFloat() * 60.0F;
                float roll = world.rand.nextFloat() * 360.0F;
                float length = 16.0F + world.rand.nextFloat() * 14.0F; // 长斩，覆盖范围大
                int delay = world.rand.nextInt(15);                    // 随机延迟，快速连闪
                int grow = 5 + world.rand.nextInt(4);

                EntityProjectileKirinSlash slash;
                if (target != null) {
                    // 有目标：带追踪的构造，斩击中心 = 目标位置 + 偏移，延迟期跟随目标
                    slash = new EntityProjectileKirinSlash(
                            world, player, target, dirX, dirZ, beforeTarget, sideOffset, verticalOffset,
                            yaw, pitch, roll, length, damage, delay, grow, 60);
                } else {
                    // 无目标：固定位置
                    slash = new EntityProjectileKirinSlash(
                            world, player, sx, sy, sz,
                            yaw, pitch, roll, length, damage, delay, grow, 60);
                }
                world.spawnEntity(slash);
            }

            world.playSound(null, player.posX, player.posY + player.height * 0.6, player.posZ,
                    SRPSounds.KIRIN_PROJECTILE_CHARGE, SoundCategory.PLAYERS,
                    4.0F, 0.95F + world.rand.nextFloat() * 0.08F);
            world.playSound(null, cx, cy, cz,
                    SRPSounds.KIRIN_PROJECTILE_SUMMON, SoundCategory.PLAYERS,
                    4.0F, 0.9F + world.rand.nextFloat() * 0.25F);
        }
    }
}
