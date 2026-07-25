package yc.ycqin.doth.network;

import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.common.entity.EntityIceMagicPro;

public class SPacketIceExplosion implements IMessage {
    private double x, y, z;

    public SPacketIceExplosion() {}

    public SPacketIceExplosion(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        x = buf.readDouble();
        y = buf.readDouble();
        z = buf.readDouble();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeDouble(x);
        buf.writeDouble(y);
        buf.writeDouble(z);
    }

    public static class Handler implements IMessageHandler<SPacketIceExplosion, IMessage> {
        @SideOnly(Side.CLIENT)
        @Override
        public IMessage onMessage(SPacketIceExplosion message, MessageContext ctx) {
            Minecraft.getMinecraft().addScheduledTask(() -> {
                EntityIceMagicPro.spawnExplosionParticlesClient(
                        Minecraft.getMinecraft().world,
                        new Vec3d(message.x, message.y, message.z)
                );
            });
            return null;
        }
    }
}
