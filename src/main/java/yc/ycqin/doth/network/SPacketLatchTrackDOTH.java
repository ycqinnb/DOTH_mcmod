package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.common.entity.EntityLatchDOTH;
import yc.ycqin.doth.common.entity.ILatchParasitePlayer;
import yc.ycqin.doth.common.entity.LatchCapabilityHandler;

/**
 * 服务端→客户端：同步寄染索的 owner 关系
 */
public class SPacketLatchTrackDOTH implements IMessage {

    private int playerId;
    private int latchId;

    public SPacketLatchTrackDOTH() {}

    public SPacketLatchTrackDOTH(int playerId, int latchId) {
        this.playerId = playerId;
        this.latchId = latchId;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.playerId = buf.readInt();
        this.latchId = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(playerId);
        buf.writeInt(latchId);
    }

    public static class Handler implements IMessageHandler<SPacketLatchTrackDOTH, IMessage> {
        @Override
        @SideOnly(Side.CLIENT)
        public IMessage onMessage(SPacketLatchTrackDOTH message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                net.minecraft.world.World world = Minecraft.getMinecraft().world;
                if (world == null) return;

                EntityPlayer player = (EntityPlayer) world.getEntityByID(message.playerId);
                EntityLatchDOTH latch = EntityLatchDOTH.getFromWorld(world, message.latchId);
                if (player == null || latch == null) return;

                ILatchParasitePlayer pp = LatchCapabilityHandler.get(player);
                if (pp == null) return;

                pp.setJawOpenAnimTime(10);
                pp.setHideCooldown(20);
                latch.setOwner(player);
            });
            return null;
        }
    }
}
