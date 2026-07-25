package yc.ycqin.doth.common.Iplayer;

import net.minecraft.entity.player.EntityPlayer;

public interface IPlayerOrbVoid {
    void setPlayerOwner(EntityPlayer player);
    void setOffsetOrb(double offset);
    void setFollowPlayer(boolean follow);
}
