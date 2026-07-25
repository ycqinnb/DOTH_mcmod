package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.common.skill.KirinSkillHelper;

public class CPacketKirinSkill implements IMessage {
    private BlockPos pos;
    private int duration; // 持续 tick，默认60

    public CPacketKirinSkill() {}
    public CPacketKirinSkill(BlockPos pos,int duration) { this.pos = pos;this.duration = duration; }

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

    public static class Handler implements IMessageHandler<CPacketKirinSkill, IMessage> {
        @Override
        public IMessage onMessage(CPacketKirinSkill message, MessageContext ctx) {
            ctx.getServerHandler().player.getServerWorld().addScheduledTask(() -> {
                SPacketKirinFrameStart framePacket = new SPacketKirinFrameStart(message.pos, 60);
                NetworkHandler.INSTANCE.sendToAll(framePacket);
            });
            return null;
        }
    }
}