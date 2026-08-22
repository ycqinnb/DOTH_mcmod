package yc.ycqin.doth.common.entity;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * 寄染索玩家能力接口
 * 存储 latch 引用、储存的寄生虫等信息
 */
public interface ILatchParasitePlayer {

    /** 获取当前活跃的寄染索实体 */
    @Nullable EntityLatchDOTH getLatch();

    /** 设置当前活跃的寄染索实体 */
    void setLatch(@Nullable EntityLatchDOTH latch);

    /** 是否处于寄生虫状态 */
    boolean isParasite();

    /** 获取 bloom 等级 */
    int getBloom();

    /** 是否有活跃的 orb */
    boolean hasActiveOrb();

    /** 是否处于隐藏状态 */
    boolean isHiding();

    /** 设置隐藏状态 */
    void setIsHiding(boolean hiding);

    /** 隐藏是否被禁止 */
    boolean isHideBarred();

    /** 隐藏冷却 */
    int getHideCooldown();

    /** 设置隐藏冷却 */
    void setHideCooldown(int ticks);

    /** 是否有储存的寄生虫 */
    boolean hasStored();

    /** 获取储存的寄生虫（从 NBT 恢复） */
    @Nullable EntityParasiteBase getStoredParasite(World world);

    /** 设置储存的寄生虫 */
    void setStoredParasite(@Nullable EntityParasiteBase parasite);

    /** 获取储存的寄生虫 NBT */
    @Nullable NBTTagCompound getStoredNBT();

    /** 设置储存的寄生虫 NBT */
    void setStoredNBT(@Nullable NBTTagCompound nbt);

    /** 设置张嘴动画时间 */
    void setJawOpenAnimTime(int ticks);

    /** 获取生化质 */
    int getBiomass();
}
