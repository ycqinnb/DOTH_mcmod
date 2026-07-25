package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

import yc.ycqin.doth.common.MoBend.CapabilityPose;
import yc.ycqin.doth.common.MoBend.PoseCapability;

public class CPacketPoseChange implements IMessage {
    private int poseId;
    public CPacketPoseChange() {}
    public CPacketPoseChange(int id) { this.poseId = id; }

    @Override
    public void fromBytes(ByteBuf byteBuf) {
        poseId = byteBuf.readInt();
    }

    @Override
    public void toBytes(ByteBuf byteBuf) {
        byteBuf.writeInt(poseId);
    }

    // 序列化...
    public static class Handler implements IMessageHandler<CPacketPoseChange, IMessage> {
        @Override
        public IMessage onMessage(CPacketPoseChange msg, MessageContext ctx) {
            ctx.getServerHandler().player.getServerWorld().addScheduledTask(() -> {
                EntityPlayerMP player = ctx.getServerHandler().player;
                CapabilityPose.IPoseCapability cap = player.getCapability(CapabilityPose.POSE_CAP, null);
                if (cap != null) {
                    cap.setPoseId(msg.poseId);
                    // 广播给所有玩家（包括自己）
                    NetworkHandler.INSTANCE.sendToAll(new SPacketPoseSync(player.getEntityId(), msg.poseId));
                }
            });
            return null;
        }
    }
}