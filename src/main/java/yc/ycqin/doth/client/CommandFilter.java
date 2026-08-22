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
 * 客户端命令：/dothfilter
 *
 * 用法：
 *   /dothfilter            显示当前滤镜模式
 *   /dothfilter cold       寒冷滤镜
 *   /dothfilter hot        炎热滤镜
 *   /dothfilter off        关闭
 *
 * 纯客户端命令，由 Forge ClientCommandHandler 处理，不会发给服务端。
 * 渲染直接复用 SRP 原版 ScreenOverlayRenderer，不调任何参数。
 */
@SideOnly(Side.CLIENT)
public class CommandFilter extends CommandBase {

    @Override
    public String getName() {
        return "dothfilter";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/dothfilter [cold|hot|off]";
    }

    @Override
    public List<String> getAliases() {
        return Collections.singletonList("filter");
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) {
        if (args.length == 0) {
            feedback(sender, "§b[滤镜]§r 当前模式: " + FilterClient.getModeName()
                    + "（用法: /dothfilter cold|hot|off）");
            return;
        }

        String arg = args[0].toLowerCase();
        switch (arg) {
            case "cold":
                FilterClient.setMode(FilterClient.Mode.COLD);
                feedback(sender, "滤镜模式 → §b寒冷§r");
                break;
            case "hot":
                FilterClient.setMode(FilterClient.Mode.HOT);
                feedback(sender, "滤镜模式 → §c炎热§r");
                break;
            case "off":
                FilterClient.setMode(FilterClient.Mode.OFF);
                feedback(sender, "滤镜已关闭");
                break;
            case "mode":
                if (args.length < 2) {
                    feedback(sender, "用法: /dothfilter mode <cold|hot|off>");
                    return;
                }
                execute(server, sender, new String[]{args[1]});
                break;
            case "help":
                feedback(sender, getUsage(sender));
                break;
            default:
                feedback(sender, "§c未知参数: " + args[0] + "，可用: cold / hot / off");
        }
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
            return getListOfStringsMatchingLastWord(args, "cold", "hot", "off", "help");
        }
        return new ArrayList<>();
    }
}
