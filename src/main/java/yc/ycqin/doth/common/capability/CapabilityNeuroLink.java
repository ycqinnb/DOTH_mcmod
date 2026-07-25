package yc.ycqin.doth.common.capability;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import yc.ycqin.doth.common.Iplayer.IPlayerNeuroLink;

import java.util.ArrayList;
import java.util.List;

public class CapabilityNeuroLink {
    @CapabilityInject(IPlayerNeuroLink.class)
    public static final Capability<IPlayerNeuroLink> PLAYER_NEURO_LINK = null;
    public static final ResourceLocation ID = new ResourceLocation("doth", "player_neuro_link");

    public static void register() {
        MinecraftForge.EVENT_BUS.register(CapabilityNeuroLink.class);
        CapabilityManager.INSTANCE.register(IPlayerNeuroLink.class, new Capability.IStorage<IPlayerNeuroLink>() {
            @Override
            public NBTBase writeNBT(Capability<IPlayerNeuroLink> capability, IPlayerNeuroLink instance, EnumFacing side) {
                NBTTagCompound nbt = new NBTTagCompound();
                nbt.setBoolean("Channeling", instance.isChanneling());
                nbt.setInteger("ChannelTicks", instance.getChannelTicks());
                nbt.setInteger("Cooldown", instance.getCooldown());
                // 存储目标 ID 列表
                List<Integer> targets = instance.getTargets();
                int[] array = targets.stream().mapToInt(i -> i).toArray();
                nbt.setIntArray("Targets", array);
                return nbt;
            }

            @Override
            public void readNBT(Capability<IPlayerNeuroLink> capability, IPlayerNeuroLink instance, EnumFacing side, NBTBase nbt) {
                NBTTagCompound tag = (NBTTagCompound) nbt;
                instance.setChanneling(tag.getBoolean("Channeling"));
                instance.setChannelTicks(tag.getInteger("ChannelTicks"));
                instance.setCooldown(tag.getInteger("Cooldown"));
                int[] array = tag.getIntArray("Targets");
                List<Integer> targets = new ArrayList<>();
                for (int id : array) targets.add(id);
                instance.setTargets(targets);
            }
        }, PlayerNeuroLink::new);
    }

    @SubscribeEvent
    public static void attachCapability(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof EntityPlayer) {
            event.addCapability(ID, new Provider());
        }
    }

    public static class Provider implements ICapabilityProvider, INBTSerializable<NBTTagCompound> {
        private final IPlayerNeuroLink instance = new PlayerNeuroLink();

        @Override
        public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
            return capability == PLAYER_NEURO_LINK;
        }

        @Override
        public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
            return capability == PLAYER_NEURO_LINK ? PLAYER_NEURO_LINK.cast(instance) : null;
        }

        @Override
        public NBTTagCompound serializeNBT() {
            NBTTagCompound nbt = new NBTTagCompound();
            nbt.setBoolean("Channeling", instance.isChanneling());
            nbt.setInteger("ChannelTicks", instance.getChannelTicks());
            nbt.setInteger("Cooldown", instance.getCooldown());
            int[] array = instance.getTargets().stream().mapToInt(i -> i).toArray();
            nbt.setIntArray("Targets", array);
            return nbt;
        }

        @Override
        public void deserializeNBT(NBTTagCompound nbt) {
            instance.setChanneling(nbt.getBoolean("Channeling"));
            instance.setChannelTicks(nbt.getInteger("ChannelTicks"));
            instance.setCooldown(nbt.getInteger("Cooldown"));
            int[] array = nbt.getIntArray("Targets");
            List<Integer> targets = new ArrayList<>();
            for (int id : array) targets.add(id);
            instance.setTargets(targets);
        }
    }
}
