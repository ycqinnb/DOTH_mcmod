package yc.ycqin.doth.client;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * 客户端侧次元斩参数（只影响当前玩家发出的斩击，随包发给服务端）。
 */
@SideOnly(Side.CLIENT)
public class KirinSlashClient {

    private static float damage = 12.0F; // SRP 原版默认伤害
    private static int count = 30;       // 扇形斩数量（激光网密度，默认 30）

    private KirinSlashClient() {}

    public static float getDamage() {
        return damage;
    }

    public static void setDamage(float dmg) {
        damage = Math.max(0.0F, Math.min(100000.0F, dmg));
    }

    public static int getCount() {
        return count;
    }

    public static void setCount(int c) {
        count = Math.max(1, Math.min(200, c));
    }
}
