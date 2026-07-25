package yc.ycqin.doth.config;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import yc.ycqin.doth.DOTHMod;

import java.io.File;

public class ModConfig {

    public static Configuration config;

    // ========== 渲染效果开关 ==========
    public static boolean cosmicRenderEnabled = true;   // 宇宙（cosmic）着色器效果

    /**
     * 初始化配置文件
     */
    public static void init(File configFile) {
        if (config == null) {
            config = new Configuration(configFile);
            loadConfig();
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
