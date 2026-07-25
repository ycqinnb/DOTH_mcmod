package yc.ycqin.doth.common.skill;

import com.dhanantry.scapeandrunparasites.entity.monster.inborn.EntityMudo;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.PacketSpecialDeath;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import yc.ycqin.doth.network.NetworkHandler;
import yc.ycqin.doth.network.SPacketDragonSlash;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class SkillDragonSlash {
    /** 每 tick 移动距离 */
    private static final double SPEED_PER_TICK = 0.45;
    private static final Map<UUID, ActiveDive> ACTIVE_DIVES = new ConcurrentHashMap<>();
    private static class ActiveDive {
        final int targetId;
        final Vec3d diveDirection;
        final Vec3d startPos;
        final Vec3d behind;
        boolean slashTriggered = false;
        int ticksInAir = 0;
        ActiveDive(int targetId, Vec3d diveDirection, Vec3d startPos, Vec3d behind) {
            this.targetId = targetId;
            this.diveDirection = diveDirection;
            this.startPos = startPos;
            this.behind = behind;
        }
    }
    // ==================== 入口 ====================
    public static void startDragonSlash(EntityPlayerMP attacker, int targetId) {
        World world = attacker.world;
        Entity target = world.getEntityByID(targetId);
        if (!(target instanceof EntityLivingBase)) {
            System.out.println("[DOTH] DragonSlash failed: target is not a living entity, id=" + targetId);
            return;
        }
        EntityLivingBase victim = (EntityLivingBase) target;
        Vec3d targetForward = victim.getLookVec();
        if (targetForward.lengthSquared() < 0.01) {
            targetForward = victim.getForward(); // 备选
            if (targetForward.lengthSquared() < 0.01) {
                targetForward = new Vec3d(0, 0, 1);
            }
        }
        targetForward = targetForward.normalize();
        Vec3d startPos = new Vec3d(victim.posX + targetForward.x * 10,
                victim.posY + 10,
                victim.posZ + targetForward.z * 10);
        Vec3d behind = new Vec3d(victim.posX - targetForward.x * 3,
                victim.posY,
                victim.posZ - targetForward.z * 3);
        // 确保起始点不在方块内
        BlockPos startBlock = new BlockPos(MathHelper.floor(startPos.x), MathHelper.floor(startPos.y), MathHelper.floor(startPos.z));
        if (!world.isAirBlock(startBlock)) {
            startPos = new Vec3d(startPos.x, startPos.y + 1, startPos.z);
        }
        Vec3d diveDir = behind.subtract(startPos).normalize();
        // 传送玩家到起点
        attacker.setPositionAndUpdate(startPos.x, startPos.y, startPos.z);
        attacker.fallDistance = 0;
        attacker.hurtResistantTime = 60;
        attacker.swingArm(attacker.getActiveHand());
        ACTIVE_DIVES.put(attacker.getUniqueID(),
                new ActiveDive(targetId, diveDir, startPos, behind));
        System.out.println("[DOTH] DragonSlash started: attacker=" + attacker.getName()
                + " targetId=" + targetId + " start=" + startPos + " end=" + behind
                + " dir=" + diveDir);
    }
    // ==================== 每 tick 手动移动 ====================
    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (ACTIVE_DIVES.isEmpty()) return;
        Iterator<Map.Entry<UUID, ActiveDive>> it = ACTIVE_DIVES.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, ActiveDive> entry = it.next();
            UUID attackerUUID = entry.getKey();
            ActiveDive dive = entry.getValue();
            if (dive.slashTriggered) {
                it.remove();
                continue;
            }
            dive.ticksInAir++;
            // 获取攻击者玩家
            EntityPlayerMP attacker = null;
            for (EntityPlayerMP p : FMLCommonHandler.instance()
                    .getMinecraftServerInstance().getPlayerList().getPlayers()) {
                if (p.getUniqueID().equals(attackerUUID)) {
                    attacker = p;
                    break;
                }
            }
            if (attacker == null || attacker.isDead) {
                it.remove();
                continue;
            }
            // 获取目标
            Entity targetEntity = attacker.world.getEntityByID(dive.targetId);
            EntityLivingBase victim = (targetEntity instanceof EntityLivingBase
                    && !targetEntity.isDead) ? (EntityLivingBase) targetEntity : null;
            if (victim == null) {
                cancelDive(attacker, dive);
                it.remove();
                System.out.println("[DOTH] DragonSlash cancelled: target lost");
                continue;
            }
            if (dive.ticksInAir > 200) {
                cancelDive(attacker, dive);
                it.remove();
                System.out.println("[DOTH] DragonSlash cancelled: timeout");
                continue;
            }
            // ==== 手动移动玩家 ====
            Vec3d currentPos = attacker.getPositionVector();
            Vec3d nextPos = currentPos.add(dive.diveDirection.scale(SPEED_PER_TICK));
            // 检查是否已越过终点
            double dotNow = currentPos.subtract(dive.behind)
                    .dotProduct(dive.diveDirection);
            double dotNext = nextPos.subtract(dive.behind)
                    .dotProduct(dive.diveDirection);
            boolean passedTarget = dotNow >= 0 || dotNext >= 0
                    || attacker.getDistance(victim) < 2.5;
            if (passedTarget) {
                dive.slashTriggered = true;
                executeSlash(attacker, victim, dive);
                it.remove();
            } else {
                // 手动推进位置
                attacker.setPositionAndUpdate(nextPos.x, nextPos.y, nextPos.z);
                attacker.fallDistance = 0;
                attacker.motionX = attacker.motionY = attacker.motionZ = 0;
            }
        }
    }
    // ==================== 辅助方法 ====================
    private static void cancelDive(EntityPlayerMP attacker, ActiveDive dive) {

        attacker.motionX = attacker.motionY = attacker.motionZ = 0;
        attacker.fallDistance = 0;
    }
    private static void executeSlash(EntityPlayerMP attacker,
                                     EntityLivingBase victim,
                                     ActiveDive dive) {
        World world = attacker.world;
        Vec3d normal = dive.diveDirection;
        // 落脚到身后位置
        attacker.setPositionAndUpdate(dive.behind.x, dive.behind.y, dive.behind.z);
        attacker.motionX = attacker.motionY = attacker.motionZ = 0;
        attacker.fallDistance = 0;

        attacker.swingArm(attacker.getActiveHand());
        // 切割平面
        float height = victim.height;
        int sliceCount = 6;
        int planes = sliceCount - 1;
        float[] offsets = new float[planes];
        for (int i = 0; i < planes; i++) {
            offsets[i] = -height * 0.4F + height * 0.8F * i / (planes - 1);
        }
        // 发送分尸包
        SPacketDragonSlash packet = new SPacketDragonSlash(
                victim.getEntityId(),
                (float) normal.x, (float) normal.y, (float) normal.z,
                offsets,
                (float) victim.posX, (float) victim.posY, (float) victim.posZ);
        NetworkHandler.INSTANCE.sendToAllTracking(packet, victim);
        if (victim instanceof EntityPlayerMP) {
            NetworkHandler.INSTANCE.sendTo(packet,(EntityPlayerMP) victim);
        }
        // 即死
        victim.attackEntityFrom(DamageSource.causePlayerDamage(attacker), Float.MAX_VALUE);
        //victim.setHealth(0.0F);
        KirinSkillHelper.nbSetHealth(victim,0);
        victim.onDeath(DamageSource.causePlayerDamage(attacker));
        summonMudoLeap(world, victim.posX, victim.posY, victim.posZ);
        System.out.println("[DOTH] DragonSlash executed: victim=" + victim.getName()
                + " slices=" + sliceCount);
    }
    private static void summonMudoLeap(World world, double x, double y, double z) {
        AxisAlignedBB aabb = new AxisAlignedBB(x - 15, y - 5, z - 15,
                x + 15, y + 5, z + 15);
        for (EntityMudo mudo : world.getEntitiesWithinAABB(EntityMudo.class, aabb)) {
            double dx = x - mudo.posX;
            double dy = y - mudo.posY;
            double dz = z - mudo.posZ;
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist < 0.1) dist = 0.1;
            double leap = 0.5 + Math.min(dist / 10.0, 0.8);
            mudo.motionX = (dx / dist) * leap;
            mudo.motionY = 0.6 + (dy / dist) * leap;
            mudo.motionZ = (dz / dist) * leap;
        }
    }
}