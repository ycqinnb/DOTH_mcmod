package yc.ycqin.doth.common.skill;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.math.AxisAlignedBB;
import yc.ycqin.doth.common.Iplayer.IPlayerNeuroLink;
import yc.ycqin.doth.common.capability.CapabilityNeuroLink;
import yc.ycqin.doth.network.SPacketSyncNeuroLink;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class NeuroLinkSkill {
    private static final Random RAND = new Random();
    private static final int CHANNEL_DURATION = 140; // 7秒
    private static final int UPDATE_INTERVAL = 20;   // 每 20 tick 更新目标列表
    private static final int ABSORB_INTERVAL = 10;   // 每 10 tick 吸收增益并施加负面效果
    private static final int RANGE = 24;

    // 原版负面效果列表
    private static final String[] HACK_EFFECTS = {
            "140;minecraft:mining_fatigue;1",
            "140;minecraft:nausea;1",
            "140;minecraft:blindness;1",
            "140;minecraft:hunger;1",
            "140;minecraft:weakness;1",
            "140;srparasites:bleed;1",
            "140;srparasites:effectneg;1",
            "140;srparasites:effectpos;1",
            "140;srparasites:muscleout;1",
            "140;srparasites:overheating;1",
            "140;srparasites:indeaf;1",
            "140;srparasites:novision;1",
            "140;srparasites:braining;1"
    };

    // 主动释放技能（开始施法）
    public static boolean startChannel(EntityPlayer player) {
        if (player.world.isRemote) return false;
        IPlayerNeuroLink neuro = player.getCapability(CapabilityNeuroLink.PLAYER_NEURO_LINK, null);
        if (neuro == null) return false;
        // 冷却已移除，仅检查是否已在引导中
        if (neuro.isChanneling()) return false;

        neuro.setChanneling(true);
        neuro.setChannelTicks(CHANNEL_DURATION);
        syncState(player, true, new ArrayList<>());
        return true;
    }

    // 每 tick 由服务端调用
    public static void onPlayerTick(EntityPlayer player) {
        if (player.world.isRemote) return;
        IPlayerNeuroLink neuro = player.getCapability(CapabilityNeuroLink.PLAYER_NEURO_LINK, null);
        if (neuro == null) return;

        if (neuro.isChanneling()) {
            int ticks = neuro.getChannelTicks();
            if (ticks <= 0) {
                finishChannel(player, neuro);
            } else {
                if ((CHANNEL_DURATION - ticks) % UPDATE_INTERVAL == 0) {
                    updateTargetsAndSync(player, neuro);
                }
                if (ticks <= 80 && ticks >= 20 && (ticks % ABSORB_INTERVAL == 0)) {
                    absorbBuffsAndApplyDebuff(player, neuro);
                }
                neuro.setChannelTicks(ticks - 1);
            }
        }
    }

    private static void updateTargetsAndSync(EntityPlayer player, IPlayerNeuroLink neuro) {
        AxisAlignedBB aabb = player.getEntityBoundingBox().grow(RANGE);
        List<EntityLivingBase> found = player.world.getEntitiesWithinAABB(EntityLivingBase.class, aabb,
                e -> e != player && !(e instanceof EntityParasiteBase) && e.isEntityAlive());
        List<Integer> targetIds = found.stream().limit(5).map(EntityLivingBase::getEntityId).collect(Collectors.toList());
        neuro.setTargets(targetIds);
        syncState(player, true, targetIds);
    }

    private static void absorbBuffsAndApplyDebuff(EntityPlayer player, IPlayerNeuroLink neuro) {
        List<Integer> targetIds = neuro.getTargets();
        for (int id : targetIds) {
            EntityLivingBase target = (EntityLivingBase) player.world.getEntityByID(id);
            if (target == null || !target.isEntityAlive()) continue;
            if (target instanceof EntityParasiteBase) continue;

            // 收集增益效果并吸收（恢复生命）
            List<PotionEffect> beneficial = new ArrayList<>();
            for (PotionEffect effect : target.getActivePotionEffects()) {
                if (effect.getPotion().isBeneficial()) {
                    beneficial.add(effect);
                }
            }
            if (!beneficial.isEmpty()) {
                float healing = 0;
                for (PotionEffect effect : beneficial) {
                    healing += player.getMaxHealth() * 0.05f * (effect.getAmplifier() + 1);
                    target.removePotionEffect(effect.getPotion());
                }
                if (healing > 0) {
                    player.heal(healing);
                }
            }

            // 附加随机负面效果
            String[] parts = HACK_EFFECTS[RAND.nextInt(HACK_EFFECTS.length)].split(";");
            int duration = Integer.parseInt(parts[0]);
            String potionName = parts[1];
            int amplifier = Integer.parseInt(parts[2]);
            Potion potion = Potion.getPotionFromResourceLocation(potionName);
            if (potion != null) {
                SRPPotions.applyStackPotion(potion, target, duration, amplifier);
            }
        }
    }

    private static void finishChannel(EntityPlayer player, IPlayerNeuroLink neuro) {
        // 最后一次吸收
        absorbBuffsAndApplyDebuff(player, neuro);
        // 结束施法
        neuro.setChanneling(false);
        neuro.setChannelTicks(0);
        neuro.setTargets(new ArrayList<>());
        syncState(player, false, new ArrayList<>());
    }

    private static void syncState(EntityPlayer player, boolean channeling, List<Integer> targets) {
        SPacketSyncNeuroLink packet = new SPacketSyncNeuroLink(player.getEntityId(), channeling, targets, 0);
        for (EntityPlayerMP other : player.getServer().getEntityWorld().getPlayers(EntityPlayerMP.class, p -> true)) {
            yc.ycqin.doth.network.NetworkHandler.INSTANCE.sendTo(packet, other);
        }
    }
}