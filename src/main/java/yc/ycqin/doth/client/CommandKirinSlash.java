package yc.ycqin.doth.client;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 客户端命令：/dothslash
 *
 * 用法：
 *   /dothslash                显示当前次元斩伤害
 *   /dothslash damage <数值>  设置次元斩伤害（0 ~ 100000，可为小数）
 *   /dothslash dmg <数值>     同上（别名）
 *
 * 纯客户端命令：数值存在客户端，随次元斩释放包发给服务端，
 * 只影响当前玩家发出的斩击。
 */
@SideOnly(Side.CLIENT)
public class CommandKirinSlash extends CommandBase {

    @Override
    public String getName() {
        return "dothslash";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/dothslash [damage <数值>] [count <数量>]";
    }

    @Override
    public List<String> getAliases() {
        return Collections.singletonList("kslash");
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length == 0) {
            feedback(sender, "§b[次元斩]§r 伤害: " + KirinSlashClient.getDamage()
                    + " | 扇形数量: " + KirinSlashClient.getCount()
                    + "（用法: /dothslash damage <数值> / count <数量>）");
            return;
        }

        String arg = args[0].toLowerCase();
        if (args.length >= 2 && ("damage".equals(arg) || "dmg".equals(arg))) {
            try {
                float v = Float.parseFloat(args[1]);
                KirinSlashClient.setDamage(v);
                feedback(sender, "次元斩伤害 → " + KirinSlashClient.getDamage());
            } catch (NumberFormatException e) {
                feedback(sender, "§c无效数字: " + args[1]);
            }
            return;
        }
        if (args.length >= 2 && "count".equals(arg)) {
            try {
                int v = Integer.parseInt(args[1]);
                KirinSlashClient.setCount(v);
                feedback(sender, "扇形斩数量 → " + KirinSlashClient.getCount() + "（1~200）");
            } catch (NumberFormatException e) {
                feedback(sender, "§c无效数字: " + args[1]);
            }
            return;
        }

        feedback(sender, "§c未知参数: " + arg + "，用法: /dothslash damage <数值> / count <数量>");
    }

    private static void feedback(ICommandSender sender, String msg) {
        sender.sendMessage(new TextComponentString(msg));
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        // 客户端命令无需权限
        return true;
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos targetPos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "damage", "dmg", "count");
        }
        return new ArrayList<>();
    }
}
