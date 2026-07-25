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
import yc.ycqin.doth.common.MoBend.CapabilityPose;


public class SPacketPoseSync implements IMessage {
    private int entityId, poseId;

    public SPacketPoseSync() {
    }

    public SPacketPoseSync(int entityId, int poseId) {
        this.entityId = entityId;
        this.poseId = poseId;
    }

    @Override
    public void fromBytes(ByteBuf byteBuf) {
        entityId = byteBuf.readInt();
        poseId = byteBuf.readInt();
    }

    @Override
    public void toBytes(ByteBuf byteBuf) {
        byteBuf.writeInt(entityId);
        byteBuf.writeInt(poseId);
    }

    public static class Handler implements IMessageHandler<SPacketPoseSync, IMessage> {
        @Override
        @SideOnly(Side.CLIENT)
        public IMessage onMessage(SPacketPoseSync msg, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                Entity entity = Minecraft.getMinecraft().world.getEntityByID(msg.entityId);
                if (entity instanceof EntityPlayer) {
                    CapabilityPose.IPoseCapability cap = entity.getCapability(CapabilityPose.POSE_CAP, null);
                    if (cap != null) cap.setPoseId(msg.poseId);
                }
            });
            return null;
        }
    }
}
