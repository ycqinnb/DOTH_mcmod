package yc.ycqin.doth.common.entity;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

/**
 * 数学工具类，移植自 srpcotesia 的 MiscMath
 * 仅包含 EntityLatch 需要的方法
 */
public class LatchMathHelper {

    public static Vec3d lerp(Vec3d start, Vec3d end, double partial) {
        return start.add(end.subtract(start).scale(partial));
    }

    public static boolean isBadNumber(double num) {
        return Double.isNaN(num) || Double.isInfinite(num);
    }

    public static boolean isBadPosition(Entity ent) {
        return ent != null && isBadPosition(ent.getPositionVector());
    }

    public static boolean isBadPosition(Vec3d pos) {
        return isBadNumber(pos.x) || isBadNumber(pos.y) || isBadNumber(pos.z);
    }
}
