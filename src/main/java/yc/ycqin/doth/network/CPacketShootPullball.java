package yc.ycqin.doth.network;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectilePullball;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.IPlayerModelParts;
import yc.ycqin.doth.common.Iplayer.IPlayerPullball;
import yc.ycqin.doth.event.CapabilityHandler;

public class CPacketShootPullball implements IMessage {
    public CPacketShootPullball() {}

    @Override
    public void fromBytes(ByteBuf buf) {}

    @Override
    public void toBytes(ByteBuf buf) {}

    public static class Handler implements IMessageHandler<CPacketShootPullball, IMessage> {
        @Override
        public IMessage onMessage(CPacketShootPullball message, MessageContext ctx) {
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

                // 使用无参构造，手动设置位置和运动
                EntityProjectilePullball proj = new EntityProjectilePullball(player.world);
                proj.setPosition(player.posX, player.posY + player.getEyeHeight() - 0.2, player.posZ);
                proj.prevPosX = proj.posX;
                proj.prevPosY = proj.posY;
                proj.prevPosZ = proj.posZ;

                proj.motionX = velX;
                proj.motionY = velY;
                proj.motionZ = velZ;
                double motionLen = Math.sqrt(velX * velX + velY * velY + velZ * velZ);
                if (motionLen > 1e-5) {
                    double accelMag = 0.15; // 加速度大小，可调整
                    double accX = velX / motionLen * accelMag;
                    double accY = velY / motionLen * accelMag;
                    double accZ = velZ / motionLen * accelMag;
                    proj.accelerationX = accX;
                    proj.accelerationY = accY;
                    proj.accelerationZ = accZ;
                } else {
                    proj.accelerationX = 0;
                    proj.accelerationY = 0;
                    proj.accelerationZ = 0;
                }

                // 设置玩家发射者标记（供 Mixin 使用）
                ((IPlayerPullball) proj).setPlayerShooter(player);

                player.world.spawnEntity(proj);
            });
            return null;
        }
    }
}