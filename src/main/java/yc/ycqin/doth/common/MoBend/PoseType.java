package yc.ycqin.doth.common.MoBend;

public enum PoseType {
    NONE(0, "默认"),
    KNEEL(1, "下跪"),
    BOW(2, "吐血"),
    EAT(3, "进食"),
    Sit(4,"坐下"),
    Sleep(5,"睡觉"),
    CurlUp(6,"蜷缩");

    public final int id;
    public final String name;
    PoseType(int id, String name) { this.id = id; this.name = name; }

    public static PoseType fromId(int id) {
        for (PoseType p : values()) if (p.id == id) return p;
        return NONE;
    }
}
