package yc.ycqin.doth.client.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import yc.ycqin.doth.common.MoBend.PoseType;
import yc.ycqin.doth.network.CPacketPoseChange;
import yc.ycqin.doth.network.NetworkHandler;

import java.util.Arrays;
import java.util.List;

public class GuiPoseSelector extends GuiScreen {
    private int selected = 0;
    private List<PoseType> poses = Arrays.asList(PoseType.values());

    @Override
    public void initGui() {
        super.initGui();
        int y = height / 2 - (poses.size() * 20) / 2;
        for (int i = 0; i < poses.size(); i++) {
            PoseType p = poses.get(i);
            this.buttonList.add(new GuiButton(i, width/2 - 50, y + i*22, 100, 20, p.name));
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        int id = button.id;
        PoseType pose = poses.get(id);
        // 发送网络包到服务器
        NetworkHandler.INSTANCE.sendToServer(new CPacketPoseChange(pose.id));
        mc.displayGuiScreen(null);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRenderer, "Select Pose", width/2, height/2 - 40, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
