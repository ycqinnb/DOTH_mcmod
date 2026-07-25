package yc.ycqin.doth.common.Iplayer;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public interface IPlayerPuller {
    void setPullingTarget(EntityLivingBase target);
    EntityLivingBase getPullingTarget();
    int getRemainingTicks();
    void setRemainingTicks(int ticks);
    void tick();          // 服务端每 tick 调用
    boolean isPulling();
    int getSyncedTargetId();

    void setSyncedTargetId(int id);
}