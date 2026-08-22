package yc.ycqin.doth.mixins;

import com.dhanantry.scapeandrunparasites.client.gui.GuiButtonCycle;
import com.dhanantry.scapeandrunparasites.client.gui.GuiSRPWorldSettings;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yc.ycqin.doth.config.ModConfig;

import java.util.List;

/**
 * 强行把 SRP 世界设置里的"炎热星球"选项加回来。
 *
 * SRP 只做了 normal/cold 两个选项（%2 循环），但后端的 starType==2
 * （warm 星球）是完整的：sanitizeStarType 接受 0/1/2、世界生成有
 * GenLayerSRPWarmStar + SRPStarWorldTweaks（干涸海洋）、预览 GUI 有
 * EARTH_WARM 贴图。这里只补 GUI 缺的三处：
 *  1. initGui（func_73866_w_）：星球类型按钮补上 warm 选项（normal/cold/warm）
 *  2. actionPerformed（func_146284_a）：点击循环 %2 → %3
 *  3. drawScreen（func_73863_a）：同步逻辑支持 pendingStarType==2
 *     （否则会被原版 switch 拉回 normal）
 * 配套语言键由本 mod 的 zh_cn.lang 提供（gui.srparasites.worldsettings.star.warm）。
 *
 * 注：本项目 mixin 统一用 SRG 原名 + remap=false（refmap 为空）。
 */
@Mixin(GuiSRPWorldSettings.class)
public abstract class MixinGuiSRPWorldSettings extends GuiScreen {

    private static final String KEY_STAR_WARM = "gui.srparasites.worldsettings.star.warm";

    @Shadow(remap = false)
    private GuiButtonCycle starTypeBtn;

    @Shadow(remap = false)
    private static int pendingStarType;

    @Shadow(remap = false)
    private void syncButtonToOption(GuiButtonCycle button, String targetKey) {}

    /**
     * 星球类型按钮换成三项：普通 / 寒冷 / 炎热。
     */
    @Inject(method = "func_73866_w_", at = @At("TAIL"), remap = false)
    private void dothAddWarmStarOption(CallbackInfo ci) {
        if (!ModConfig.srpHotStar) return;
        GuiButtonCycle old = this.starTypeBtn;
        if (old == null) return;
        this.buttonList.remove(old);

        GuiButtonCycle fresh = new GuiButtonCycle(14, old.x, old.y, old.width, old.height,
                "gui.srparasites.worldsettings.star",
                new String[]{
                        "gui.srparasites.worldsettings.star.normal",
                        "gui.srparasites.worldsettings.star.cold",
                        KEY_STAR_WARM
                },
                pendingStarType);
        this.starTypeBtn = fresh;
        this.buttonList.add(fresh);
    }

    /**
     * 星球类型点击循环 %2 → %3（normal→cold→warm→normal）。
     */
    @ModifyConstant(method = "func_146284_a", constant = @Constant(intValue = 2), remap = false)
    private int dothStarTypeCycleModulo(int original) {
        if (!ModConfig.srpHotStar) return 2;
        return 3;
    }

    /**
     * drawScreen 同步星球按钮时，pendingStarType==2（炎热）要同步到 warm 选项；
     * SRP 原版 switch 只有 case1/default，会把 2 当 normal 拉回去。
     * ordinal=2 即第三次 syncButtonToOption 调用（starTypeBtn 那次）。
     */
    @Redirect(method = "func_73863_a",
            at = @At(value = "INVOKE",
                    target = "Lcom/dhanantry/scapeandrunparasites/client/gui/GuiSRPWorldSettings;syncButtonToOption(Lcom/dhanantry/scapeandrunparasites/client/gui/GuiButtonCycle;Ljava/lang/String;)V",
                    ordinal = 2),
            remap = false)
    private void dothSyncStarTypeBtn(GuiSRPWorldSettings instance, GuiButtonCycle button, String targetKey) {
        if (!ModConfig.srpHotStar) return;
        if (pendingStarType == 2) {
            targetKey = KEY_STAR_WARM;
        }
        this.syncButtonToOption(button, targetKey);
    }
}
