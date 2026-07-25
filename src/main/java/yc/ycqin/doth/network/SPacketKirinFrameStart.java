package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.client.ClientManager;

public class SPacketKirinFrameStart implements IMessage {
    private BlockPos pos;
    private int duration; // 持续 tick，默认60

    public SPacketKirinFrameStart() {}
    public SPacketKirinFrameStart(BlockPos pos, int duration) {
        this.pos = pos;
        this.duration = duration;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        pos = new BlockPos(buf.readInt(), buf.readInt(), buf.readInt());
        duration = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(pos.getX());
        buf.writeInt(pos.getY());
        buf.writeInt(pos.getZ());
        buf.writeInt(duration);
    }

    public static class Handler implements IMessageHandler<SPacketKirinFrameStart, IMessage> {
        @Override
        public IMessage onMessage(SPacketKirinFrameStart message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                ClientManager.addFrame(message.pos, message.duration, ClientManager.FrameType.KIRIN);
            });
            return null;
        }
    }
}