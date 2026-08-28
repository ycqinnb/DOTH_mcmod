package yc.ycqin.doth.common.entity.tileEntity;

import com.dhanantry.scapeandrunparasites.SRPMain;
import com.dhanantry.scapeandrunparasites.client.particle.ParticleSpawner;
import com.dhanantry.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.network.SRPPacketParticle;
import com.srpcotesia.capability.CapabilityParasitePlayer;
import com.srpcotesia.capability.ParasitePlayer;
import com.srpcotesia.entity.parasites.EntityVodo;
import com.srpcotesia.SRPCNetwork;
import com.srpcotesia.network.HideTogglePacket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.management.PlayerChunkMapEntry;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ITickable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTank;
import net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import yc.ycqin.doth.DOTHMod;
import yc.ycqin.doth.IPlayerModelParts;
import yc.ycqin.doth.common.entity.LatchCapabilityHandler;
import yc.ycqin.doth.common.skill.KirinSkillHelper;
import yc.ycqin.doth.event.CapabilityHandler;
import yc.ycqin.doth.network.NetworkHandler;
import yc.ycqin.doth.network.SPacketSyncMonsterParts;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class TileEntityAltarController extends TileEntity implements ITickable {
        // 存储进入范围的生物及其计时器（tick计数）
        private Set<Integer> activeVictims = new HashSet<>();
        private final Map<Integer, Integer> victimTicks = new HashMap<>(); // 键为实体ID，值为计时器
        private static final int DELAY_TICKS = 100;   // 5秒延迟
        private static final int DAMAGE_INTERVAL = 20; // 1秒一次
        private static final float DAMAGE_PERCENT = 0.1F; // 10%最大生命值

        public int transformProgress = 0;            // 0 = 空闲, 1 ~ durationTicks = 转换中
        private ItemStack originalItem = ItemStack.EMPTY;
        private ItemStack targetItem = ItemStack.EMPTY;
        private yc.ycqin.doth.common.recipe.AltarRecipe currentRecipe = null; // 当前执行的配方
        private int bloodCostPerTick = 12;  // 每 tick 扣血量（整数），余数在完成时扣除
        private int totalBloodCost = 1000;
        private int durationTicks = 80;     // 当前配方总耗时（tick）

        // ===== EntityVodo 献祭（srpc 兼容）：绿色光柱 + 献祭完成后解除伪装 =====
        private int vodoVictimId = -1;        // 正在被献祭的 EntityVodo 实体 ID
        private int vodoTargetPlayerId = -1;  // 目标 srpc 感染玩家实体 ID
        private static final double VODO_PLAYER_RANGE = 24.0D; // 检测感染玩家的范围（方块）

        private static Fluid getBloodFluid() {
            return FluidRegistry.getFluid("blood");
        }
        public ItemStack getCurrentItem() {
                return inventory.getStackInSlot(0);
        }
    public Set<Integer> getActiveVictims() {
        return activeVictims;
    }

    public int getVodoVictimId() {
        return vodoVictimId;
    }

    public int getVodoTargetPlayerId() {
        return vodoTargetPlayerId;
    }

    private FluidTank tank = new FluidTank(yc.ycqin.doth.common.recipe.AltarRecipeManager.tankCapacity) {
            @Override
            protected void onContentsChanged() {
               super.onContentsChanged();
               markDirty();
               syncToTrackingClients(); // 液体变化时同步给客户端
            }

            @Override
            public boolean canFillFluidType(FluidStack fluid) {
                if (fluid == null) return false;
                // 只允许匠魂的血液（流体名称为 "blood"）
                return "blood".equals(fluid.getFluid().getName());
            }
        };

        public FluidTank getTank() {
           return tank;
        }

    private final ItemStackHandler inventory = new ItemStackHandler(6) {
        @Override
        protected void onContentsChanged(int slot) {
            super.onContentsChanged(slot);
            markDirty();
            syncToTrackingClients();
        }
        @Override
        public boolean isItemValid(int slot, @Nonnull ItemStack stack) {
            return true; // 允许任意物品放入
        }
        @Override
        public int getSlotLimit(int slot) {
            return Math.max(1, yc.ycqin.doth.common.recipe.AltarRecipeManager.maxItemsPerSlot); // 每种物品可放多个
        }
    };

    // 配方由配置文件 config/doth_altar_recipes.json 提供（AltarRecipeManager）



    @Override
        public void update() {
            if (world == null) return;

            // 客户端：只做粒子表现。逻辑全部在服务端执行，
            // 否则双端各跑一遍转换会导致重复产出（假物品）
            if (world.isRemote) {
                spawnAltarParticles();
                if (transformProgress > 0) {
                    spawnTransformParticles(transformProgress);
                }
                if (world.getTotalWorldTime() % DAMAGE_INTERVAL == 0) {
                    for (int id : activeVictims) {
                        Entity e = world.getEntityByID(id);
                        if (e instanceof EntityLivingBase) {
                            spawnBloodParticles((EntityLivingBase) e);
                        }
                    }
                }
                return;
            }

            // ===== 以下全部为服务端逻辑 =====
            BlockPos center = getPos();
            // 检测祭坛周围 5x5x5 范围内的生物（不含玩家和寄生虫）
            AxisAlignedBB aabb = new AxisAlignedBB(center).grow(10, 5, 10);
            List<EntityLivingBase> nearby = world.getEntitiesWithinAABB(EntityLivingBase.class, aabb,
                    e -> e != null && e.isEntityAlive() && !(e instanceof EntityPlayer) && !e.getEntityData().hasKey("alter_void"));

            // 更新记录：新进入的添加，离开的移除
            Set<Integer> currentIds = nearby.stream().map(Entity::getEntityId).collect(Collectors.toSet());
            victimTicks.keySet().retainAll(currentIds);
            for (EntityLivingBase e : nearby) {
                victimTicks.putIfAbsent(e.getEntityId(), 0);
            }


            // 处理伤害和计时器
            for (Map.Entry<Integer, Integer> entry : victimTicks.entrySet()) {
                EntityLivingBase entity = (EntityLivingBase) world.getEntityByID(entry.getKey());
                if (entity == null || entity.isDead) continue;

                int ticks = entry.getValue();
                ticks++;
                entry.setValue(ticks);

                // 延迟期间不扣血
                if (ticks < DELAY_TICKS) continue;

                // 延迟已过，按间隔扣血
                if ((ticks - DELAY_TICKS) % DAMAGE_INTERVAL == 0) {
                    float maxHealth = entity.getMaxHealth();
                    float damage = maxHealth * DAMAGE_PERCENT;
                    float newHealth = Math.max(0,entity.getHealth() - damage);
                    if (newHealth <= 0 || Float.isNaN(newHealth) || Float.isInfinite(newHealth)){
                        if (entity.deathTime != 0) return;
                        KirinSkillHelper.nbSetHealth(entity, newHealth);
                        // 若正在被献祭的是 EntityVodo，视为献祭完成：解除目标玩家伪装
                        if (entity.getEntityId() == vodoVictimId && entity instanceof EntityVodo) {
                            onVodoSacrificed();
                        }
                        // 立即增加血液（因为生物已经确定死亡）
                        addBlood(1000);
                    } else {
                        KirinSkillHelper.nbSetHealth(entity,newHealth);
                        entity.addPotionEffect(new PotionEffect(MobEffects.SLOWNESS, 2000, 99));
                        entity.maxHurtTime = 10;
                        entity.hurtTime = entity.maxHurtTime;
                    }
                }
            }

            updateActiveVictims();

            // EntityVodo 献祭检测（触发绿色光柱，献祭完成后解除伪装）
            updateVodoDetection();

            // 合成改为手动触发：空手右键祭坛检测并开启（见 tryStartTransform），不再自动开始
            if (transformProgress > 0) {
                updateTransform();
            }
        }

        private void addBlood(int amount) {
            Fluid blood = getBloodFluid();
            if (blood == null) return;
            FluidStack stack = new FluidStack(blood, amount);
            tank.fill(stack, true);
        }

        // 血浆粒子（在受害者位置生成）
        private void spawnBloodParticles(EntityLivingBase target) {
            Random rand = world.rand;
            for (int i = 0; i < 10; i++) {
                double x = target.posX + (rand.nextDouble() - 0.5) * 0.8;
                double y = target.posY + rand.nextDouble() * 1.5;
                double z = target.posZ + (rand.nextDouble() - 0.5) * 0.8;
                double vx = (rand.nextDouble() - 0.5) * 0.3;
                double vy = rand.nextDouble() * 0.3;
                double vz = (rand.nextDouble() - 0.5) * 0.3;
                SRPMain.network.sendToAll(new SRPPacketParticle(x, y, z, target.width, target.height, (byte)1));
            }
        }

    private void spawnAltarParticles() {
        Random rand = world.rand;
        int particleCount = 3 + rand.nextInt(4); // 每 tick 3~6 个粒子，适中
        for (int i = 0; i < particleCount; i++) {
            // 随机选择以祭坛为中心的 10x10 区域内的 X,Z
            int dx = rand.nextInt(10) - 5;  // -5 ~ 4
            int dz = rand.nextInt(10) - 5;  // -5 ~ 4
            int worldX = pos.getX() + dx;
            int worldZ = pos.getZ() + dz;

            // 获取该位置的地面 Y 坐标（固体方块顶部）
            // 从祭坛下方 1 格开始向下找（防止悬空），最多找 30 格
            int groundY = pos.getY() - 1;
            while (groundY > 0 && world.isAirBlock(new BlockPos(worldX, groundY, worldZ))) {
                groundY--;
            }
            // 如果找到了非空气方块，粒子生成在其上方 0.2 格处
            if (!world.isAirBlock(new BlockPos(worldX, groundY, worldZ))) {
                double x = worldX + 0.5;
                double y = groundY + 0.2;
                double z = worldZ + 0.5;
                // 使用孢子粒子，速度和颜色随机（0,0,0 表示随机）
                ParticleSpawner.spawnParticle(SRPEnumParticle.SPORE, x, y, z, 0.0D, 0.05D, 0.0D, 0, 0, 0);
            }
        }
    }

    private void updateActiveVictims() {
        Set<Integer> newVictims = new HashSet<>();
        AxisAlignedBB aabb = new AxisAlignedBB(pos).grow(6, 3, 6);
        List<EntityLivingBase> list = world.getEntitiesWithinAABB(
                EntityLivingBase.class,
                aabb,
                e -> e != null
                        && e.isEntityAlive()
                        && !(e instanceof EntityPlayer)
                        && !(e instanceof EntityParasiteBase));

        for (EntityLivingBase e : list) {
            Integer ticks = victimTicks.get(e.getEntityId());
            if (ticks != null && ticks >= DELAY_TICKS) {
                newVictims.add(e.getEntityId());
            }
        }

        // 只有变化时才同步
        if (!newVictims.equals(activeVictims)) {
            activeVictims.clear();
            activeVictims.addAll(newVictims);
            markDirty();
            syncToTrackingClients();
        }
    }

    // ==================== EntityVodo 献祭（srpc 兼容） ====================

    /**
     * 每 tick 检测：若正在被献祭的生物是 EntityVodo，且附近存在 srpc 感染玩家
     * （被寄生的玩家 / 漫游者），则记录目标并同步给客户端渲染绿色光柱。
     */
    private void updateVodoDetection() {
        int oldVictim = vodoVictimId;
        int oldTarget = vodoTargetPlayerId;

        // 清理失效记录：Vodo 已死 / 已献祭完成 / 离开范围
        if (vodoVictimId >= 0) {
            Entity e = world.getEntityByID(vodoVictimId);
            if (!(e instanceof EntityVodo) || !e.isEntityAlive()
                    || ((EntityVodo) e).getHealth() <= 0.0F
                    || !victimTicks.containsKey(vodoVictimId)) {
                vodoVictimId = -1;
                vodoTargetPlayerId = -1;
            }
        }

        // 查找正在被献祭的 EntityVodo
        if (vodoVictimId < 0) {
            for (int id : victimTicks.keySet()) {
                Entity e = world.getEntityByID(id);
                if (e instanceof EntityVodo && e.isEntityAlive() && ((EntityVodo) e).getHealth() > 0.0F) {
                    vodoVictimId = id;
                    break;
                }
            }
        }

        // 查找 / 校验目标 srpc 感染玩家
        if (vodoVictimId >= 0) {
            EntityPlayer target = getVodoTargetPlayer();
            if (target == null || target.isDead || !isSrpcInfectedPlayer(target) || !isPlayerInRange(target)) {
                vodoTargetPlayerId = -1;
                EntityPlayer p = findSrpcInfectedPlayer();
                if (p != null) {
                    vodoTargetPlayerId = p.getEntityId();
                }
            }
        } else {
            vodoTargetPlayerId = -1;
        }

        // 状态变化时同步给客户端
        if (vodoVictimId != oldVictim || vodoTargetPlayerId != oldTarget) {
            markDirty();
            syncToTrackingClients();
        }
    }

    @Nullable
    private EntityPlayer getVodoTargetPlayer() {
        if (vodoTargetPlayerId < 0) return null;
        Entity e = world.getEntityByID(vodoTargetPlayerId);
        return e instanceof EntityPlayer ? (EntityPlayer) e : null;
    }

    /** 玩家是否为 srpc 感染玩家（被寄生的玩家 / 处于伪装（漫游者）状态） */
    private boolean isSrpcInfectedPlayer(EntityPlayer player) {
        ParasitePlayer pp = CapabilityParasitePlayer.get(player);
        return pp != null && (pp.isParasite() || pp.isHiding());
    }

    /** 玩家是否在祭坛附近范围内 */
    private boolean isPlayerInRange(EntityPlayer player) {
        return player.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)
                <= VODO_PLAYER_RANGE * VODO_PLAYER_RANGE;
    }

    /** 查找祭坛附近最近的 srpc 感染玩家 */
    @Nullable
    private EntityPlayer findSrpcInfectedPlayer() {
        EntityPlayer best = null;
        double bestDist = Double.MAX_VALUE;
        AxisAlignedBB aabb = new AxisAlignedBB(pos).grow(VODO_PLAYER_RANGE, VODO_PLAYER_RANGE, VODO_PLAYER_RANGE);
        List<EntityPlayer> players = world.getEntitiesWithinAABB(EntityPlayer.class, aabb);
        for (EntityPlayer p : players) {
            if (p == null || !p.isEntityAlive()) continue;
            if (!isSrpcInfectedPlayer(p)) continue;
            double d = p.getDistanceSq(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
            if (d < bestDist) {
                bestDist = d;
                best = p;
            }
        }
        return best;
    }

    /**
     * EntityVodo 被献祭完成：强制解除目标玩家的伪装（srpc setIsHiding(false)），
     * 以及本 mod 的感染形态（setUseMonsterParts(false)）。
     */
    private void onVodoSacrificed() {
        EntityPlayer target = getVodoTargetPlayer();
        if (target == null) {
            target = findSrpcInfectedPlayer();
        }
        forceUnhidePlayer(target);

        // 清除 Vodo 记录，停止光柱
        vodoVictimId = -1;
        vodoTargetPlayerId = -1;
        markDirty();
        syncToTrackingClients();
    }

    /** 强制解除玩家伪装（srpc + 本 mod） */
    private void forceUnhidePlayer(EntityPlayer player) {
        if (player == null) return;

        // 1) 解除 srpc 伪装：对齐原版 O 键 / latch 释放的 hide 切换逻辑
        //    setIsHiding(false) + setHideCooldown(20) + 发 HideTogglePacket 同步（客户端收到后播放解除特效）
        ParasitePlayer pp = CapabilityParasitePlayer.get(player);
        if (pp != null && pp.isHiding()) {
            pp.setIsHiding(false);
            pp.setHideCooldown(20);
            SRPCNetwork.PACKET_HANDLER.sendToAllTracking(
                    new HideTogglePacket(player.getEntityId(), false), player);
            if (player instanceof EntityPlayerMP) {
                SRPCNetwork.PACKET_HANDLER.sendTo(
                        new HideTogglePacket(player.getEntityId(), false), (EntityPlayerMP) player);
            }
        }

        // 2) 解除本 mod 感染形态（怪物部件），并同步给所有客户端（不能只改服务端 capability）
        IPlayerModelParts parts = player.getCapability(CapabilityHandler.PLAYER_MODEL_PARTS, null);
        if (parts != null && parts.useMonsterParts()) {
            parts.setUseMonsterParts(false);
            SPacketSyncMonsterParts packet = new SPacketSyncMonsterParts(player.getEntityId(), false);
            for (Entity other : player.world.playerEntities) {
                if (other instanceof EntityPlayerMP) {
                    NetworkHandler.INSTANCE.sendTo(packet, (EntityPlayerMP) other);
                }
            }
        }

        // 3) 一并解除本 mod 寄染索玩家的隐藏状态（若存在）
        yc.ycqin.doth.common.entity.ILatchParasitePlayer latch = LatchCapabilityHandler.get(player);
        if (latch != null && latch.isHiding()) {
            latch.setIsHiding(false);
            latch.setHideCooldown(0);
        }
    }

    private void updateTransform() {
        if (transformProgress <= 0) return;

        FluidStack blood = tank.getFluid();
        if (blood == null || blood.amount < bloodCostPerTick) {
            // 血液不足，中断转换
            cancelTransform();
            return;
        }

        // 每 tick 扣除血液
        blood.amount -= bloodCostPerTick;
        tank.setFluid(blood);

        transformProgress++;
        markDirty();
        syncToTrackingClients();

        // 每 tick 播放粒子
        spawnTransformParticles(transformProgress);

        if (transformProgress >= durationTicks) {
            // 完成转换
            finishTransform();
        }
    }

    private void startTransform(yc.ycqin.doth.common.recipe.AltarRecipe recipe) {
        this.currentRecipe = recipe;
        this.originalItem = ItemStack.EMPTY;
        this.targetItem = recipe.getOutput().copy();
        this.transformProgress = 1;
        this.totalBloodCost = recipe.bloodCost;
        this.durationTicks = Math.max(1, recipe.durationTicks);
        this.bloodCostPerTick = totalBloodCost / durationTicks; // 整数除法，余数在完成时扣
        markDirty();
        syncToTrackingClients();
    }

    private void finishTransform() {
        if (currentRecipe == null) {
            cancelTransform();
            return;
        }

        // 扣除剩余的血液（总成本 - 已扣部分）
        int remainder = totalBloodCost - bloodCostPerTick * durationTicks;
        FluidStack blood = tank.getFluid();
        if (blood == null || blood.amount < remainder) {
            // 血液不足，取消
            cancelTransform();
            return;
        }
        if (remainder > 0) {
            blood.amount -= remainder;
            tank.setFluid(blood);
        }

        // 消耗材料
        yc.ycqin.doth.common.recipe.AltarRecipeManager.consumeInputs(inventory, currentRecipe);

        // 产出物品（优先放入对应槽位/空格，放不下则掉落在祭坛上方）
        ItemStack out = currentRecipe.getOutput().copy();
        for (int i = 0; i < inventory.getSlots() && !out.isEmpty(); i++) {
            out = inventory.insertItem(i, out, false);
        }
        if (!out.isEmpty() && world != null) {
            net.minecraft.entity.item.EntityItem ei = new net.minecraft.entity.item.EntityItem(
                    world, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, out);
            world.spawnEntity(ei);
        }

        // 播放完成特效
        spawnCompleteEffect();

        // 重置状态
        transformProgress = 0;
        currentRecipe = null;
        originalItem = ItemStack.EMPTY;
        targetItem = ItemStack.EMPTY;
        markDirty();
        syncToTrackingClients();
    }

    private void cancelTransform() {
        transformProgress = 0;
        currentRecipe = null;
        originalItem = ItemStack.EMPTY;
        targetItem = ItemStack.EMPTY;
        // 可选：返还物品？不返还，直接清空转换标记
        markDirty();
        syncToTrackingClients();
    }

    private void spawnTransformParticles(int progress) {
        if (world == null || !world.isRemote) return;
        double centerX = pos.getX() + 0.5;
        double centerY = pos.getY() + 1.0;
        double centerZ = pos.getZ() + 0.5;
        float t = progress / (float) Math.max(1, durationTicks);
        int count = 5 + (int)(progress * 0.2);
        for (int i = 0; i < count; i++) {
            double angle = (world.getTotalWorldTime() + i) * 0.2;
            double radius = 1.2 * t;
            double x = centerX + Math.cos(angle) * radius;
            double z = centerZ + Math.sin(angle) * radius;
            double y = centerY + Math.sin(angle * 2) * 0.5;
            world.spawnParticle(EnumParticleTypes.SPELL_WITCH, x, y, z, 0, 0.1, 0);
            world.spawnParticle(EnumParticleTypes.FLAME, x, y, z, 0, 0.05, 0);
        }
    }

    private void spawnCompleteEffect() {
        if (world == null || world.isRemote) return;
        double centerX = pos.getX() + 0.5;
        double centerY = pos.getY() + 1.0;
        double centerZ = pos.getZ() + 0.5;
        for (int i = 0; i < 60; i++) {
            double x = centerX + (world.rand.nextDouble() - 0.5) * 2;
            double y = centerY + world.rand.nextDouble() * 2;
            double z = centerZ + (world.rand.nextDouble() - 0.5) * 2;
            world.spawnParticle(EnumParticleTypes.EXPLOSION_LARGE, x, y, z, 0, 0, 0);
            world.spawnParticle(EnumParticleTypes.REDSTONE, x, y, z, 1.0, 0.2, 0.2);
        }
    }

    /**
     * 空手右键触发：检测材料是否满足配方，满足且血液足够则开始转换。
     * 只在服务端调用（由 BlockAltarController 转发）。
     */
    public boolean tryStartTransform(EntityPlayer player) {
        if (transformProgress > 0) {
            if (player != null) {
                player.sendMessage(new TextComponentString(net.minecraft.util.text.TextFormatting.YELLOW + "[祭坛] 转换进行中，请稍候"));
            }
            return false;
        }

        // 从配方管理器查找匹配配方（最多 6 种材料，每种可多个）
        yc.ycqin.doth.common.recipe.AltarRecipe recipe = yc.ycqin.doth.common.recipe.AltarRecipeManager.findRecipe(inventory);
        if (recipe == null) {
            if (player != null) {
                player.sendMessage(new TextComponentString(net.minecraft.util.text.TextFormatting.RED + "[祭坛] 当前材料不满足任何配方"));
            }
            return false;
        }

        FluidStack blood = tank.getFluid();
        if (blood == null || blood.amount < recipe.bloodCost) {
            if (player != null) {
                player.sendMessage(new TextComponentString(net.minecraft.util.text.TextFormatting.RED + "[祭坛] 血液不足，需要 " + recipe.bloodCost + " mb"));
            }
            return false;
        }

        // 启动转换（不立即扣除血液，而是每 tick 扣）
        startTransform(recipe);
        if (player != null) {
            player.sendMessage(new TextComponentString(net.minecraft.util.text.TextFormatting.GREEN + "[祭坛] 开始转换！"));
        }
        return true;
    }

    // Capability 提供
    @Override
    public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
        if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) return true;
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return true;
        return super.hasCapability(capability, facing);
    }

    @Nullable
    @Override
    public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
        if (capability == CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY) return (T) tank;
        if (capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return (T) inventory;
        return super.getCapability(capability, facing);
    }

    // NBT 存储
    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        tank.writeToNBT(compound);
        compound.setTag("Inventory", inventory.serializeNBT());
        return compound;
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        tank.readFromNBT(compound);
        if (compound.hasKey("Inventory")) {
            inventory.deserializeNBT(compound.getCompoundTag("Inventory"));
        }
    }

    // 客户端同步（发送更新包）
    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToSyncNBT(tag);
        return new SPacketUpdateTileEntity(pos, 1, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
        readFromSyncNBT(pkt.getNbtCompound());
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        NBTTagCompound tag = super.getUpdateTag();
        writeToSyncNBT(tag);
        return tag;
    }

    @Override
    public void handleUpdateTag(NBTTagCompound tag) {
        super.handleUpdateTag(tag);
        readFromSyncNBT(tag);
    }

    private void writeToSyncNBT(NBTTagCompound tag) {
        tank.writeToNBT(tag);
        tag.setTag("Inventory", inventory.serializeNBT());
        int[] ids = activeVictims.stream().mapToInt(i -> i).toArray();
        tag.setIntArray("Victims", ids);
        tag.setInteger("TransformProgress", transformProgress); // 同步转换进度，供客户端渲染
        tag.setInteger("VodoVictimId", vodoVictimId);
        tag.setInteger("VodoTargetPlayerId", vodoTargetPlayerId);
    }

    private void readFromSyncNBT(NBTTagCompound tag) {
        tank.readFromNBT(tag);
        inventory.deserializeNBT(tag.getCompoundTag("Inventory"));
        int[] ids = tag.getIntArray("Victims");
        activeVictims.clear();
        for (int id : ids) activeVictims.add(id);
        if (tag.hasKey("TransformProgress")) {
            transformProgress = tag.getInteger("TransformProgress");
        }
        vodoVictimId = tag.hasKey("VodoVictimId") ? tag.getInteger("VodoVictimId") : -1;
        vodoTargetPlayerId = tag.hasKey("VodoTargetPlayerId") ? tag.getInteger("VodoTargetPlayerId") : -1;
    }

    private void syncToTrackingClients() {
        if (world == null || world.isRemote) return;
        SPacketUpdateTileEntity packet = getUpdatePacket();
        if (packet == null) return;
        WorldServer ws = (WorldServer) world;
        PlayerChunkMapEntry entry = ws.getPlayerChunkMap().getEntry(pos.getX() >> 4, pos.getZ() >> 4);
        if (entry != null) {
            for (EntityPlayerMP player : entry.getWatchingPlayers()) {
                player.connection.sendPacket(packet);
            }
        }
    }
}
