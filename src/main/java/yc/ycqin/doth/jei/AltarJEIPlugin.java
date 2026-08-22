package yc.ycqin.doth.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.recipe.IRecipeCategoryRegistration;
import yc.ycqin.doth.common.recipe.AltarRecipe;
import yc.ycqin.doth.common.recipe.AltarRecipeManager;

/**
 * JEI 插件入口：注册祭坛合成配方类别，并显示配置文件中加载的全部配方。
 */
@JEIPlugin
public class AltarJEIPlugin implements IModPlugin {

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new AltarRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void register(IModRegistry registry) {
        // JEI 阶段注册表已就绪，强制解析所有配方（注册名写错的会在日志提示）
        int resolved = AltarRecipeManager.ensureResolved();
        System.out.println("[DOTH] JEI 祭坛配方解析成功 " + resolved + " / " + AltarRecipeManager.getRecipes().size());
        registry.handleRecipes(AltarRecipe.class, AltarRecipeWrapper::new, AltarRecipeCategory.UID);
        registry.addRecipes(AltarRecipeManager.getRecipes(), AltarRecipeCategory.UID);
    }
}
