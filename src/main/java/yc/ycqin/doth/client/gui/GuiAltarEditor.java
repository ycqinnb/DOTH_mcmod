package yc.ycqin.doth.client.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;
import yc.ycqin.doth.common.container.ContainerAltarEditor;
import yc.ycqin.doth.common.recipe.AltarRecipe;
import yc.ycqin.doth.common.recipe.AltarRecipeManager;
import yc.ycqin.doth.network.CPacketAltarEditor;
import yc.ycqin.doth.network.NetworkHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 祭坛配方编辑器（原版容器风格）。
 * 槽位、背包、shift/双击/拖动/数字键等全部为原版行为（Container 服务端权威）。
 * 配方格自定义：光标有物品点击 = 放入（光标不清空）；空手点击 = 清空。
 */
@SideOnly(Side.CLIENT)
public class GuiAltarEditor extends GuiContainer {

    private static final int LIST_X = 176, LIST_Y = 14, LIST_W = 180, LIST_H = 146;

    private final List<AltarRecipe> recipeList = new ArrayList<>();
    private int scrollOffset = 0;
    private int maxScroll = 0;
    private int selectedIndex = -1;

    private GuiTextField bloodF, durF;
    private GuiTextField focused;
    private String status = "";
    private int statusColor = 0xFFFFFF;

    public GuiAltarEditor(ContainerAltarEditor container) {
        super(container);
        this.xSize = 360;
        this.ySize = 200;
        recipeList.addAll(AltarRecipeManager.getRecipes());
    }

