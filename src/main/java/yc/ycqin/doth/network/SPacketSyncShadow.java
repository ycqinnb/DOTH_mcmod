package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.IPlayerShadow;
import yc.ycqin.doth.common.capability.CapabilityShadow;

public class SPacketSyncShadow implements IMessage {
    private int entityId;
    private boolean active;
    private float damageR;
    private int shadowType;

    public SPacketSyncShadow() {}
    public SPacketSyncShadow(int entityId, boolean active, float damageR,int shadowType) {
        this.entityId = entityId;
        this.active = active;
        this.damageR = damageR;
        this.shadowType = shadowType;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        active = buf.readBoolean();
        damageR = buf.readFloat();
        shadowType = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeBoolean(active);
        buf.writeFloat(damageR);
        buf.writeInt(shadowType);
    }

    public static class Handler implements IMessageHandler<SPacketSyncShadow, IMessage> {
        @Override
        public IMessage onMessage(SPacketSyncShadow message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                Entity entity = Minecraft.getMinecraft().world.getEntityByID(message.entityId);
                if (entity instanceof EntityPlayer) {
                    IPlayerShadow shadow = entity.getCapability(CapabilityShadow.PLAYER_SHADOW, null);
                    if (shadow != null) {
                        shadow.setShadowActive(message.active);
                        shadow.setShadowDamageR(message.damageR);
                        shadow.setShadowType(message.shadowType);
                    }
                }
            });
            return null;
        }
    }
}
