package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.util.ParticleHelper;

public class SPacketS2CDropTears implements IMessage {

    private int playerId;

    public SPacketS2CDropTears() {}

    public SPacketS2CDropTears(int playerId) {
        this.playerId = playerId;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        playerId = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(playerId);
    }

    public static class Handler implements IMessageHandler<SPacketS2CDropTears, IMessage> {
        @Override
        @SideOnly(Side.CLIENT)
        public IMessage onMessage(SPacketS2CDropTears message, MessageContext ctx) {
            // 在客户端执行
            Minecraft.getMinecraft().addScheduledTask(() -> {
                World world = Minecraft.getMinecraft().world;
                if (world != null) {
                    EntityPlayer player = (EntityPlayer) world.getEntityByID(message.playerId);
                    if (player != null) {
                        // 在玩家眼部生成水滴粒子
                        ParticleHelper.spawnWaterDrops(player, 1);
                    }
                }
            });
            return null;
        }
    }
}