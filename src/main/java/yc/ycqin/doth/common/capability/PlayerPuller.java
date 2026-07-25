package yc.ycqin.doth.common.capability;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import yc.ycqin.doth.common.Iplayer.IPlayerPuller;
import yc.ycqin.doth.network.MessagePullBeam;
import yc.ycqin.doth.network.NetworkHandler;

public class PlayerPuller implements IPlayerPuller {
    private EntityPlayer player;
    private EntityLivingBase target;
    private int remainingTicks;
    private int syncedTargetId = -1;
    private boolean clientPulling = false;

    public PlayerPuller(EntityPlayer player) {
        this.player = player;
    }

    public EntityPlayer getPlayer() {
        return player;
    }

    public void setClientPullState(int targetId, boolean pulling) {
        this.syncedTargetId = targetId;
        this.clientPulling = pulling;
    }

    public boolean isClientPulling() {
        return clientPulling;
    }

    @Override
    public void setSyncedTargetId(int id) {
        this.syncedTargetId = id;
    }

    @Override
    public int getSyncedTargetId() {
        return syncedTargetId;
    }

    @Override
    public void setPullingTarget(EntityLivingBase target) {
        this.target = target;
        if (target != null) {
            target.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, remainingTicks, 2));
        }
    }

    @Override
    public EntityLivingBase getPullingTarget() {
        return target;
    }

    @Override
    public int getRemainingTicks() {
        return remainingTicks;
    }

    @Override
    public void setRemainingTicks(int ticks) {
        this.remainingTicks = ticks;
    }
    public void clearTarget() {
        this.target = null;
        this.syncedTargetId = -1;
    }
    @Override
    public void tick() {
        if (!player.world.isRemote && target != null && remainingTicks > 0) {
            remainingTicks--;
            if (remainingTicks <= 0 || !target.isEntityAlive() || target.getDistance(player) < 2.0F) {
                clearTarget();
                // 通知客户端关闭 Beam
                if (player instanceof EntityPlayerMP) {
                    NetworkHandler.INSTANCE.sendTo(
                            new MessagePullBeam(
                                    player.getEntityId(),
                                    -1,
                                    0
                            ),
                            (EntityPlayerMP) player
                    );
                    NetworkHandler.INSTANCE.sendToAllTracking(
                            new MessagePullBeam(
                                    player.getEntityId(),
                                    -1,
                                    0
                            ),
                            player
                    );
                }
                return;
            }
            // 拉拽移动
            double dx = player.posX - target.posX;
            double dy = player.posY + player.getEyeHeight() - target.posY;
            double dz = player.posZ - target.posZ;
            double len = Math.sqrt(dx*dx + dy*dy + dz*dz);
            if (len > 0.01) {
                double strength = 0.2;
                target.motionX = dx / len * strength;
                target.motionY = dy / len * strength;
                target.motionZ = dz / len * strength;
                target.velocityChanged = true;
            }
        }
    }

    @Override
    public boolean isPulling() {
        return target != null && remainingTicks > 0;
    }
}
