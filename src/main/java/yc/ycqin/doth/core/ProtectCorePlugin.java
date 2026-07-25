package yc.ycqin.doth.core;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;
import zone.rong.mixinbooter.IEarlyMixinLoader;


import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.Name("dothcore")
@IFMLLoadingPlugin.SortingIndex(1145)
public class ProtectCorePlugin implements IFMLLoadingPlugin, IEarlyMixinLoader {
    public ProtectCorePlugin(){}
    @Override
    public String[] getASMTransformerClass() {
        return new String[]{
                "yc.ycqin.doth.core.ProtectClassTransformer",
                "yc.ycqin.doth.core.PlayerDeadTransformer"
        };
    }
    @Override public String getModContainerClass() { return null; }
    @Nullable
    @Override public String getSetupClass() { return null; }

    @Override
    public void injectData(Map<String, Object> map) {

    }

    @Override public String getAccessTransformerClass() { return null; }

    @Override
    public List<String> getMixinConfigs() {
        List<String> mixins = new ArrayList<>();
        mixins.add("mixins.early.doth.json"); // 早期 Mixin 配置文件
        return mixins;
    }

    @Override
    public boolean shouldMixinConfigQueue(String mixinConfig) {
        return true;
    }
}