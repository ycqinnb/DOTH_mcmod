package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.common.Iplayer.IRideableParasite;

public class CPacketMountRequest implements IMessage {
    private int mountId;
    private boolean mounting; // true=骑乘, false=下马

    public CPacketMountRequest() {}

    public CPacketMountRequest(int mountId, boolean mounting) {
        this.mountId = mountId;
        this.mounting = mounting;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.mountId = buf.readInt();
        this.mounting = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.mountId);
        buf.writeBoolean(this.mounting);
    }

    public static class Handler implements IMessageHandler<CPacketMountRequest, IMessage> {
        @Override
        public IMessage onMessage(CPacketMountRequest msg, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            ((WorldServer) player.world).addScheduledTask(() -> {
                Entity target = player.world.getEntityByID(msg.mountId);
                if (!(target instanceof IRideableParasite)) return;

                if (msg.mounting) {
                    // 骑乘
                    if (player.isRiding()) {
                        player.dismountRidingEntity();
                    }
                    boolean success = player.startRiding(target, true);
                    if (success) {
                        player.rotationYaw = target.rotationYaw;
                        player.rotationPitch = target.rotationPitch;
                        // 广播同步给所有客户端
                        NetworkHandler.INSTANCE.sendToAllTracking(
                                new SPacketMountSync(player.getEntityId(), target.getEntityId(), true),
                                target
                        );
                    }
                } else {
                    // 下马
                    if (player.isRiding()) {
                        player.dismountRidingEntity();
                        NetworkHandler.INSTANCE.sendToAllTracking(
                                new SPacketMountSync(player.getEntityId(), target.getEntityId(), false),
                                target
                        );
                    }
                }
            });
            return null;
        }
    }
}