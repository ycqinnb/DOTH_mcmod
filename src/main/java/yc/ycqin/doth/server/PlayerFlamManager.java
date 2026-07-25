package yc.ycqin.doth.server;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityFlam;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerFlamManager {
    private static final Map<UUID, Integer> activeFlams = new HashMap<>();

    public static void registerFlam(EntityPlayer player, EntityFlam flam) {
        activeFlams.put(player.getUniqueID(), flam.getEntityId());
    }

    public static EntityFlam getActiveFlam(EntityPlayer player, World world) {
        Integer id = activeFlams.get(player.getUniqueID());
        if (id == null) return null;
        Entity entity = world.getEntityByID(id);
        if (entity instanceof EntityFlam && entity.isEntityAlive()) {
            return (EntityFlam) entity;
        } else {
            activeFlams.remove(player.getUniqueID());
            return null;
        }
    }

    public static void removeFlam(EntityPlayer player) {
        activeFlams.remove(player.getUniqueID());
    }

    // 维度改变或玩家退出时调用
    public static void removeAllForPlayer(EntityPlayer player) {
        activeFlams.remove(player.getUniqueID());
    }
}