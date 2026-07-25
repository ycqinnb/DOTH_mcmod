package yc.ycqin.doth.network;

import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileLenciaBall;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileNade;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.IPlayerModelParts;
import yc.ycqin.doth.event.CapabilityHandler;

public class CPacketShootLenciaBall implements IMessage {
    @Override public void fromBytes(ByteBuf buf) {}
    @Override public void toBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<CPacketShootLenciaBall, IMessage> {
        @Override
        public IMessage onMessage(CPacketShootLenciaBall message, MessageContext ctx) {
            ctx.getServerHandler().player.getServerWorld().addScheduledTask(() -> {
                EntityPlayer player = ctx.getServerHandler().player;
                IPlayerModelParts parts = player.getCapability(CapabilityHandler.PLAYER_MODEL_PARTS, null);
                //if (parts == null || !parts.useMonsterParts()) return;

                float pitch = player.rotationPitch;
                float yaw = player.rotationYaw;
                double speed = 1.5;
                double velX = -MathHelper.sin(yaw * 0.017453292F) * MathHelper.cos(pitch * 0.017453292F) * speed;
                double velY = -MathHelper.sin(pitch * 0.017453292F) * speed;
                double velZ = MathHelper.cos(yaw * 0.017453292F) * MathHelper.cos(pitch * 0.017453292F) * speed;

                EntityProjectileLenciaBall projectile = new EntityProjectileLenciaBall(player.world, player, velX, velY, velZ);
                projectile.setPosition(player.posX, player.posY + player.getEyeHeight() - 0.2, player.posZ);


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
