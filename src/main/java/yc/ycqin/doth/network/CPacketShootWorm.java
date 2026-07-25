package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.IPlayerModelParts;
import yc.ycqin.doth.common.entity.EntityWormProjectile;
import yc.ycqin.doth.event.CapabilityHandler;

public class CPacketShootWorm implements IMessage {
    public CPacketShootWorm() {}
    @Override public void fromBytes(ByteBuf buf) {}
    @Override public void toBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<CPacketShootWorm, IMessage> {
        @Override
        public IMessage onMessage(CPacketShootWorm message, MessageContext ctx) {
            ctx.getServerHandler().player.getServerWorld().addScheduledTask(() -> {
                EntityPlayer player = ctx.getServerHandler().player;
                IPlayerModelParts parts = player.getCapability(CapabilityHandler.PLAYER_MODEL_PARTS, null);
                if (parts != null && parts.useMonsterParts()) {
                    // 创建弹射物并发射
                    EntityWormProjectile projectile = new EntityWormProjectile(player.world, player);
                    projectile.shoot(player, player.rotationPitch, player.rotationYaw, 0.0F, 1.5F, 1.0F);
                    player.world.spawnEntity(projectile);
                }
            });
            return null;
        }
    }
}