package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.common.Iplayer.IPlayerPuller;
import yc.ycqin.doth.common.capability.PlayerPuller;
import yc.ycqin.doth.event.CapabilityHandler;

public class MessagePullBeam implements IMessage {

    public int shooterId;
    public int targetId;
    public int ticks;

    public MessagePullBeam() {
    }

    public MessagePullBeam(int shooterId, int targetId, int ticks) {
        this.shooterId = shooterId;
        this.targetId = targetId;
        this.ticks = ticks;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        shooterId = buf.readInt();
        targetId = buf.readInt();
        ticks = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(shooterId);
        buf.writeInt(targetId);
        buf.writeInt(ticks);
    }

    public static class Handle implements IMessageHandler<MessagePullBeam, IMessage> {
        @Override
        public IMessage onMessage(MessagePullBeam msg, MessageContext ctx) {

            Minecraft.getMinecraft().addScheduledTask(() -> {

                Minecraft mc = Minecraft.getMinecraft();

                if (mc.world == null) {
                    return;
                }

                Entity entity =
                        mc.world.getEntityByID(msg.shooterId);

                if (!(entity instanceof EntityPlayer)) {
                    return;
                }

                EntityPlayer shooter =
                        (EntityPlayer) entity;

                IPlayerPuller cap =
                        shooter.getCapability(
                                CapabilityHandler.PLAYER_PULLER,
                                null
                        );

                if (!(cap instanceof PlayerPuller)) {
                    return;
                }

                PlayerPuller puller =
                        (PlayerPuller) cap;

                if (msg.targetId == -1) {

                    puller.setClientPullState(
                            -1,
                            false
                    );

                } else {

                    puller.setClientPullState(
                            msg.targetId,
                            true
                    );
                }
            });

            return null;
        }
    }
}
