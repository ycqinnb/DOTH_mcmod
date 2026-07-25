package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.IPlayerModelParts;
import yc.ycqin.doth.IPlayerShadow;
import yc.ycqin.doth.common.capability.CapabilityShadow;
import yc.ycqin.doth.common.skill.NeuroLinkSkill;
import yc.ycqin.doth.event.CapabilityHandler;

/**
 * 客户端请求开始神经链接技能的数据包
 */
public class CPacketNeuroLink implements IMessage {

    public CPacketNeuroLink() {}

    @Override
    public void fromBytes(ByteBuf buf) {
        // 无数据需要读取
    }

    @Override
    public void toBytes(ByteBuf buf) {
        // 无数据需要写入
    }

    public static class Handler implements IMessageHandler<CPacketNeuroLink, IMessage> {
        @Override
        public IMessage onMessage(CPacketNeuroLink message, MessageContext ctx) {
            // 在服务端主线程中执行
            ctx.getServerHandler().player.getServerWorld().addScheduledTask(() -> {
                EntityPlayerMP player = ctx.getServerHandler().player;
                IPlayerShadow shadow = player.getCapability(CapabilityShadow.PLAYER_SHADOW, null);
                if (shadow != null && shadow.isShadowActive()) {
                    NeuroLinkSkill.startChannel(player);
                }
            });
            return null;
        }
    }
}
