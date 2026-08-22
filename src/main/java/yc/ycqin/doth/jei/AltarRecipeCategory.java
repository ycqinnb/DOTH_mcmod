package yc.ycqin.doth.jei;

import mezz.jei.api.IGuiHelper;
import mezz.jei.api.gui.IDrawable;
import mezz.jei.api.gui.IGuiItemStackGroup;
import mezz.jei.api.gui.IRecipeLayout;
import mezz.jei.api.ingredients.IIngredients;
import mezz.jei.api.recipe.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import yc.ycqin.doth.common.block.BlockReg;
import yc.ycqin.doth.common.recipe.AltarRecipe;

import java.util.List;

/**
 * JEI 配方类别：祭坛合成。
 * 布局：6 个材料槽（3x2）+ 箭头 + 1 个输出槽。
 * 血液消耗与耗时显示在输出槽的 tooltip 里。
 */
public class AltarRecipeCategory implements IRecipeCategory<AltarRecipeWrapper> {

    public static final String UID = "doth.altar";

    // 6 个材料槽：3 列 x 2 行
    private static final int[][] INPUT_POS = {
            { 8,  8 }, { 28,  8 }, { 48,  8 },
            { 8, 28 }, { 28, 28 }, { 48, 28 }
    };
    private static final int OUTPUT_X = 100, OUTPUT_Y = 18;

    private final IDrawable background;
    private final IDrawable icon;

    public AltarRecipeCategory(IGuiHelper helper) {
        this.background = helper.createBlankDrawable(128, 62);
        this.icon = helper.createDrawableIngredient(
                new ItemStack(Item.getItemFromBlock(BlockReg.ALTAR_CONTROLLER)));
    }

    @Override
    public String getUid() {
        return UID;
    }

    @Override
    public String getTitle() {
        return "祭坛合成";
    }

    @Override
    public String getModName() {
        return "Diary-Of-The-Hive";
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void drawExtras(Minecraft minecraft) {
        minecraft.fontRenderer.drawString("→", 84, 22, 0xFFFFFF, false);
    }

    @Override
    public void setRecipe(IRecipeLayout recipeLayout, AltarRecipeWrapper recipeWrapper, IIngredients ingredients) {
        AltarRecipe recipe = recipeWrapper.getRecipe();

        IGuiItemStackGroup stacks = recipeLayout.getItemStacks();
        for (int i = 0; i < 6; i++) {
            stacks.init(i, true, INPUT_POS[i][0], INPUT_POS[i][1]);
        }
        stacks.init(6, false, OUTPUT_X, OUTPUT_Y);
        stacks.set(ingredients);

        // 输出槽 tooltip：显示血液消耗与耗时
        stacks.addTooltipCallback((slotIndex, input, ingredient, tooltip) -> {
            if (slotIndex == 6) {
                tooltip.add("消耗血液: " + recipe.bloodCost + " mb");
                tooltip.add("耗时: " + String.format("%.1f", recipe.durationTicks / 20.0F) + " 秒");
            }
        });
    }
}
