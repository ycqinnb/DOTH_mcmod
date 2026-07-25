package yc.ycqin.doth.common.Iplayer;

import net.minecraft.entity.player.EntityPlayer;
import javax.annotation.Nullable;

public interface IPlayerOrbScary {
    void setPlayerFollowing(@Nullable EntityPlayer player, boolean follow);
    @Nullable EntityPlayer getPlayerFollowing();
    boolean isFollowing();
}