package yc.ycqin.doth.common.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import yc.ycqin.doth.common.recipe.AltarRecipe;
import yc.ycqin.doth.common.recipe.AltarRecipeManager;

import java.util.ArrayList;
import java.util.List;

/**
 * 祭坛配方编辑器容器（服务端权威，配合 GuiAltarEditor）。
 *
 * 槽位：0-5 材料格，6 产物格，7-42 玩家背包。
 * 配方格子自定义交互：光标有物品（左/右键）→ 放入光标物品且光标不清空；
 * 光标为空（左/右键）→ 清空该格。其余全部走原版 Container.slotClick
 * （shift 快速移动、双击取组、拖动、数字键、Q 键等均为原版行为）。
 */
public class ContainerAltarEditor extends Container {

    public static final int EDITOR_SLOT_COUNT = 7; // 0-5 材料, 6 产物
    /** 材料格 3x2 + 产物格（GUI 内坐标） */
    private static final int[][] ING_POS = {
            { 12, 20 }, { 34, 20 }, { 56, 20 },
            { 12, 42 }, { 34, 42 }, { 56, 42 }
    };
    private static final int OUT_X = 116, OUT_Y = 31;
    private static final int INV_X = 8, INV_Y = 84, HOTBAR_Y = 142;

    private final InventoryBasic editorInv = new InventoryBasic("altar_editor", false, EDITOR_SLOT_COUNT);

    public ContainerAltarEditor(EntityPlayer player) {
        for (int i = 0; i < 6; i++) {
            addSlotToContainer(new Slot(editorInv, i, ING_POS[i][0], ING_POS[i][1]));
        }
        addSlotToContainer(new Slot(editorInv, 6, OUT_X, OUT_Y));

        InventoryPlayer inv = player.inventory;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlotToContainer(new Slot(inv, col + row * 9 + 9, INV_X + col * 18, INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlotToContainer(new Slot(inv, col, INV_X + col * 18, HOTBAR_Y));
        }
    }

    /**
     * 配方格子（0-6）自定义交互；其余交给原版。
     */
    @Override
    public ItemStack slotClick(int slotId, int dragType, ClickType clickType, EntityPlayer player) {
        if (clickType == ClickType.PICKUP && slotId >= 0 && slotId < EDITOR_SLOT_COUNT) {
            Slot slot = getSlot(slotId);
            ItemStack cursor = player.inventory.getItemStack();
            if (cursor.isEmpty()) {
                slot.putStack(ItemStack.EMPTY); // 空手点击 = 清空格子
            } else {
                slot.putStack(cursor.copy());    // 放入光标物品，光标不清空
            }
            slot.onSlotChanged();
            return ItemStack.EMPTY;
        }
        return super.slotClick(slotId, dragType, clickType, player);
    }

    /** 把第 idx 条配方载入编辑器槽位 */
    public void loadRecipe(int idx) {
        List<AltarRecipe> list = AltarRecipeManager.getRecipes();
        if (idx < 0 || idx >= list.size()) return;
        AltarRecipe r = list.get(idx);
        for (int i = 0; i < EDITOR_SLOT_COUNT; i++) {
            editorInv.setInventorySlotContents(i, ItemStack.EMPTY);
        }
        for (int i = 0; i < r.inputs.size() && i < 6; i++) {
            AltarRecipe.Ingredient ing = r.inputs.get(i);
            ItemStack s = ing.getStack().copy();
            if (!s.isEmpty()) {
                s.setCount(ing.count);
                editorInv.setInventorySlotContents(i, s);
            }
        }
        editorInv.setInventorySlotContents(6, r.getOutput().copy());
        detectAndSendChanges();
    }

    /** 清空编辑器槽位 */
    public void clearEditorSlots() {
        for (int i = 0; i < EDITOR_SLOT_COUNT; i++) {
            editorInv.setInventorySlotContents(i, ItemStack.EMPTY);
        }
        detectAndSendChanges();
    }

    /** 从编辑器槽位构建配方并保存。replaceIdx>=0 覆盖，否则追加。成功返回 true */
    public boolean saveRecipe(int replaceIdx, int blood, int dur) {
        List<AltarRecipe.Ingredient> inputs = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            ItemStack s = editorInv.getStackInSlot(i);
            if (s.isEmpty()) continue;
            inputs.add(new AltarRecipe.Ingredient(regName(s), s.getMetadata(), s.getCount()));
        }
        if (inputs.isEmpty()) return false;
        ItemStack out = editorInv.getStackInSlot(6);
        if (out.isEmpty()) return false;

        AltarRecipe r = new AltarRecipe(inputs, regName(out), out.getMetadata(), out.getCount(),
                out.getTagCompound(), Math.max(1, blood), Math.max(1, dur));
        List<AltarRecipe> list = new ArrayList<>(AltarRecipeManager.getRecipes());
        if (replaceIdx >= 0 && replaceIdx < list.size()) {
            list.set(replaceIdx, r);
        } else {
            list.add(r);
        }
        AltarRecipeManager.replaceRecipes(list);
        return AltarRecipeManager.save();
    }

    /** 删除第 idx 条配方并保存。成功返回 true */
    public boolean deleteRecipe(int idx) {
        List<AltarRecipe> list = new ArrayList<>(AltarRecipeManager.getRecipes());
        if (idx < 0 || idx >= list.size()) return false;
        list.remove(idx);
        AltarRecipeManager.replaceRecipes(list);
        return AltarRecipeManager.save();
    }

    private static String regName(ItemStack s) {
        return s.getItem().getRegistryName() != null
                ? s.getItem().getRegistryName().toString()
                : s.getItem().getUnlocalizedName();
    }

    @Override
    public boolean canInteractWith(EntityPlayer playerIn) {
        return true;
    }

    // 注意：关闭 GUI 时不做归还——编辑器槽位里的物品直接丢弃（
    // 配方载入的只是副本，归还会造成刷物品；玩家自己放进去的也不会退回）
}
