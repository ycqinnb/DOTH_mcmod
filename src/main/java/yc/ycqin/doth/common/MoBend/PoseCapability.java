package yc.ycqin.doth.common.MoBend;

public class PoseCapability implements CapabilityPose.IPoseCapability {
    private int poseId = 0; // 默认无姿势
    @Override public int getPoseId() { return poseId; }
    @Override public void setPoseId(int id) { this.poseId = id; }
}
