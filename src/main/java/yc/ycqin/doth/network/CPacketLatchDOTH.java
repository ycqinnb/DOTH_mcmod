package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.common.entity.*;

/**
 * 客户端→服务端：发射/收回寄染索
 */
public class CPacketLatchDOTH implements IMessage {

    private boolean sneaking;    // 是否蹲下（决定存储/释放行为）
    private int pointedEntityId; // 指向的实体 ID（-1 表示没有）

    public CPacketLatchDOTH() {}

    public CPacketLatchDOTH(boolean sneaking, int pointedEntityId) {
        this.sneaking = sneaking;
        this.pointedEntityId = pointedEntityId;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.sneaking = buf.readBoolean();
        this.pointedEntityId = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(sneaking);
        buf.writeInt(pointedEntityId);
    }

    public static class Handler implements IMessageHandler<CPacketLatchDOTH, IMessage> {
        @Override
        public IMessage onMessage(CPacketLatchDOTH message, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                // 检查是否感染
                ILatchParasitePlayer pp = LatchCapabilityHandler.get(player);
                if (pp == null || !pp.isParasite() || pp.isHideBarred()) return;

                // 指向的实体（任意 Entity，不只是 Player）
                Entity pointedEntity = message.pointedEntityId > 0
                        ? player.world.getEntityByID(message.pointedEntityId) : null;

                if (pp.getLatch() != null) {
                    // === 已有活跃 latch → 收回 ===
                    EntityLatchDOTH latch = pp.getLatch();
                    if (LatchMathHelper.isBadPosition(latch) || LatchMathHelper.isBadPosition(latch.getVictim())) {
                        if (latch.getVictim() != null) {
                            latch.getVictim().setPositionAndUpdate(
                                    player.posX, player.posY + 0.6F * player.height, player.posZ);
                        }
                        latch.setPositionAndUpdate(
                                player.posX, player.posY + 0.6F * player.height, player.posZ);
                    }

                    EntityLivingBase victim = latch.getVictim();
                    // 蹲下收回 + 附着的是寄生虫 → 尝试存储（先存NBT再setDead！）
                    if (victim instanceof EntityParasiteBase && message.sneaking) {
                        if (!pp.hasStored()) {
                            EntityParasiteBase parasite = (EntityParasiteBase) victim;
                            pp.setStoredParasite(parasite);
                            parasite.setSilent(true);
                            parasite.setDead();
                            player.world.removeEntity(parasite);
                        }
                    }

                    latch.retract();
                    player.world.playSound(null, player.posX, player.posY, player.posZ,
                            SRPSounds.FLESH_EAT, SoundCategory.PLAYERS, 1.0F, 1.0F);
                    pp.setHideCooldown(5);
                } else {
                    // === 无活跃 latch → 发射 ===
                    pp.setHideCooldown(10);
                    if (pp.isHiding()) {
                        pp.setIsHiding(false);
                        pp.setHideCooldown(20);
                    }

                    EntityLatchDOTH latch = new EntityLatchDOTH(player.world, player);
                    pp.setLatch(latch);

                    if (message.sneaking) {
                        EntityParasiteBase stored = pp.getStoredParasite(player.world);
                        if (stored != null) {
                            pp.setStoredNBT(null);
                            stored.particleStatus((byte) 7);
                            stored.setLocationAndAngles(
                                    latch.posX, latch.posY, latch.posZ, 0.0F, 0.0F);
                            player.world.spawnEntity(stored);
                            latch.setVictim(stored);
                        } else {
                            System.out.println("[DOTH DEBUG] getStoredParasite returned null, storedNBT=" + ((LatchParasitePlayer)pp).getStoredNBT());
                            latch.shoot((float) THROW_SNEAK_POWER);
                        }
                    } else {
                        latch.shoot((float) THROW_POWER);
                    }

                    player.world.spawnEntity(latch);

                    // 指向的实体如果有效 → 立即附着
                    //if (pointedEntity instanceof EntityLivingBase && pointedEntity != player
                    //        && player.getDistance(pointedEntity) < 15.0D
                    //        && !ParasiteEventEntity.checkEntity(
                    //                (EntityLivingBase) pointedEntity, NO_ATTACH, false)
                    //        && (LatchParasiteHelper.isParasite((EntityLivingBase) pointedEntity)
                    //        || (!net.minecraftforge.event.ForgeEventFactory.onProjectileImpact(
                    //                latch, new net.minecraft.util.math.RayTraceResult(pointedEntity))
                    //        && latch.hitByEntity(pointedEntity)))) {
                    //    latch.setVictim((EntityLivingBase) pointedEntity);
                    //}

                    latch.playSound(SRPSounds.MUDO_CLOUD, 1.0F, 1.0F);
                    NetworkHandler.INSTANCE.sendToAllTracking(
                            new SPacketLatchTrackDOTH(player.getEntityId(), latch.getEntityId()), latch);
                }
            });
            return null;
        }
    }

    private static final double THROW_POWER = 1.75D;
    private static final double THROW_SNEAK_POWER = 3.0D;
    private static final String[] NO_ATTACH = new String[]{"minecraft:ender_dragon", "srpcotesia:factory"};
}
