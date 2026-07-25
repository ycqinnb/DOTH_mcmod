package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.IPlayerModelParts;
import yc.ycqin.doth.event.CapabilityHandler;

public class SPacketSyncTextureVariant implements IMessage {
    private int entityId;
    private int variant;

    public SPacketSyncTextureVariant() {}
    public SPacketSyncTextureVariant(int entityId, int variant) {
        this.entityId = entityId;
        this.variant = variant;
    }

    @Override public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        variant = buf.readInt();
    }
    @Override public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeInt(variant);
    }

    public static class Handler implements IMessageHandler<SPacketSyncTextureVariant, IMessage> {
        @SideOnly(Side.CLIENT)
        @Override
        public IMessage onMessage(SPacketSyncTextureVariant msg, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                Entity entity = Minecraft.getMinecraft().world.getEntityByID(msg.entityId);
                if (entity instanceof EntityPlayer) {
                    IPlayerModelParts parts = entity.getCapability(CapabilityHandler.PLAYER_MODEL_PARTS, null);
                    if (parts != null) {
                        parts.setTextureVariant(msg.variant);
                    }
                }
            });
            return null;
        }
    }
}
