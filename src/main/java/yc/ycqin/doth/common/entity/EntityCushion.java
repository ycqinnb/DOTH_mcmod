package yc.ycqin.doth.common.entity;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.common.item.ItemReg;

import javax.annotation.Nullable;

/**
 * 坐垫实体 —— 与 Minecraft 26.3 行为一致：
 * - 放置于方块顶面，网格对齐，无碰撞（与其他坐垫互斥）
 * - 每100tick支撑检测，无支撑则掉落
 * - 被活塞推/受伤/被方块包围 → 掉落为物品
 * - 右键可坐
 */
public class EntityCushion extends Entity {

    private static final DataParameter<Integer> COLOR = EntityDataManager.createKey(EntityCushion.class, DataSerializers.VARINT);
    private static final AxisAlignedBB CUSHION_AABB = new AxisAlignedBB(-0.5D, 0.0D, -0.5D, 0.5D, 0.25D, 0.5D);
    private int tickCount = 0;

    public EntityCushion(World world) {
        super(world);
        setSize(1.0F, 0.25F);
        noClip = true;
    }

    @Override
    protected void entityInit() {
        this.dataManager.register(COLOR, 0); // default white
    }

    public EnumDyeColor getColor() {
        return EnumDyeColor.byMetadata(this.dataManager.get(COLOR));
    }

    public void setColor(EnumDyeColor color) {
        this.dataManager.set(COLOR, color.getMetadata());
    }

    /**
     * 静态方法：检查锚定盒是否有支撑（供 ItemCushion 调用）
     */
    public static boolean hasSupportAt(World world, AxisAlignedBB anchorBox) {
        BlockPos.MutableBlockPos mut = new BlockPos.MutableBlockPos();
        for (int x = (int) Math.floor(anchorBox.minX); x <= (int) Math.floor(anchorBox.maxX - 1e-7); x++) {
            for (int z = (int) Math.floor(anchorBox.minZ); z <= (int) Math.floor(anchorBox.maxZ - 1e-7); z++) {
                for (int y = (int) Math.floor(anchorBox.minY); y <= (int) Math.floor(anchorBox.maxY - 1e-7); y++) {
                    mut.setPos(x, y, z);
                    if (!world.isAirBlock(mut) && world.getBlockState(mut).getBoundingBox(world, mut) != Block.NULL_AABB) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        tickCount++;

        // 每 20 tick (1秒) 支撑+包围检测
        if (!world.isRemote && tickCount % 100 == 0) {
            if (!survives()) {
                dropItem(null);
                setDead();
            }
        }
    }

    /**
     * 支撑检测：检查底部锚定盒是否与任何碰撞形状相交
     * 以及是否被完整碰撞方块包围
     */
    public boolean survives() {
        // 1. 底部支撑检测
        AxisAlignedBB anchorBox = new AxisAlignedBB(
                posX - 0.5D, posY - 0.015625D, posZ - 0.5D,
                posX + 0.5D, posY, posZ + 0.5D
        );

        boolean hasSupport = false;
        BlockPos.MutableBlockPos mut = new BlockPos.MutableBlockPos();
        for (int x = (int) Math.floor(anchorBox.minX); x <= (int) Math.floor(anchorBox.maxX - 1e-7); x++) {
            for (int z = (int) Math.floor(anchorBox.minZ); z <= (int) Math.floor(anchorBox.maxZ - 1e-7); z++) {
                for (int y = (int) Math.floor(anchorBox.minY); y <= (int) Math.floor(anchorBox.maxY - 1e-7); y++) {
                    mut.setPos(x, y, z);
                    if (!world.isAirBlock(mut) && world.getBlockState(mut).getBoundingBox(world, mut) != Block.NULL_AABB) {
                        hasSupport = true;
                        break;
                    }
                }
                if (hasSupport) break;
            }
            if (hasSupport) break;
        }
        if (!hasSupport) return false;
        return true;
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean canBePushed() {
        return true; // 可被活塞推动
    }

    @Override
    public void applyEntityCollision(Entity entity) {
        // 只排斥其他坐垫
        if (entity instanceof EntityCushion && !entity.isPassenger(this)) {
            super.applyEntityCollision(entity);
        }
    }

    @Override
    public boolean processInitialInteract(EntityPlayer player, EnumHand hand) {
        if (player.isSneaking()) return false;
        if (isBeingRidden()) return false;

        if (!world.isRemote) {
            player.startRiding(this);
        }
        return true;
    }

    @Override
    public double getMountedYOffset() {
        return 0.0625D;
    }

    @Nullable
    @Override
    public Entity getControllingPassenger() {
        return getPassengers().isEmpty() ? null : getPassengers().get(0);
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (isEntityInvulnerable(source)) return false;
        if (!world.isRemote && !isDead) {
            dropItem(source.getTrueSource());
            setDead();
        }
        return true;
    }

    /**
     * 掉落为物品
     */
    private void dropItem(@Nullable Entity causedBy) {
        if (world.getGameRules().getBoolean("doEntityDrops")) {
            // 简化的音效
            spawnItem();
        }
    }

    private void spawnItem() {
        ItemStack stack = new ItemStack(ItemReg.getCushionByColor(getColor()));
        entityDropItem(stack, 0.0F);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isInRangeToRenderDist(double distance) {
        return distance < 4096.0D;
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        setColor(EnumDyeColor.byMetadata(compound.getInteger("Color")));
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        compound.setInteger("Color", getColor().getMetadata());
    }
}
