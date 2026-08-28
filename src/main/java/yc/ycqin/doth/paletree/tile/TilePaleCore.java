package yc.ycqin.doth.paletree.tile;

import java.util.Random;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ITickable;

/**
 * 苍白树心方块实体：客户端每 10 tick 从树顶向树底飘散淡蓝色光点。
 * 树心上方 50 格的冰晶星系特效由 PaleTreeClient 直接渲染（无需登记）。
 */
public class TilePaleCore extends TileEntity implements ITickable {

    private int baseY = -1;
    private long seed = 0;

    /** 巨树长成后由生长逻辑调用，记录树底高度 */
    public void init(int baseY) {
        this.baseY = baseY;
        if (world != null) {
            this.seed = world.rand.nextLong();
        }
        markDirty();
    }

    public int getBaseY() {
        return baseY > 0 ? baseY : (pos != null ? pos.getY() - 100 : 0);
    }

    public long getSeed() {
        return seed;
    }

    @Override
    public void update() {
        if (world == null || pos == null) {
            return;
        }
        if (world.isRemote) {
            if (world.getTotalWorldTime() % 10 == 0) {
                Random r = world.rand;
                int base = getBaseY();
                int top = pos.getY();
                int range = Math.max(top - base, 8);
                for (int i = 0; i < 3; i++) {
                    double py = base + r.nextDouble() * range;
                    double ang = r.nextDouble() * Math.PI * 2.0;
                    double pr = 2.0 + r.nextDouble() * 3.5;
                    double px = pos.getX() + 0.5 + Math.cos(ang) * pr;
                    double pz = pos.getZ() + 0.5 + Math.sin(ang) * pr;
                    // SPELL_MOB_AMBIENT 的 rgb 参数即粒子颜色：淡蓝色
                    world.spawnParticle(EnumParticleTypes.SPELL_MOB_AMBIENT, px, py, pz, 0.55D, 0.78D, 1.0D);
                }
            }
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound compound) {
        super.readFromNBT(compound);
        baseY = compound.getInteger("baseY");
        seed = compound.getLong("seed");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound compound) {
        super.writeToNBT(compound);
        compound.setInteger("baseY", baseY);
        compound.setLong("seed", seed);
        return compound;
    }
}
