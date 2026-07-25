package yc.ycqin.doth.network;

import com.dhanantry.scapeandrunparasites.SRPMain;
import com.dhanantry.scapeandrunparasites.network.SRPPacketParticle;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class CPacketSpawnFleshParticle implements IMessage {

    public CPacketSpawnFleshParticle() {}

    @Override
    public void fromBytes(ByteBuf buf) {
    }

    @Override
    public void toBytes(ByteBuf buf) {
    }

    public static class Handler implements IMessageHandler<CPacketSpawnFleshParticle, IMessage> {
        @Override
        public IMessage onMessage(CPacketSpawnFleshParticle message, MessageContext ctx) {
            ctx.getServerHandler().player.getServerWorld().addScheduledTask(() -> {
                EntityPlayer player = ctx.getServerHandler().player;

                // 参考 DOTHEvent.onEntityInteract 中的 SRP 粒子生成
                for (int i = 0; i < 15; i++) {
                    double dx = player.world.rand.nextGaussian() * 0.6;
                    double dy = player.world.rand.nextGaussian() * 0.6 + player.height * 0.5;
                    double dz = player.world.rand.nextGaussian() * 0.6;
                    double px = player.posX + dx;
                    double py = player.posY + dy;
                    double pz = player.posZ + dz;

                    SRPMain.network.sendToAll(new SRPPacketParticle(
                            px, py, pz,
                            player.width, player.height,
                            (byte) 1));
                }
            });
            return null;
        }
    }
}
