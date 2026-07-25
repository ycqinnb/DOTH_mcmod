package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.IPlayerShadow;
import yc.ycqin.doth.common.capability.CapabilityShadow;

public class CPacketToggleShadow implements IMessage {
    private int shadowType;
    public CPacketToggleShadow() {}
    public CPacketToggleShadow(int shadowType) { this.shadowType = shadowType; }
    @Override public void fromBytes(ByteBuf buf) {
        shadowType = buf.readInt();
    }
    @Override public void toBytes(ByteBuf buf) {
        buf.writeInt(shadowType);
    }

    public static class Handler implements IMessageHandler<CPacketToggleShadow, IMessage> {
        @Override
        public IMessage onMessage(CPacketToggleShadow message, MessageContext ctx) {
            ctx.getServerHandler().player.getServerWorld().addScheduledTask(() -> {
                EntityPlayerMP player = ctx.getServerHandler().player;
                IPlayerShadow shadow = player.getCapability(CapabilityShadow.PLAYER_SHADOW, null);
                if (shadow != null) {
                    int newType = message.shadowType;
                    boolean newState;
                    if (shadow.getShadowType() == newType){
                        newState = !shadow.isShadowActive();
                    } else {
                        newState = true;
                    }
                    shadow.setShadowActive(newState);
                    shadow.setShadowType(newType);
                    // 同步给所有追踪该玩家的客户端
                    SPacketSyncShadow packet = new SPacketSyncShadow(player.getEntityId(), newState, shadow.getShadowDamageR(),newType);
                    for (EntityPlayerMP other : player.getServerWorld().getPlayers(EntityPlayerMP.class, p -> true)) {
                        NetworkHandler.INSTANCE.sendTo(packet, other);
                    }
                }
            });
            return null;
        }
    }
}