package yc.ycqin.doth.event;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.DOTHMod;
import yc.ycqin.doth.IPlayerShadow;
import yc.ycqin.doth.client.DOTHKeyBind;
import yc.ycqin.doth.client.FilterClient;
import yc.ycqin.doth.client.gui.GuiPoseSelector;
import yc.ycqin.doth.common.Iplayer.IRideableParasite;
import yc.ycqin.doth.common.capability.CapabilityShadow;
import yc.ycqin.doth.network.*;
import yc.ycqin.doth.common.entity.*;

@Mod.EventBusSubscriber(value = Side.CLIENT, modid = DOTHMod.MODID)
@SideOnly(Side.CLIENT)
public class KeyInputHandler {
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            if (!yc.ycqin.doth.config.SRPCompatConfig.enabled && DOTHKeyBind.TOGGLE_MONSTER_PARTS.isPressed()) {
                NetworkHandler.INSTANCE.sendToServer(new CPacketToggleMonsterParts());
            }
            if (DOTHKeyBind.SHOOT_WORM.isPressed()) {
                NetworkHandler.INSTANCE.sendToServer(new CPacketShootWorm());
            }
            if (DOTHKeyBind.SHOOT_ALAFHA.isPressed()) {
                NetworkHandler.INSTANCE.sendToServer(new CPacketShootAlafhaBall());
            }
            if (DOTHKeyBind.SHOOT_NADE.isPressed()) {
                NetworkHandler.INSTANCE.sendToServer(new CPacketShootNade());
            }
            if (DOTHKeyBind.SHOOT_SPINEBALL.isPressed()) {
                NetworkHandler.INSTANCE.sendToServer(new CPacketShootSpineball());
            }
            if (DOTHKeyBind.SHOOT_LENCIABALL.isPressed()) {
                NetworkHandler.INSTANCE.sendToServer(new CPacketShootLenciaBall());
            }
            if (DOTHKeyBind.KEY_SHOOT_PULLBALL.isPressed()) {
                NetworkHandler.INSTANCE.sendToServer(new CPacketShootPullball());
            }
            if (DOTHKeyBind.SPAWN_ORB_VOID.isPressed()) {
                NetworkHandler.INSTANCE.sendToServer(new CPacketSpawnOrbVoid());
            }
            if (DOTHKeyBind.SHOOT_FLAM.isPressed()) {
                NetworkHandler.INSTANCE.sendToServer(new CPacketShootFlam());
            }
            if (DOTHKeyBind.TOGGLE_SHADOW.isPressed()) {
                NetworkHandler.INSTANCE.sendToServer(new CPacketToggleShadow(1));
            }
            if (DOTHKeyBind.TOGGLE_SHADOW_KL.isPressed()) {
                NetworkHandler.INSTANCE.sendToServer(new CPacketToggleShadow(2));
            }
            if (DOTHKeyBind.NEURO_LINK.isPressed()) {
                NetworkHandler.INSTANCE.sendToServer(new CPacketNeuroLink());
            }
            if (DOTHKeyBind.HEBLU_LB.isPressed()) {
                Minecraft mc = Minecraft.getMinecraft();
                boolean force = mc.gameSettings.keyBindSneak.isKeyDown();
                NetworkHandler.INSTANCE.sendToServer(new CPacketSpawnLightBarrage(force));
            }
            if (DOTHKeyBind.KEY_DROPTEARS.isPressed()) {
                Minecraft mc = Minecraft.getMinecraft();
                NetworkHandler.INSTANCE.sendToServer(new CPacketC2SDropTears(mc.player.getEntityId()));
            }
            if (DOTHKeyBind.KEY_POSE_MENU.isPressed()) {
                Minecraft.getMinecraft().displayGuiScreen(new GuiPoseSelector());
            }
            if (DOTHKeyBind.KEY_VOMIT_BLOOD.isPressed()) {
                NetworkHandler.INSTANCE.sendToServer(new CPacketAuxP());
            }
            if (DOTHKeyBind.KEY_FLESH_PARTICLE.isPressed()) {
                NetworkHandler.INSTANCE.sendToServer(new CPacketSpawnFleshParticle());
            }
            // 寄染索：发射/收回（srpc 兼容模式关闭时可用）
            if (!yc.ycqin.doth.config.SRPCompatConfig.enabled && DOTHKeyBind.LATCH_DOTH.isPressed()) {
                boolean sneaking = Minecraft.getMinecraft().gameSettings.keyBindSneak.isKeyDown();
                Entity pointed = getTargetFromCrosshair(Minecraft.getMinecraft(), Minecraft.getMinecraft().player);
                int pointedId = (pointed instanceof EntityLivingBase) ? pointed.getEntityId() : -1;
                NetworkHandler.INSTANCE.sendToServer(new CPacketLatchDOTH(sneaking, pointedId));
            }
            if (DOTHKeyBind.DRAGON_SLASH.isPressed()) {
                handleDragonSlash();
            }
            // 麒麟次元斩：永远准心瞄准；按住 shift 允许锁定任意目标（含寄生兽/创造），无目标则沿准心放扇形斩
            if (DOTHKeyBind.KirinSlash.isPressed()) {
                boolean allowAny = Minecraft.getMinecraft().gameSettings.keyBindSneak.isKeyDown();
                NetworkHandler.INSTANCE.sendToServer(new CPacketKirinSlashRelease(
                        allowAny, yc.ycqin.doth.client.KirinSlashClient.getDamage(),
                        yc.ycqin.doth.client.KirinSlashClient.getCount()));
            }
            // 客户端冷暖滤镜：循环 关闭 → 寒冷 → 炎热 → 关闭（/dothfilter 调参）
            if (DOTHKeyBind.Filter.isPressed()) {
                FilterClient.toggleMode();
                Minecraft.getMinecraft().player.sendMessage(new TextComponentString(
                        "§b[滤镜]§r 模式 → " + FilterClient.getModeName()
                                + "（/dothfilter intensity/color 可调参数）"));
            }
            if (DOTHKeyBind.KIRIN_SKILL.isPressed()) {
                EntityPlayerSP player = Minecraft.getMinecraft().player;
                IPlayerShadow shadow = player.getCapability(CapabilityShadow.PLAYER_SHADOW,null);
                if (shadow != null && shadow.getShadowType() != 2) return;
                double reach = 64.0;
                Vec3d eye = player.getPositionEyes(1.0F);
                Vec3d look = player.getLookVec();
                Vec3d target = eye.add(new Vec3d(look.x * reach, look.y * reach, look.z * reach));
                RayTraceResult result = player.world.rayTraceBlocks(eye, target, false, true, false);
                Entity pointedEntity = null;
                // 优先检测实体
                for (Entity e : player.world.getEntitiesWithinAABBExcludingEntity(player, player.getEntityBoundingBox().grow(reach))) {
                    if (e.canBeCollidedWith() && e.getEntityBoundingBox().grow(0.5).calculateIntercept(eye, target) != null) {
                        pointedEntity = e;
                        break;
                    }
                }
                BlockPos targetPos;
                if (pointedEntity instanceof EntityLivingBase) {
                    // 取实体下方的固体方块位置
                    BlockPos pos = new BlockPos(pointedEntity.posX, pointedEntity.posY, pointedEntity.posZ);
                    while (pos.getY() > 0 && player.world.isAirBlock(pos)) {
                        pos = pos.down();
                    }
                    targetPos = pos;
                } else if (result != null && result.typeOfHit == RayTraceResult.Type.BLOCK) {
                    targetPos = result.getBlockPos();
                } else {
                    return;
                }
// 1. 发送广播包，让所有客户端开始法阵动画
                CPacketKirinSkill framePacket = new CPacketKirinSkill(targetPos, 60);
                NetworkHandler.INSTANCE.sendToServer(framePacket); // 注意：需要服务端处理转发，或者直接在服务端广播

                new Thread(() -> {
                    try { Thread.sleep(3000); } catch (InterruptedException e) {}
                    Minecraft.getMinecraft().addScheduledTask(() -> {
                        NetworkHandler.INSTANCE.sendToServer(new CPacketKirinExecute(targetPos));
                    });
                }).start();
            }
        }
    }

    private static byte lastFlyState = 0;

    @SubscribeEvent
    public static void onRideKeyEvent(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        // srpc 兼容模式：禁用骑乘飞行/下降按键（跳跃上升 + 下降键）
        if (yc.ycqin.doth.config.SRPCompatConfig.enabled) return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.player;
        if (player == null) return;

        Entity ridden = player.getRidingEntity();
        if (!(ridden instanceof IRideableParasite)) {
            lastFlyState = 0;
            return;
        }

        byte flyState = 0;
        if (mc.gameSettings.keyBindJump.isKeyDown()) {
            flyState |= 1; // 上升
        }
        if (DOTHKeyBind.KEY_DESCEND.isKeyDown()) {
            flyState |= 2; // 下降
        }
        if (ridden.onGround) {
            flyState |= 4; // 地面标志
        }

        // 只在状态变化时发送
        if (flyState != lastFlyState) {
            ((IRideableParasite) ridden).setFlyState(flyState);
            NetworkHandler.INSTANCE.sendToServer(new CPacketFlyState(ridden.getEntityId(), flyState));
            lastFlyState = flyState;
        }
    }

    private static void handleDragonSlash() {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.player;
        // 从玩家视线射线检测目标
        Entity target = getTargetFromCrosshair(mc, player);
        if (target != null && target instanceof EntityLivingBase) {
            // 发送请求包到服务端
            NetworkHandler.INSTANCE.sendToServer(new CPacketDragonSlash(target.getEntityId()));
            // 客户端播放一个短暂的准备音效
            mc.world.playSound(player.posX, player.posY, player.posZ,
                    SoundEvent.REGISTRY.getObject(new ResourceLocation("minecraft", "entity.enderdragon.flap")),
                    SoundCategory.PLAYERS, 0.8F, 2.0F, false);
        }
    }
    /**
     * 从玩家准星获取目标实体（射线追踪）
     */
    private static Entity getTargetFromCrosshair(Minecraft mc, EntityPlayer player) {
        System.out.println("doth getTargetFromCrosshair");
        World world = player.world;

        // ----- 服务端射线追踪（完全在服务端执行）-----
        Vec3d origin = player.getPositionEyes(1.0F);
        Vec3d lookVec = player.getLook(1.0F);
        double range = 64.0; // 可调
        Vec3d end = origin.add(lookVec.scale(range));

        // 先检测方块（看是否被挡住）
        RayTraceResult blockHit = world.rayTraceBlocks(origin, end, false, true, true);
        double blockDist = blockHit != null ? origin.distanceTo(blockHit.hitVec) : range;

        // 检测实体（遍历路径上的实体）
        EntityLivingBase target = null;
        double closestDist = Double.MAX_VALUE;

        // 获取一定范围内的所有实体
        for (Entity entity : world.getEntitiesWithinAABB(EntityLivingBase.class,
                player.getEntityBoundingBox().grow(range))) {
            if (entity == player) continue;
            // 检测射线与实体碰撞箱的交点
            RayTraceResult entityHit = entity.getEntityBoundingBox().calculateIntercept(origin, end);
            if (entityHit != null) {
                double dist = origin.distanceTo(entityHit.hitVec);
                // 实体必须在方块之前（如果没撞方块，dist < range）
                if (dist <= blockDist && dist < closestDist) {
                    closestDist = dist;
                    target = (EntityLivingBase) entity;
                    return target;
                }
            }
        }
        return null;
    }
}