    @Override
    public void initGui() {
        super.initGui();
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        addButton(new GuiButton(200, guiLeft + LIST_X, guiTop + 166, 56, 18, "保存"));
        addButton(new GuiButton(201, guiLeft + LIST_X + 62, guiTop + 166, 56, 18, "删除"));
        addButton(new GuiButton(202, guiLeft + LIST_X + 124, guiTop + 166, 56, 18, "清空"));

        bloodF = new GuiTextField(300, fontRenderer, guiLeft + 30, guiTop + 66, 46, 16);
        durF = new GuiTextField(301, fontRenderer, guiLeft + 102, guiTop + 66, 46, 16);
        bloodF.setText("1000");
        durF.setText("80");

        maxScroll = Math.max(0, recipeList.size() * 18 - LIST_H);
        if (scrollOffset > maxScroll) scrollOffset = maxScroll;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        // 面板
        drawRect(guiLeft + 4, guiTop + 4, guiLeft + 154, guiTop + 82, 0xE0101525);
        drawRect(guiLeft + 4, guiTop + 4, guiLeft + 154, guiTop + 6, 0xFF5B6EE1);
        drawString(fontRenderer, "§b材料（最多 6 种）", guiLeft + 12, guiTop + 8, 0x88AAFF);
        drawCenteredString(fontRenderer, "→", guiLeft + 100, guiTop + 35, 0xFFFFFF);
        drawString(fontRenderer, "§b产物", guiLeft + 116, guiTop + 22, 0x88AAFF);
        // 血液 / 耗时（标签在输入框左侧，不重叠）
        drawString(fontRenderer, "§7血液", guiLeft + 12, guiTop + 69, 0x888888);
        drawString(fontRenderer, "§7耗时", guiLeft + 84, guiTop + 69, 0x888888);

        // 配方列表
        drawString(fontRenderer, "§b现有配方（点选载入编辑）", guiLeft + LIST_X, guiTop + 4, 0x88AAFF);
        drawRect(guiLeft + LIST_X, guiTop + LIST_Y, guiLeft + LIST_X + LIST_W, guiTop + LIST_Y + LIST_H, 0xC0020418);
        int rowY = guiTop + LIST_Y - scrollOffset;
        for (int i = 0; i < recipeList.size(); i++) {
            int ry = rowY + i * 18;
            if (ry + 16 < guiTop + LIST_Y || ry > guiTop + LIST_Y + LIST_H) continue;
            boolean sel = i == selectedIndex;
            boolean hover = mouseX >= guiLeft + LIST_X && mouseY >= ry && mouseX < guiLeft + LIST_X + LIST_W && mouseY < ry + 18;
            if (sel) drawRect(guiLeft + LIST_X, ry, guiLeft + LIST_X + LIST_W, ry + 18, 0x505B6EE1);
            else if (hover) drawRect(guiLeft + LIST_X, ry, guiLeft + LIST_X + LIST_W, ry + 18, 0x20202050);
            String desc = describe(recipeList.get(i));
            while (fontRenderer.getStringWidth(desc) > LIST_W - 10 && desc.length() > 4) {
                desc = desc.substring(0, desc.length() - 2);
            }
            drawString(fontRenderer, (sel ? TextFormatting.GOLD : TextFormatting.GRAY) + desc, guiLeft + LIST_X + 3, ry + 5, 0xEEEEFF);
        }

        // 状态
        drawCenteredString(fontRenderer, status, guiLeft + this.xSize / 2, guiTop + 184, statusColor);

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private String describe(AltarRecipe r) {
        StringBuilder sb = new StringBuilder();
        for (AltarRecipe.Ingredient ing : r.inputs) {
            sb.append(ing.count).append("x ").append(ing.itemName).append("+");
        }
        if (sb.length() > 0) sb.setLength(sb.length() - 1);
        sb.append(" -> ").append(r.getOutputCount()).append("x ").append(r.getOutputName());
        return sb.toString();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        bloodF.drawTextBox();
        durF.drawTextBox();
    }

    @Override
    public void handleMouseInput() throws IOException {
        int w = org.lwjgl.input.Mouse.getDWheel();
        if (w != 0) {
            scrollOffset -= Integer.signum(w) * 18;
            if (scrollOffset < 0) scrollOffset = 0;
            if (scrollOffset > maxScroll) scrollOffset = maxScroll;
        }
        super.handleMouseInput();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        // 文本输入框
        bloodF.mouseClicked(mouseX, mouseY, mouseButton);
        durF.mouseClicked(mouseX, mouseY, mouseButton);
        focused = bloodF.isFocused() ? bloodF : (durF.isFocused() ? durF : null);

        // 配方列表：点选载入
        if (mouseButton == 0
                && mouseX >= guiLeft + LIST_X && mouseX < guiLeft + LIST_X + LIST_W
                && mouseY >= guiTop + LIST_Y && mouseY < guiTop + LIST_Y + LIST_H) {
            int idx = scrollOffset + (mouseY - guiTop - LIST_Y) / 18;
            if (idx >= 0 && idx < recipeList.size()) {
                selectedIndex = idx;
                status = "已请求载入配方 " + (idx + 1);
                statusColor = 0x88FF88;
                NetworkHandler.INSTANCE.sendToServer(new CPacketAltarEditor(CPacketAltarEditor.MODE_LOAD, idx, 0, 0));
                return;
            }
        }

        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (focused != null) {
            focused.textboxKeyTyped(typedChar, keyCode);
            if (keyCode == Keyboard.KEY_RETURN) {
                focused.setFocused(false);
                focused = null;
            }
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 200) {
            int blood = parseInt(bloodF.getText(), 1000);
            int dur = parseInt(durF.getText(), 80);
            NetworkHandler.INSTANCE.sendToServer(new CPacketAltarEditor(CPacketAltarEditor.MODE_SAVE, selectedIndex, blood, dur));
            status = "已请求保存";
            statusColor = 0x88FF88;
        } else if (button.id == 201) {
            NetworkHandler.INSTANCE.sendToServer(new CPacketAltarEditor(CPacketAltarEditor.MODE_DELETE, selectedIndex, 0, 0));
            status = "已请求删除";
            statusColor = 0x88FF88;
        } else if (button.id == 202) {
            NetworkHandler.INSTANCE.sendToServer(new CPacketAltarEditor(CPacketAltarEditor.MODE_CLEAR, 0, 0, 0));
            selectedIndex = -1;
            status = "已清空";
            statusColor = 0x88FF88;
        }
    }

    private int parseInt(String s, int def) {
        try {
            return Integer.parseInt(s.trim());
        } catch (Exception e) {
            return def;
        }
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        super.onGuiClosed();
    }
}
