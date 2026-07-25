package yc.ycqin.doth.common.MoBend;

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

public class CapabilityPose {

    @CapabilityInject(IPoseCapability.class)
    public static final Capability<IPoseCapability> POSE_CAP = null;

    public static final ResourceLocation ID = new ResourceLocation("doth", "player_pose");

    public static void register() {
        CapabilityManager.INSTANCE.register(
                IPoseCapability.class,
                new Capability.IStorage<IPoseCapability>() {
                    @Override
                    public NBTBase writeNBT(Capability<IPoseCapability> capability, IPoseCapability instance, EnumFacing side) {
                        NBTTagCompound nbt = new NBTTagCompound();
                        nbt.setInteger("PoseId", instance.getPoseId());
                        return nbt;
                    }

                    @Override
                    public void readNBT(Capability<IPoseCapability> capability, IPoseCapability instance, EnumFacing side, NBTBase nbt) {
                        NBTTagCompound tag = (NBTTagCompound) nbt;
                        instance.setPoseId(tag.getInteger("PoseId"));
                    }
                },
                PoseCapability::new   // 默认实现
        );
    }

    @SubscribeEvent
    public static void attachCapability(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof EntityPlayer) {
            event.addCapability(ID, new Provider());
        }
    }

    // ---------- Capability 接口 ----------
    public interface IPoseCapability {
        int getPoseId();
        void setPoseId(int id);
    }

    // ---------- 默认实现 ----------
    public static class PoseCapability implements IPoseCapability {
        private int poseId = 0; // 0 = 无姿势

        @Override
        public int getPoseId() {
            return poseId;
        }

        @Override
        public void setPoseId(int id) {
            this.poseId = id;
        }
    }

    // ---------- Provider ----------
    public static class Provider implements ICapabilityProvider, INBTSerializable<NBTTagCompound> {
        private final PoseCapability instance = new PoseCapability();

        @Override
        public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
            return capability == POSE_CAP;
        }

        @Override
        public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
            return capability == POSE_CAP ? POSE_CAP.cast(instance) : null;
        }

        @Override
        public NBTTagCompound serializeNBT() {
            NBTTagCompound nbt = new NBTTagCompound();
            nbt.setInteger("PoseId", instance.getPoseId());
            return nbt;
        }

        @Override
        public void deserializeNBT(NBTTagCompound nbt) {
            instance.setPoseId(nbt.getInteger("PoseId"));
        }
    }
}