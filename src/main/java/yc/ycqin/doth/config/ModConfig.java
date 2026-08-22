package yc.ycqin.doth.config;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import yc.ycqin.doth.DOTHMod;
import yc.ycqin.doth.common.recipe.AltarRecipeManager;

import java.io.File;

public class ModConfig {

    public static Configuration config;

    // ========== 渲染效果开关 ==========
    public static boolean cosmicRenderEnabled = true;   // 宇宙（cosmic）着色器效果

    // ========== SRPC 兼容模式 ==========
    public static boolean srpcCompatMode = true;        // 是否启用 srpc 兼容模式

    // ========== SRP 炎热星球 ===========
    public static boolean srpHotStar = true;

    /**
     * 初始化配置文件
     */
    public static void init(File configFile) {
        if (config == null) {
            config = new Configuration(configFile);
            loadConfig();
            // 祭坛配方（独立 JSON 配置文件，与 Forge 配置同目录）
            AltarRecipeManager.load(new File(configFile.getParentFile(), "doth_altar_recipes.json"));
        }
    }

    /**
     * 加载/刷新配置
     */
    public static void loadConfig() {
        String category = "rendering";
        config.addCustomCategoryComment(category, "特殊渲染效果设置");

        cosmicRenderEnabled = config.getBoolean(
                "cosmicRenderEnabled",
                category,
                true,
                "是否启用蓝C小剑剑的宇宙（cosmic）星云着色器效果。" +
                "关闭后剑将只显示普通材质，不会产生星云流光效果。\n" +
                "如果遇到渲染异常或性能问题，可尝试关闭此项。"
        );

        // ===== SRPC 兼容模式 =====
        String compatCategory = "compat";
        config.addCustomCategoryComment(compatCategory,
                "SRPC 兼容模式：用于兼容寄生蜂等同样修改 SRP 寄生生物的 mod。\n" +
                "开启后禁用本 mod 的以下功能：北极熊可骑乘、SRP 寄生虫可骑乘/飞行、\n" +
                "SRP 寄生虫攻击目标调整、右键骑乘寄生虫、怪物部件切换按键、骑乘飞行/下降按键。\n" +
                "注意：mixin 相关项需要重启游戏才能生效。");

        srpcCompatMode = config.getBoolean(
                "srpcCompatMode",
                compatCategory,
                true,
                "是否启用 srpc 兼容模式（默认开启，与当前兼容寄生蜂的状态一致）。\n" +
                "关闭后恢复本 mod 的 SRP 寄生生物相关功能。"
        );
        SRPCompatConfig.setEnabled(srpcCompatMode);

        config.addCustomCategoryComment("star","星球");
        srpHotStar = config.getBoolean(
                "srpHotStar",
                "star",
                true,
                "开启后强行添加炎热星球选项"
        );

        if (config.hasChanged()) {
            config.save();
        }
    }

    /**
     * 监听配置变更事件
     */
    @SubscribeEvent
    public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (event.getModID().equals(DOTHMod.MODID)) {
            loadConfig();
        }
    }
}
