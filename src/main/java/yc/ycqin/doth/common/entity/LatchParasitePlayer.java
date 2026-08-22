package yc.ycqin.doth.common.entity;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import yc.ycqin.doth.IPlayerModelParts;
import yc.ycqin.doth.event.CapabilityHandler;

import javax.annotation.Nullable;

/**
 * 寄染索玩家能力的默认实现
 */
public class LatchParasitePlayer implements ILatchParasitePlayer, INBTSerializable<NBTTagCompound> {

    public final EntityPlayer player;
    private EntityLatchDOTH latch;
    private NBTTagCompound storedNBT;
    private boolean isHiding;
    private int hideCooldown;
    private int jawOpenAnimTime;

    public LatchParasitePlayer(EntityPlayer player) {
        this.player = player;
    }

    @Override
    @Nullable
    public EntityLatchDOTH getLatch() {
        return latch;
    }

    @Override
    public void setLatch(@Nullable EntityLatchDOTH latch) {
        this.latch = latch;
    }

    @Override
    public boolean isParasite() {
        IPlayerModelParts parts = player.getCapability(CapabilityHandler.PLAYER_MODEL_PARTS, null);
        return parts != null && parts.useMonsterParts();
    }

    @Override
    public int getBloom() {
        // 简化：感染 = bloom 1
        return isParasite() ? 1 : 0;
    }

    @Override
    public boolean hasActiveOrb() {
        return false;
    }

    @Override
    public boolean isHiding() {
        return isHiding;
    }

    @Override
    public void setIsHiding(boolean hiding) {
        this.isHiding = hiding;
    }

    @Override
    public boolean isHideBarred() {
        return false;
    }

    @Override
    public int getHideCooldown() {
        return hideCooldown;
    }

    @Override
    public void setHideCooldown(int ticks) {
        this.hideCooldown = Math.max(hideCooldown, ticks);
    }

    @Override
    public boolean hasStored() {
        return storedNBT != null;
    }

    @Override
    @Nullable
    public EntityParasiteBase getStoredParasite(World world) {
        if (storedNBT == null) {
            System.out.println("[DOTH DEBUG] getStoredParasite: storedNBT is null");
            return null;
        }
        System.out.println("[DOTH DEBUG] getStoredParasite: storedNBT has keys: " + storedNBT.getKeySet());
        if (storedNBT.hasKey("id")) {
            System.out.println("[DOTH DEBUG] getStoredParasite: entity id = " + storedNBT.getString("id"));
        }
        Entity entity = EntityList.createEntityFromNBT(storedNBT, world);
        System.out.println("[DOTH DEBUG] getStoredParasite: created entity = " + entity);
        if (entity instanceof EntityParasiteBase) {
            return (EntityParasiteBase) entity;
        }
        System.out.println("[DOTH DEBUG] getStoredParasite: entity is NOT EntityParasiteBase, class=" + (entity != null ? entity.getClass().getName() : "null"));
        return null;
    }

    @Override
    public void setStoredParasite(@Nullable EntityParasiteBase parasite) {
        if (parasite == null) {
            this.storedNBT = null;
        } else {
            NBTTagCompound nbt = new NBTTagCompound();
            this.storedNBT = parasite.writeToNBT(nbt);
            // SRP 寄生虫实体的 writeToNBT 可能不写 "id" 标签（getKey 返回 null），
            // 导致 EntityList.createEntityFromNBT 无法还原实体，手动补齐
            if (!this.storedNBT.hasKey("id")) {
                ResourceLocation key = EntityList.getKey(parasite);
                if (key != null) {
                    this.storedNBT.setString("id", key.toString());
                } else {
                    // 兜底：遍历 ForgeRegistries.ENTITIES 按类名反查
                    for (EntityEntry entry : ForgeRegistries.ENTITIES) {
                        if (entry.getEntityClass() == parasite.getClass()) {
                            this.storedNBT.setString("id", entry.getRegistryName().toString());
                            break;
                        }
                    }
                }
            }
        }
    }

    @Override
    @Nullable
    public NBTTagCompound getStoredNBT() {
        return storedNBT;
    }

    @Override
    public void setStoredNBT(@Nullable NBTTagCompound nbt) {
        this.storedNBT = nbt;
    }

    @Override
    public void setJawOpenAnimTime(int ticks) {
        this.jawOpenAnimTime = ticks;
    }

    @Override
    public int getBiomass() {
        return 0;
    }

    /** 每 tick 调用，处理冷却等 */
    public void tick() {
        if (hideCooldown > 0) hideCooldown--;
        if (jawOpenAnimTime > 0) jawOpenAnimTime--;
    }

    @Override
    public NBTTagCompound serializeNBT() {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setBoolean("isHiding", isHiding);
        nbt.setInteger("hideCooldown", hideCooldown);
        if (storedNBT != null) {
            nbt.setTag("stored", storedNBT);
        }
        return nbt;
    }

    @Override
    public void deserializeNBT(NBTTagCompound nbt) {
        isHiding = nbt.getBoolean("isHiding");
        hideCooldown = nbt.getInteger("hideCooldown");
        if (nbt.hasKey("stored")) {
            storedNBT = nbt.getCompoundTag("stored");
        } else {
            storedNBT = null;
        }
    }
}
