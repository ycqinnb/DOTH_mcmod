package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.common.Iplayer.IPlayerNeuroLink;
import yc.ycqin.doth.common.capability.CapabilityNeuroLink;

import java.util.ArrayList;
import java.util.List;

/**
 * 同步神经链接技能状态的数据包
 * 发送时机：开始引导、更新目标列表、结束引导、冷却变化
 */
public class SPacketSyncNeuroLink implements IMessage {
    private int entityId;
    private boolean channeling;
    private List<Integer> targets;
    private int cooldown;

    // 无参构造（必须）
    public SPacketSyncNeuroLink() {
        this.targets = new ArrayList<>();
    }

    public SPacketSyncNeuroLink(int entityId, boolean channeling, List<Integer> targets, int cooldown) {
        this.entityId = entityId;
        this.channeling = channeling;
        this.targets = new ArrayList<>(targets);
        this.cooldown = cooldown;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        channeling = buf.readBoolean();
        cooldown = buf.readInt();
        int size = buf.readInt();
        targets.clear();
        for (int i = 0; i < size; i++) {
            targets.add(buf.readInt());
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeBoolean(channeling);
        buf.writeInt(cooldown);
        buf.writeInt(targets.size());
        for (int id : targets) {
            buf.writeInt(id);
        }
    }

    public static class Handler implements IMessageHandler<SPacketSyncNeuroLink, IMessage> {
        @Override
        public IMessage onMessage(SPacketSyncNeuroLink message, MessageContext ctx) {
            // 在客户端主线程执行
            Minecraft.getMinecraft().addScheduledTask(() -> {
                Entity entity = Minecraft.getMinecraft().world.getEntityByID(message.entityId);
                if (entity instanceof EntityPlayer) {
                    IPlayerNeuroLink neuro = entity.getCapability(CapabilityNeuroLink.PLAYER_NEURO_LINK, null);
                    if (neuro != null) {
                        neuro.setChanneling(message.channeling);
                        neuro.setTargets(message.targets);
                        neuro.setCooldown(message.cooldown);
                    }
                }
            });
            return null;
        }
    }
}
