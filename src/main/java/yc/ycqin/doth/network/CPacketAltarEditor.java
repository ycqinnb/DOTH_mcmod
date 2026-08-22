package yc.ycqin.doth.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import yc.ycqin.doth.common.container.ContainerAltarEditor;

/**
 * 配方编辑器操作包（客户端 -> 服务端）。
 * mode: 0=载入配方, 1=保存配方, 2=删除配方, 3=清空编辑器槽位
 */
public class CPacketAltarEditor implements IMessage {

    public static final byte MODE_LOAD = 0;
    public static final byte MODE_SAVE = 1;
    public static final byte MODE_DELETE = 2;
    public static final byte MODE_CLEAR = 3;

    private byte mode;
    private int idx;      // 配方索引（保存/删除/载入用），-1 = 追加
    private int blood;    // 保存用
    private int dur;      // 保存用

    public CPacketAltarEditor() {}

    public CPacketAltarEditor(byte mode, int idx, int blood, int dur) {
        this.mode = mode;
        this.idx = idx;
        this.blood = blood;
        this.dur = dur;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        this.mode = buf.readByte();
        this.idx = buf.readInt();
        this.blood = buf.readInt();
        this.dur = buf.readInt();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(mode);
        buf.writeInt(idx);
        buf.writeInt(blood);
        buf.writeInt(dur);
    }

    public static class Handler implements IMessageHandler<CPacketAltarEditor, IMessage> {
        @Override
        public IMessage onMessage(CPacketAltarEditor msg, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                if (!(player.openContainer instanceof ContainerAltarEditor)) return;
                ContainerAltarEditor c = (ContainerAltarEditor) player.openContainer;
                switch (msg.mode) {
                    case MODE_LOAD:
                        c.loadRecipe(msg.idx);
                        break;
                    case MODE_SAVE: {
                        boolean ok = c.saveRecipe(msg.idx, msg.blood, msg.dur);
                        player.sendMessage(new TextComponentString(
                                ok ? "§a[祭坛] 配方已保存，游戏内立即生效（JEI 需重启）"
                                   : "§c[祭坛] 保存失败：材料格或产物格为空"));
                        break;
                    }
                    case MODE_DELETE: {
                        boolean ok = c.deleteRecipe(msg.idx);
                        player.sendMessage(new TextComponentString(
                                ok ? "§a[祭坛] 配方已删除并保存"
                                   : "§c[祭坛] 删除失败：请先点选要删除的配方"));
                        break;
                    }
                    case MODE_CLEAR:
                        c.clearEditorSlots();
                        break;
                }
            });
            return null;
        }
    }
}
