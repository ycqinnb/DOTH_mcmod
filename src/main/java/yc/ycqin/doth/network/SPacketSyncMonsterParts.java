package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.IPlayerModelParts;
import yc.ycqin.doth.event.CapabilityHandler;

public class SPacketSyncMonsterParts implements IMessage {
    private int entityId;
    private boolean useMonsterParts;

    public SPacketSyncMonsterParts() {}
    public SPacketSyncMonsterParts(int entityId, boolean useMonsterParts) {
        this.entityId = entityId;
        this.useMonsterParts = useMonsterParts;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        useMonsterParts = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeBoolean(useMonsterParts);
    }

    public static class Handler implements IMessageHandler<SPacketSyncMonsterParts, IMessage> {
        @Override
        public IMessage onMessage(SPacketSyncMonsterParts message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                Entity entity = Minecraft.getMinecraft().world.getEntityByID(message.entityId);
                if (entity instanceof EntityPlayer) {
                    IPlayerModelParts parts = entity.getCapability(CapabilityHandler.PLAYER_MODEL_PARTS, null);
                    if (parts != null) {
                        parts.setUseMonsterParts(message.useMonsterParts);
                    }
                }
            });
            return null;
        }
    }
}