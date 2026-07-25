package yc.ycqin.doth.common.Iplayer;

import java.util.List;

public interface IPlayerNeuroLink {
    boolean isChanneling();               // 是否正在施法中
    void setChanneling(boolean channeling);
    int getChannelTicks();                // 施法剩余 ticks
    void setChannelTicks(int ticks);
    List<Integer> getTargets();           // 当前目标 ID 列表
    void setTargets(List<Integer> targets);
    int getCooldown();
    void setCooldown(int cooldown);
    void tick();                          // 每 tick 更新（递减 channelTicks、cooldown）
}