package yc.ycqin.doth.common.Iplayer;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;

import javax.annotation.Nullable;

public interface IRideableParasite {

    /**
     * 执行跳跃（由客户端蓄力触发）
     */
    void doJump();

    /**
     * 获取当前骑手（玩家）
     */
    @Nullable
    EntityPlayer getRider();

    /**
     * 获取飞行状态（位标志：0=无，1=上升，2=下降，4=地面同步）
     */
    byte getFlyState();

    /**
     * 设置飞行状态
     */
    void setFlyState(byte state);

    /**
     * 设置骑乘标志（用于触发骑乘动作）
     */
    void setMountFlag(int playerId);

    /**
     * 获取骑乘标志
     */
    int getMountFlag();

    /**
     * 根据俯仰/偏航计算方向向量
     */
    Vec3d getDirectionalVector(float pitch, float yaw);
}
