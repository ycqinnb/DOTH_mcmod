package yc.ycqin.doth.common.entity.tileEntity;

import com.dhanantry.scapeandrunparasites.SRPMain;
import com.dhanantry.scapeandrunparasites.client.particle.ParticleSpawner;
import com.dhanantry.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.network.SRPPacketParticle;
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
import yc.ycqin.doth.common.skill.KirinSkillHelper;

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

        private static Fluid getBloodFluid() {
            return FluidRegistry.getFluid("blood");
        }
        public ItemStack getCurrentItem() {
                return inventory.getStackInSlot(0);
        }
    public Set<Integer> getActiveVictims() {
        return activeVictims;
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
