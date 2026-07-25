package yc.ycqin.doth.network;

import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileAlafhaBall;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.IPlayerModelParts;
import yc.ycqin.doth.event.CapabilityHandler;

public class CPacketShootAlafhaBall implements IMessage {
    public CPacketShootAlafhaBall() {}
    @Override public void fromBytes(ByteBuf buf) {}
    @Override public void toBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<CPacketShootAlafhaBall, IMessage> {
        @Override
        public IMessage onMessage(CPacketShootAlafhaBall message, MessageContext ctx) {
            ctx.getServerHandler().player.getServerWorld().addScheduledTask(() -> {
                EntityPlayer player = ctx.getServerHandler().player;
                IPlayerModelParts parts = player.getCapability(CapabilityHandler.PLAYER_MODEL_PARTS, null);
                //if (parts == null || !parts.useMonsterParts()) return;
                // 创建弹射物
                EntityProjectileAlafhaBall projectile = new EntityProjectileAlafhaBall(player.world, player, 0, 0, 0); // 临时传0
                projectile.setPosition(player.posX, player.posY + player.getEyeHeight() - 0.2, player.posZ);
// 直接设置运动向量
                float pitch = player.rotationPitch;
                float yaw = player.rotationYaw;
                double speed = 1.5;
                double velX = -MathHelper.sin(yaw * 0.017453292F) * MathHelper.cos(pitch * 0.017453292F) * speed;
                double velY = -MathHelper.sin(pitch * 0.017453292F) * speed;
                double velZ = MathHelper.cos(yaw * 0.017453292F) * MathHelper.cos(pitch * 0.017453292F) * speed;
                projectile.motionX = velX;
                projectile.motionY = velY;
                projectile.motionZ = velZ;
// 计算当前速度的单位向量
                double motionLen = Math.sqrt(velX * velX + velY * velY + velZ * velZ);
                if (motionLen > 1e-5) {
                    double accelMag = 0.15; // 加速度大小，可调整
                    double accX = velX / motionLen * accelMag;
                    double accY = velY / motionLen * accelMag;
                    double accZ = velZ / motionLen * accelMag;
                    projectile.accelerationX = accX;
                    projectile.accelerationY = accY;
                    projectile.accelerationZ = accZ;
                } else {
                    projectile.accelerationX = 0;
                    projectile.accelerationY = 0;
                    projectile.accelerationZ = 0;
                }
                player.world.spawnEntity(projectile);
            });
            return null;
        }
    }
}