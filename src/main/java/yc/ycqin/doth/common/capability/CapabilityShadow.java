package yc.ycqin.doth.common.capability;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import yc.ycqin.doth.IPlayerShadow;

public class CapabilityShadow {
    @CapabilityInject(IPlayerShadow.class)
    public static final Capability<IPlayerShadow> PLAYER_SHADOW = null;
    public static final ResourceLocation ID = new ResourceLocation("doth", "player_shadow");

    public static void register() {
        CapabilityManager.INSTANCE.register(IPlayerShadow.class, new Capability.IStorage<IPlayerShadow>() {
            @Override
            public NBTBase writeNBT(Capability<IPlayerShadow> capability, IPlayerShadow instance, EnumFacing side) {
                NBTTagCompound nbt = new NBTTagCompound();
                nbt.setBoolean("Active", instance.isShadowActive());
                nbt.setFloat("DamageR", instance.getShadowDamageR());
                nbt.setInteger("type", instance.getShadowType());
                return nbt;
            }
            @Override
            public void readNBT(Capability<IPlayerShadow> capability, IPlayerShadow instance, EnumFacing side, NBTBase nbt) {
                NBTTagCompound tag = (NBTTagCompound) nbt;
                instance.setShadowActive(tag.getBoolean("Active"));
                instance.setShadowDamageR(tag.getFloat("DamageR"));
                instance.setShadowType(tag.getInteger("type"));
            }
        }, PlayerShadow::new);
    }

    @SubscribeEvent
    public static void attachCapability(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof EntityPlayer) {
            event.addCapability(ID, new Provider());
        }
    }

    public static class Provider implements ICapabilityProvider, INBTSerializable<NBTTagCompound> {
        private final IPlayerShadow instance = new PlayerShadow();

        @Override
        public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
            return capability == PLAYER_SHADOW;
        }

        @Override
        public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
            return capability == PLAYER_SHADOW ? PLAYER_SHADOW.cast(instance) : null;
        }

        @Override
        public NBTTagCompound serializeNBT() {
            NBTTagCompound nbt = new NBTTagCompound();
            nbt.setBoolean("Active", instance.isShadowActive());
            nbt.setFloat("DamageR", instance.getShadowDamageR());
            nbt.setInteger("type", instance.getShadowType());
            return nbt;
        }

        @Override
        public void deserializeNBT(NBTTagCompound nbt) {
            instance.setShadowActive(nbt.getBoolean("Active"));
            instance.setShadowDamageR(nbt.getFloat("DamageR"));
            instance.setShadowType(nbt.getInteger("type"));
        }
    }
}
