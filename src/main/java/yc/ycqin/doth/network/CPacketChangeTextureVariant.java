package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.IPlayerModelParts;
import yc.ycqin.doth.event.CapabilityHandler;

public class CPacketChangeTextureVariant implements IMessage {
    // 无需携带数据，服务端直接循环切换变体（0→1→0…）
    public CPacketChangeTextureVariant() {}

    @Override public void fromBytes(ByteBuf buf) {}
    @Override public void toBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<CPacketChangeTextureVariant, IMessage> {
        @Override
        public IMessage onMessage(CPacketChangeTextureVariant msg, MessageContext ctx) {
            ctx.getServerHandler().player.getServerWorld().addScheduledTask(() -> {
                EntityPlayer player = ctx.getServerHandler().player;
                IPlayerModelParts parts = player.getCapability(CapabilityHandler.PLAYER_MODEL_PARTS, null);
                if (parts != null && parts.useMonsterParts()) {
                    // 循环切换 0 ↔ 1
                    int current = parts.getTextureVariant();
                    int next = (current + 1) % 2;
                    parts.setTextureVariant(next);

                    // 同步给所有追踪者
                    SPacketSyncTextureVariant packet = new SPacketSyncTextureVariant(player.getEntityId(), next);
                    for (EntityPlayer other : player.world.playerEntities) {
                        if (other instanceof EntityPlayerMP) {
                            NetworkHandler.INSTANCE.sendTo(packet, (EntityPlayerMP) other);
                        }
                    }
                }
            });
            return null;
        }
    }
}
