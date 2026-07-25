package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.common.Iplayer.IRideableParasite;

public class CPacketFlyState implements IMessage {
    private int entityId;
    private byte flyState;

    public CPacketFlyState() {}

    public CPacketFlyState(int entityId, byte flyState) {
        this.entityId = entityId;
        this.flyState = flyState;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.entityId = buf.readInt();
        this.flyState = buf.readByte();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.entityId);
        buf.writeByte(this.flyState);
    }

    public static class Handler implements IMessageHandler<CPacketFlyState, IMessage> {
        @Override
        public IMessage onMessage(CPacketFlyState msg, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;

            ((WorldServer) player.world).addScheduledTask(() -> {
                Entity entity = player.world.getEntityByID(msg.entityId);
                if (!(entity instanceof IRideableParasite)) return;

                // ✅ 关键校验：只有骑乘者才能修改
                if (entity.getControllingPassenger() != player) return;

                IRideableParasite rideable = (IRideableParasite) entity;

                // ✅ 清理：只保留位0和位1
                byte state = (byte)(msg.flyState & 3);

                // ✅ 服务端设置地面标志
                if (entity.onGround) {
                    state = (byte)(state | 4);
                }

                // ✅ 更新服务端状态
                rideable.setFlyState(state);

                // ✅ 广播给所有客户端
                NetworkHandler.INSTANCE.sendToAllTracking(
                        new PacketFlyStateSync(entity.getEntityId(), state),
                        entity
                );
            });
            return null;
        }
    }
}