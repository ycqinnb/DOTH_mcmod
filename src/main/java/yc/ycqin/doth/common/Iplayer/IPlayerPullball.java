package yc.ycqin.doth.common.Iplayer;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public interface IPlayerPullball {
    void setPlayerShooter(EntityPlayer player);
    EntityPlayer getPlayerShooter();
    void setPullingTarget(EntityLivingBase target);
    EntityLivingBase getPullingTarget();
    boolean isPulling();
}