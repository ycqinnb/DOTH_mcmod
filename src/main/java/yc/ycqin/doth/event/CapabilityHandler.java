package yc.ycqin.doth.event;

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
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import yc.ycqin.doth.DOTHMod;
import yc.ycqin.doth.IPlayerModelParts;
import yc.ycqin.doth.client.render.PlayerModelParts;
import yc.ycqin.doth.common.Iplayer.IPlayerPuller;
import yc.ycqin.doth.common.MoBend.CapabilityPose;
import yc.ycqin.doth.common.capability.CapabilityNeuroLink;
import yc.ycqin.doth.common.capability.CapabilityShadow;
import yc.ycqin.doth.common.capability.PlayerPuller;
import yc.ycqin.doth.common.entity.LatchCapabilityHandler;

@Mod.EventBusSubscriber(modid = DOTHMod.MODID)
public class CapabilityHandler {
    @CapabilityInject(IPlayerModelParts.class)
    public static final Capability<IPlayerModelParts> PLAYER_MODEL_PARTS = null;

    @CapabilityInject(IPlayerPuller.class)
    public static final Capability<IPlayerPuller> PLAYER_PULLER = null;

    public static void register() {
        CapabilityNeuroLink.register();
        CapabilityPose.register();
        CapabilityManager.INSTANCE.register(IPlayerModelParts.class,
                new Capability.IStorage<IPlayerModelParts>() {
                    @Override
                    public NBTBase writeNBT(Capability<IPlayerModelParts> capability, IPlayerModelParts instance, EnumFacing side) {
                        NBTTagCompound nbt = new NBTTagCompound();
                        nbt.setBoolean("UseMonsterParts", instance.useMonsterParts());
                        nbt.setInteger("TextureVariant", instance.getTextureVariant());
                        return nbt;
                    }
                    @Override
                    public void readNBT(Capability<IPlayerModelParts> capability, IPlayerModelParts instance, EnumFacing side, NBTBase nbt) {
                        instance.setUseMonsterParts(((NBTTagCompound)nbt).getBoolean("UseMonsterParts"));
                        instance.setTextureVariant(((NBTTagCompound)nbt).getInteger("TextureVariant"));
                    }
                },
                () -> new PlayerModelParts() // 默认实例工厂
        );
        CapabilityManager.INSTANCE.register(IPlayerPuller.class, new Capability.IStorage<IPlayerPuller>() {
            @Override public NBTBase writeNBT(Capability<IPlayerPuller> capability, IPlayerPuller instance, EnumFacing side) {
                return new NBTTagCompound(); // 不必持久化
            }
            @Override public void readNBT(Capability<IPlayerPuller> capability, IPlayerPuller instance, EnumFacing side, NBTBase nbt) {}
        }, () -> new PlayerPuller(null)); // 需要玩家引用，后续 attach 时会注入
}

    // 附加到玩家实体
    public static void attachCapability(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof EntityPlayer) {
            event.addCapability(new ResourceLocation(DOTHMod.MODID, "model_parts"), new Provider());
        }
    }

    public static class Provider implements ICapabilityProvider {
        private final IPlayerModelParts instance = new PlayerModelParts();
        @Override
        public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
            return capability == PLAYER_MODEL_PARTS;
        }
        @Override
        public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
            return capability == PLAYER_MODEL_PARTS ? PLAYER_MODEL_PARTS.cast(instance) : null;
        }
    }

    // 玩家克隆（死后复活）时保留状态
    public static void clonePlayer(PlayerEvent.Clone event) {
        IPlayerModelParts old = event.getOriginal().getCapability(PLAYER_MODEL_PARTS, null);
        IPlayerModelParts new_ = event.getEntityPlayer().getCapability(PLAYER_MODEL_PARTS, null);
        if (old != null && new_ != null) {
            new_.setUseMonsterParts(old.useMonsterParts());
        }
    }
    @SubscribeEvent
    public static void attachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        attachCapability(event);
    }

    @SubscribeEvent
    public static void playerClone(PlayerEvent.Clone event) {
        clonePlayer(event);
    }
    @SubscribeEvent
    public static void attachPlayerPuller(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof EntityPlayer) {
            event.addCapability(new ResourceLocation(DOTHMod.MODID, "player_puller"), new ICapabilityProvider() {
                private final IPlayerPuller instance = new PlayerPuller((EntityPlayer) event.getObject());
                @Override public boolean hasCapability(Capability<?> cap, EnumFacing side) { return cap == PLAYER_PULLER; }
                @Override public <T> T getCapability(Capability<T> cap, EnumFacing side) {
                    return cap == PLAYER_PULLER ? PLAYER_PULLER.cast(instance) : null;
                }
            });
        }
    }


    @SubscribeEvent
    public static void attachShadowCapabilities(AttachCapabilitiesEvent<Entity> event) {
        CapabilityShadow.attachCapability(event);
        CapabilityPose.attachCapability(event);
        LatchCapabilityHandler.attachCapability(event);
    }

    @SubscribeEvent
    public static void onLatchPlayerClone(PlayerEvent.Clone event) {
        LatchCapabilityHandler.onPlayerClone(event);
    }
}