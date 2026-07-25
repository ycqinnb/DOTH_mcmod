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
import yc.ycqin.doth.common.Iplayer.IRideableParasite;

public class PacketFlyStateSync implements IMessage {
    private int entityId;
    private byte flyState;

    public PacketFlyStateSync() {}
    public PacketFlyStateSync(int entityId, byte flyState) {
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

    public static class Handler implements IMessageHandler<PacketFlyStateSync, IMessage> {
        @SideOnly(Side.CLIENT)
        @Override
        public IMessage onMessage(PacketFlyStateSync msg, MessageContext ctx) {
            Minecraft mc = Minecraft.getMinecraft();
            EntityPlayer player = mc.player;
            if (player == null) return null;

            mc.addScheduledTask(() -> {
                Entity entity = player.world.getEntityByID(msg.entityId);
                if (entity instanceof IRideableParasite) {
                    // ✅ 客户端直接同步服务端状态
                    ((IRideableParasite) entity).setFlyState(msg.flyState);
                }
            });
            return null;
        }
    }
}
