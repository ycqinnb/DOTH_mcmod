package yc.ycqin.doth.network;

import com.hbm.packet.AuxParticlePacketNT;
import com.hbm.packet.PacketDispatcher;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class CPacketAuxP implements IMessage {

        public CPacketAuxP() {}
        @Override
        public void fromBytes(ByteBuf buf) {
        }

        @Override
        public void toBytes(ByteBuf buf) {
        }

        public static class Handler implements IMessageHandler<CPacketAuxP, IMessage> {
            @Override
            public IMessage onMessage(CPacketAuxP message, MessageContext ctx) {
                // 在服务端执行
                ctx.getServerHandler().player.getServerWorld().addScheduledTask(() -> {
                    EntityPlayer player = ctx.getServerHandler().player;
                    NetworkHandler.INSTANCE.sendToAll(new SPacketAuxP(player.getEntityId()));
                });
                return null; // 无需回复
            }
        }
}
