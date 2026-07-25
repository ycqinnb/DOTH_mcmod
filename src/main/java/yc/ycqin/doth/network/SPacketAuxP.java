package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.client.ClientManager;
import yc.ycqin.doth.util.ParticleHelper;

public class SPacketAuxP implements IMessage {
    private int player_id;

    public SPacketAuxP() {}
    public SPacketAuxP(int player_id) {
        this.player_id = player_id;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        player_id = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(player_id);
    }

    public static class Handler implements IMessageHandler<SPacketAuxP, IMessage> {
        @Override
        @SideOnly(Side.CLIENT)
        public IMessage onMessage(SPacketAuxP message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                Entity entity = Minecraft.getMinecraft().world.getEntityByID(message.player_id);
                if (entity != null){
                    ParticleHelper.spawnBloodSpit(entity);
                }
            });
            return null;
        }
    }
}
