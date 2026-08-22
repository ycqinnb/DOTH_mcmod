package yc.ycqin.doth.common.entity;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

import javax.annotation.Nullable;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * XP/击杀工具类，移植自 srpcotesia 的 XPManager
 * 仅包含 EntityLatch 需要的方法
 */
public class LatchXPHelper {

    private static final Method getXP = ObfuscationReflectionHelper.findMethod(
            EntityLiving.class, "func_70693_a", int.class, EntityPlayer.class);
    private static final Field attackingPlayer = ObfuscationReflectionHelper.findField(
            EntityLivingBase.class, "field_70717_bb");
    private static final Field recentlyHit = ObfuscationReflectionHelper.findField(
            EntityLivingBase.class, "field_70718_bc");

    @Nullable
    public static EntityPlayer getAttackingPlayer(EntityLivingBase living) {
        try {
            return (EntityPlayer) attackingPlayer.get(living);
        } catch (IllegalAccessException e) {
            return null;
        }
    }

    public static void setAttackingPlayer(EntityLivingBase living, EntityPlayer player) {
        try {
            attackingPlayer.set(living, player);
            recentlyHit.set(living, 100);
        } catch (IllegalAccessException e) {
            // ignore
        }
    }
}
