package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.common.skill.SkillDragonSlash;

/**
 * 客户端 → 服务端：请求执行神龙剑天降分尸
 */
public class CPacketDragonSlash implements IMessage {

    private int targetEntityId;

    public CPacketDragonSlash() {}

    public CPacketDragonSlash(int targetEntityId) {
        this.targetEntityId = targetEntityId;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.targetEntityId = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(this.targetEntityId);
    }

    public static class Handler implements IMessageHandler<CPacketDragonSlash, IMessage> {
        @Override
        public IMessage onMessage(CPacketDragonSlash msg, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                SkillDragonSlash.startDragonSlash(player, msg.targetEntityId);
            });
            return null;
        }
    }
}
