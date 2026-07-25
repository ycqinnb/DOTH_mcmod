package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.IPlayerModelParts;
import yc.ycqin.doth.event.CapabilityHandler;

public class CPacketToggleMonsterParts implements IMessage {
    public CPacketToggleMonsterParts() {}
    @Override public void fromBytes(ByteBuf buf) {}
    @Override public void toBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<CPacketToggleMonsterParts, IMessage> {
        @Override
        public IMessage onMessage(CPacketToggleMonsterParts message, MessageContext ctx) {
            ctx.getServerHandler().player.getServerWorld().addScheduledTask(() -> {
                EntityPlayer player = ctx.getServerHandler().player;
                IPlayerModelParts parts = player.getCapability(CapabilityHandler.PLAYER_MODEL_PARTS, null);
                if (parts != null) {
                    boolean newState = !parts.useMonsterParts();
                    parts.setUseMonsterParts(newState);
                    // 同步给所有追踪此玩家的客户端
                    SPacketSyncMonsterParts packet = new SPacketSyncMonsterParts(player.getEntityId(), newState);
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