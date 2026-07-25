package yc.ycqin.doth.common.Iplayer;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;

public interface IPlayerFlam {
    void setPlayerFather(EntityPlayer player);
    EntityPlayer getPlayerFather();
    void setTargetPos(BlockPos pos);
    void detonate();
    void setDeathType(byte type);
}