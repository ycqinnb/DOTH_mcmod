package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.common.skill.KirinSkillHelper;

public class CPacketKirinExecute implements IMessage {
    private BlockPos pos;

    public CPacketKirinExecute() {}
    public CPacketKirinExecute(BlockPos pos) { this.pos = pos; }

    @Override
    public void fromBytes(ByteBuf buf) {
        pos = new BlockPos(buf.readInt(), buf.readInt(), buf.readInt());
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(pos.getX());
        buf.writeInt(pos.getY());
        buf.writeInt(pos.getZ());
    }

    public static class Handler implements IMessageHandler<CPacketKirinExecute, IMessage> {
        @Override
        public IMessage onMessage(CPacketKirinExecute message, MessageContext ctx) {
            ctx.getServerHandler().player.getServerWorld().addScheduledTask(() -> {
                EntityPlayerMP player = ctx.getServerHandler().player;
                BlockPos pos = message.pos;
                if (!player.world.getBlockState(pos).isFullBlock()) {
                    while (pos.getY() > 0 && player.world.isAirBlock(pos)) pos = pos.down();
                }
                double x = pos.getX() + 0.5;
                double y = pos.getY() + 1.0;
                double z = pos.getZ() + 0.5;

                player.setPositionAndUpdate(x, y, z);
                player.fallDistance = 0.0F;
                KirinSkillHelper.doLifeSteal(player.world, x, y, z, player);
            });
            return null;
        }
    }
}
