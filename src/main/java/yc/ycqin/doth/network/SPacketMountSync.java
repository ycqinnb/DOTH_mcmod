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

public class SPacketMountSync implements IMessage {
    private int playerId;
    private int mountId;
    private boolean mounting;

    public SPacketMountSync() {}

    public SPacketMountSync(int playerId, int mountId, boolean mounting) {
        this.playerId = playerId;
        this.mountId = mountId;
        this.mounting = mounting;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.playerId = buf.readInt();
        this.mountId = buf.readInt();
        this.mounting = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.playerId);
        buf.writeInt(this.mountId);
        buf.writeBoolean(this.mounting);
    }

    public static class Handler implements IMessageHandler<SPacketMountSync, IMessage> {
        @SideOnly(Side.CLIENT)
        @Override
        public IMessage onMessage(SPacketMountSync msg, MessageContext ctx) {
            // 客户端执行
            Minecraft mc = Minecraft.getMinecraft();
            EntityPlayer player = mc.player;
            if (player == null) return null;

            mc.addScheduledTask(() -> {
                Entity mount = player.world.getEntityByID(msg.mountId);
                Entity rider = player.world.getEntityByID(msg.playerId);

                if (!(mount instanceof IRideableParasite)) return;
                if (rider == null) return;

                if (msg.mounting) {
                    // ✅ 骑乘：强制建立关系
                    if (!rider.isRiding()) {
                        rider.startRiding(mount, true);
                        rider.rotationYaw = mount.rotationYaw;
                        rider.rotationPitch = mount.rotationPitch;
                    }
                } else {
                    // ✅ 下马
                    if (rider.isRiding() && rider.getRidingEntity() == mount) {
                        rider.dismountRidingEntity();
                    }
                }
            });
            return null;
        }
    }
}