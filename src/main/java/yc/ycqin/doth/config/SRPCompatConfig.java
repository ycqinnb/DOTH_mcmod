package yc.ycqin.doth.config;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/**
 * SRPC 兼容模式开关（单一数据源）。
 *
 * 这个类不依赖任何 Forge 类，可以在 mixin 阶段（tweak 期，Forge 配置还没加载）
 * 被 SRPCompatMixinPlugin 安全加载。Forge 配置加载完成后由 ModConfig 调用
 * {@link #setEnabled(boolean)} 同步内存值。
 *
 * 开启兼容模式后，本 mod 以下 SRP 寄生生物相关功能会被禁用（用于兼容寄生蜂等
 * 同样修改 SRP 的 mod）：
 *  - EntityPolarBearMixin（北极熊可骑乘）
 *  - EntityRideableMixin（SRP 寄生虫可骑乘/飞行）
 *  - MixinEntityParasiteBase（SRP 寄生虫攻击目标调整）
 *  - DOTHEvent 右键骑乘寄生虫
 *  - 怪物部件切换按键、骑乘飞行/下降按键
 */
public class SRPCompatConfig {

    /** 是否启用 srpc 兼容模式（默认开启 = 维持当前兼容状态） */
    public static boolean enabled = true;

    private SRPCompatConfig() {}

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    /**
     * 从 Forge 配置文件读取 srpcCompatMode 的值。
     * mixin 插件在早期阶段调用，此时 Forge 的 Configuration 尚未加载，
     * 只能直接解析 config/doth.cfg 文本（兼容 Forge 的 "B:key=value" 格式）。
     * 文件不存在或解析失败时保持默认值。
     */
    public static void loadFromFile(File cfgFile) {
        try {
            if (cfgFile == null || !cfgFile.exists()) return;
            List<String> lines = Files.readAllLines(cfgFile.toPath(), StandardCharsets.UTF_8);
            for (String line : lines) {
                int idx = line.indexOf("srpcCompatMode");
                if (idx < 0) continue;
                int eq = line.indexOf('=', idx);
                if (eq < 0) continue;
                String v = line.substring(eq + 1).trim();
                if (v.equalsIgnoreCase("true")) { enabled = true; return; }
                if (v.equalsIgnoreCase("false")) { enabled = false; return; }
            }
        } catch (IOException e) {
            // 忽略，保持默认
        }
    }
}
