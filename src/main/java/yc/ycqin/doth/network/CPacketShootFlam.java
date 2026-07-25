package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityFlam;
import yc.ycqin.doth.IPlayerModelParts;
import yc.ycqin.doth.common.Iplayer.IPlayerFlam;
import yc.ycqin.doth.event.CapabilityHandler;
import yc.ycqin.doth.server.PlayerFlamManager;

public class CPacketShootFlam implements IMessage {
    public CPacketShootFlam() {}

    @Override
    public void fromBytes(ByteBuf buf) {}

    @Override
    public void toBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<CPacketShootFlam, IMessage> {
        @Override
        public IMessage onMessage(CPacketShootFlam message, MessageContext ctx) {
            ctx.getServerHandler().player.getServerWorld().addScheduledTask(() -> {
                EntityPlayerMP player = ctx.getServerHandler().player;

                // 检查是否处于感染变形状态
                IPlayerModelParts parts = player.getCapability(CapabilityHandler.PLAYER_MODEL_PARTS, null);
                if (parts == null || !parts.useMonsterParts()) return;

                // 1. 如果玩家已有活跃的援助泡，先将其引爆
                EntityFlam oldFlam = PlayerFlamManager.getActiveFlam(player, player.world);
                if (oldFlam != null) {
                    ((IPlayerFlam) oldFlam).detonate();
                    return;
                }

                // 2. 创建新的援助泡
                EntityFlam flam = new EntityFlam(player.world);
                flam.setPosition(player.posX, player.posY + player.getEyeHeight() - 0.2, player.posZ);

                // 计算发射方向（速度）
                float pitch = player.rotationPitch;
                float yaw = player.rotationYaw;
                double speed = 1.2;
                double velX = -MathHelper.sin(yaw * 0.017453292F) * MathHelper.cos(pitch * 0.017453292F) * speed;
                double velY = -MathHelper.sin(pitch * 0.017453292F) * speed;
                double velZ = MathHelper.cos(yaw * 0.017453292F) * MathHelper.cos(pitch * 0.017453292F) * speed;
                flam.motionX = velX;
                flam.motionY = velY;
                flam.motionZ = velZ;


                ((IPlayerFlam) flam).setPlayerFather(player);

                // 添加至世界
                player.world.spawnEntity(flam);
                PlayerFlamManager.registerFlam(player, flam);
            });
            return null;
        }
    }
}