package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class CPacketC2SDropTears implements IMessage {

    private int playerId;

    public CPacketC2SDropTears() {}

    public CPacketC2SDropTears(int playerId) {
        this.playerId = playerId;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        playerId = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(playerId);
    }

    public static class Handler implements IMessageHandler<CPacketC2SDropTears, IMessage> {
        @Override
        public IMessage onMessage(CPacketC2SDropTears message, MessageContext ctx) {
            // 在服务端执行
            ctx.getServerHandler().player.getServerWorld().addScheduledTask(() -> {
                EntityPlayer player = ctx.getServerHandler().player;
                // 校验：只有使用物品的玩家自己才能触发（防止伪造）
                if (player.getEntityId() == message.playerId) {
                    // 广播给所有客户端
                    NetworkHandler.INSTANCE.sendToAll(new SPacketS2CDropTears(message.playerId));
                }
            });
            return null; // 无需回复
        }
    }
}