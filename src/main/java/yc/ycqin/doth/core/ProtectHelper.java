package yc.ycqin.doth.core;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.datasync.DataParameter;
import yc.ycqin.doth.IPlayerShadow;
import yc.ycqin.doth.common.capability.CapabilityShadow;
import yc.ycqin.doth.common.entity.EntityLatchDOTH;
import yc.ycqin.doth.common.item.BlueCreeperSword;
import yc.ycqin.doth.common.item.ItemReg;

import java.lang.reflect.Field;

public class ProtectHelper {

    public static float getHealth(EntityLivingBase self) {
        float current = getRealHealth(self);
        NBTTagCompound data = self.getEntityData();
        if (!(self instanceof EntityPlayer)){
            return current;
        }

        EntityPlayer player = (EntityPlayer) self;
        IPlayerShadow shadow = player.getCapability(CapabilityShadow.PLAYER_SHADOW, null);
        if (shadow != null){
            if (shadow.isShadowActive()){
                player.setHealth(20);
                player.isDead = false;
                return 20;
            }
        }
        if (hasItemInInventory(player, ItemReg.BLUE_CREEPER_SWORD)){
            return 20;
        }
        return current;
    }

    // 通过反射获取实时的真实生命值
    private static float getRealHealth(EntityLivingBase self) {
        try {
            // 映射字段 "HEALTH" (MCP name) 或 "field_184632_c" (SRG)
            Field field = EntityLivingBase.class.getDeclaredField("field_184632_c");
            if (field == null) {
                field = EntityLivingBase.class.getDeclaredField("HEALTH");
            }
            field.setAccessible(true);
            DataParameter<Float> key = (DataParameter<Float>) field.get(null);
            return self.getDataManager().get(key);
        } catch (Exception e) {
            // 降级方案：直接调用 getHealth（可能触发递归，但递归风险低，因为我们已经重写了 getHealth）
            return self.getHealth();
        }
    }

    public static void setDead(EntityPlayer player) {
        IPlayerShadow shadow = player.getCapability(CapabilityShadow.PLAYER_SHADOW, null);
        if (shadow != null){
            if (shadow.isShadowActive()){
                player.setHealth(20);
                return;
            }
        }

        if (hasItemInInventory(player, ItemReg.BLUE_CREEPER_SWORD)){
            player.isDead = false;
            player.setHealth(20);
            return;
        }

        player.isDead = true;
        player.inventoryContainer.onContainerClosed(player);
        if (player.openContainer != null) {
            player.openContainer.onContainerClosed(player);
        }
    }

    public static boolean hasItemInInventory(EntityPlayer player, Item item) {
        // 遍历主物品栏（36格）
        for (ItemStack stack : player.inventory.mainInventory) {
            if (!stack.isEmpty() && stack.getItem() == item) {
                return true;
            }
        }
        return false;
    }
}