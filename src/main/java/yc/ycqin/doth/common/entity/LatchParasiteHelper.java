package yc.ycqin.doth.common.entity;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.BlockPos;
import yc.ycqin.doth.IPlayerModelParts;
import yc.ycqin.doth.event.CapabilityHandler;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * 寄生虫辅助工具类，移植自 srpcotesia 的 ParasiteInteractions
 * 仅包含 EntityLatch 需要的方法
 */
public class LatchParasiteHelper {

    /**
     * 检查玩家是否处于感染/寄生虫状态
     */
    public static boolean isPlayerParasite(EntityPlayer player) {
        IPlayerModelParts parts = player.getCapability(CapabilityHandler.PLAYER_MODEL_PARTS, null);
        return parts != null && parts.useMonsterParts();
    }

    /**
     * 获取 bloom 等级（简化版，从 capability 或兜底返回1）
     */
    public static int getBloom(EntityPlayer player) {
        // 在寄群日记 mod 中，bloom 对应 useMonsterParts 状态
        // 简化：感染 = bloom 1，否则 0
        return isPlayerParasite(player) ? 1 : 0;
    }

    /**
     * 检查实体是否是寄生虫
     */
    public static boolean isParasite(EntityLivingBase entity) {
        if (entity instanceof EntityParasiteBase) return true;
        if (entity instanceof EntityPlayer) {
            return isPlayerParasite((EntityPlayer) entity);
        }
        return false;
    }

    /**
     * 处理击杀并添加进化点数
     */
    public static void processKillAddPoints(EntityPlayer player, EntityLivingBase victim) {
        if (!SRPConfigSystems.useEvolution) return;
        // 简化版：直接添加击杀点数
        addKillsOnPlayerBehalf(victim.getPosition(), player,
                SRPConfigSystems.valueKill, player.world);
    }

    /**
     * 以玩家名义添加击杀记录
     */
    public static void addKillsOnPlayerBehalf(BlockPos pos, EntityPlayer player,
                                               int amount, net.minecraft.world.World world) {

    }

    /**
     * 同化被杀死的生物
     * @param victim 被害者
     * @param owner 寄染索主人
     * @param chance 同化几率 (0.0 ~ 1.0)
     */
    public static boolean tryAssimilateOnKill(EntityLivingBase victim, EntityPlayer owner, double chance) {
        if (victim == null || owner == null) return false;
        if (victim.world.isRemote) return false;
        if (victim.world.rand.nextDouble() <= chance) {
            NBTTagCompound tags = victim.getEntityData();
            tags.setUniqueId("manager", owner.getPersistentID());
            ParasiteEventEntity.convertEntity(victim, victim.getEntityData(), true,
                    SRPConfigSystems.COTHVictimParasite);
            return true;
        }
        return false;
    }

    /**
     * 获取寄生虫管理者的UUID
     */
    @Nullable
    public static UUID getManagerUUID(EntityParasiteBase parasite) {
        if (parasite == null) return null;
        NBTTagCompound tags = parasite.getEntityData();
        if (tags.hasKey("manager")) {
            return tags.getUniqueId("manager");
        }
        return null;
    }

    /**
     * 对目标施加 COTH 感染效果
     */
    public static void inflictCOTH(EntityPlayer player, EntityLivingBase target, boolean hard) {
        // 简化版：留空，由 SRP 系统的 latch 攻击自行处理
    }

    /**
     * 强制取消隐藏状态
     */
    public static boolean forceUnhide(EntityLivingBase entity) {
        // 简化版：对寄生虫类型取消隐藏
        return entity instanceof EntityParasiteBase;
    }
}
