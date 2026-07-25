package yc.ycqin.doth.common.capability;

import yc.ycqin.doth.common.Iplayer.IPlayerNeuroLink;

import java.util.ArrayList;
import java.util.List;

public class PlayerNeuroLink implements IPlayerNeuroLink {
    private boolean channeling = false;
    private int channelTicks = 0;
    private List<Integer> targets = new ArrayList<>();
    private int cooldown = 0;

    @Override public boolean isChanneling() { return channeling; }
    @Override public void setChanneling(boolean channeling) { this.channeling = channeling; }
    @Override public int getChannelTicks() { return channelTicks; }
    @Override public void setChannelTicks(int ticks) { this.channelTicks = ticks; }
    @Override public List<Integer> getTargets() { return targets; }
    @Override public void setTargets(List<Integer> targets) { this.targets = targets; }
    @Override public int getCooldown() { return cooldown; }
    @Override public void setCooldown(int cooldown) { this.cooldown = cooldown; }

    @Override
    public void tick() {
        if (cooldown > 0) cooldown--;
        if (channeling) {
            if (channelTicks > 0) {
                channelTicks--;
                // 当 channelTicks 减到 0 时，由外部调用者触发效果（因为需要服务端实体上下文）
                // 我们会通过事件或实体 tick 来监听并调用技能完成方法
            } else {
                // channelTicks 为 0 时，自动结束施法（已在外部处理）
                channeling = false;
            }
        }
    }
}
