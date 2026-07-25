package yc.ycqin.doth.network;

import com.dhanantry.scapeandrunparasites.entity.EntityOrbVoid;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.IPlayerModelParts;
import yc.ycqin.doth.common.Iplayer.IPlayerOrbVoid;
import yc.ycqin.doth.event.CapabilityHandler;

public class CPacketSpawnOrbVoid implements IMessage {
    public CPacketSpawnOrbVoid() {}
    @Override public void fromBytes(ByteBuf buf) {}
    @Override public void toBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<CPacketSpawnOrbVoid, IMessage> {
        @Override
        public IMessage onMessage(CPacketSpawnOrbVoid message, MessageContext ctx) {
            ctx.getServerHandler().player.getServerWorld().addScheduledTask(() -> {
                EntityPlayer player = ctx.getServerHandler().player;
                IPlayerModelParts parts = player.getCapability(CapabilityHandler.PLAYER_MODEL_PARTS, null);
                //if (parts == null || !parts.useMonsterParts()) return;

                // 在玩家头顶生成黑洞 orb
                double x = player.posX;
                double y = player.posY + 10; // 头顶上方
                double z = player.posZ;

                EntityOrbVoid orb = new EntityOrbVoid(player.world);
                orb.setPosition(x, y, z);
                orb.setStartState(80);
                orb.setFuseState(8); // 存活时间稍长，持续吸引
                ((IPlayerOrbVoid)orb).setOffsetOrb(10.0);
                ((IPlayerOrbVoid)orb).setFollowPlayer(false);
                ((IPlayerOrbVoid)orb).setPlayerOwner(player);
                player.world.spawnEntity(orb);
            });
            return null;
        }
    }
}
