package yc.ycqin.doth.jei;

import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.ingredients.VanillaTypes;
import mezz.jei.api.recipe.IRecipeWrapper;
import net.minecraft.item.ItemStack;
import yc.ycqin.doth.common.recipe.AltarRecipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * JEI 配方包装：把祭坛配方转换成 JEI 可显示的输入/输出。
 */
public class AltarRecipeWrapper implements IRecipeWrapper {

    private final AltarRecipe recipe;
    private final List<List<ItemStack>> inputs = new ArrayList<>();
    private final List<ItemStack> outputs = new ArrayList<>();

    public AltarRecipeWrapper(AltarRecipe recipe) {
        this.recipe = recipe;
        for (AltarRecipe.Ingredient ing : recipe.inputs) {
            ItemStack display = ing.getStack().copy(); // 懒解析（此时注册表已就绪）
            display.setCount(ing.count); // JEI 槽位上直接显示需要的数量
            inputs.add(Collections.singletonList(display));
        }
        outputs.add(recipe.getOutput().copy());
    }

    public AltarRecipe getRecipe() {
        return recipe;
    }

    @Override
    public void getIngredients(IIngredients ingredients) {
        ingredients.setInputLists(VanillaTypes.ITEM, inputs);
        ingredients.setOutputs(VanillaTypes.ITEM, outputs);
    }
}
