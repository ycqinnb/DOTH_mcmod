package yc.ycqin.doth.mixins;

import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import yc.ycqin.doth.config.SRPCompatConfig;

import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * mixin 条件应用插件：配合配置文件里的 "是否启用srpc兼容模式" 开关。
 *
 * 开启兼容模式时，跳过本 mod 的 SRP 寄生生物相关 mixin：
 *  EntityPolarBearMixin / EntityRideableMixin / MixinEntityParasiteBase
 *
 * 注意：mixin 在类加载时应用，改配置后需要重启游戏才能生效。
 */
public class SRPCompatMixinPlugin implements IMixinConfigPlugin {

    private static final Set<String> COMPAT_MIXINS = new HashSet<>(Arrays.asList(
            "EntityPolarBearMixin",
            "EntityRideableMixin",
            "MixinEntityParasiteBase"
    ));

    @Override
    public void onLoad(String mixinPackage) {
        // 此时 Forge 配置尚未加载，直接读配置文件
        SRPCompatConfig.loadFromFile(new File("config/doth.cfg"));
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        String simple = mixinClassName;
        int dot = simple.lastIndexOf('.');
        if (dot >= 0) simple = simple.substring(dot + 1);
        if (SRPCompatConfig.enabled && COMPAT_MIXINS.contains(simple)) {
            return false; // 兼容模式：不应用 SRP 相关 mixin
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, org.objectweb.asm.tree.ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, org.objectweb.asm.tree.ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
