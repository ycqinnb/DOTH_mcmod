package yc.ycqin.doth.common.entity;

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
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import yc.ycqin.doth.DOTHMod;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * 寄染索玩家能力注册器
 * 通过 CapabilityHandler 统一驱动 attach / clone，自身不独立注册事件总线
 */
public class LatchCapabilityHandler {

    @CapabilityInject(ILatchParasitePlayer.class)
    public static final Capability<ILatchParasitePlayer> LATCH_PLAYER = null;

    public static void register() {
        CapabilityManager.INSTANCE.register(ILatchParasitePlayer.class,
                new Capability.IStorage<ILatchParasitePlayer>() {
                    @Nullable
                    @Override
                    public NBTBase writeNBT(Capability<ILatchParasitePlayer> capability,
                                            ILatchParasitePlayer instance, EnumFacing side) {
                        return ((LatchParasitePlayer) instance).serializeNBT();
                    }

                    @Override
                    public void readNBT(Capability<ILatchParasitePlayer> capability,
                                        ILatchParasitePlayer instance, EnumFacing side, NBTBase nbt) {
                        ((LatchParasitePlayer) instance).deserializeNBT((NBTTagCompound) nbt);
                    }
                },
                () -> new LatchParasitePlayer(null));
    }

    @SubscribeEvent
    public static void attachCapability(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getObject();
            event.addCapability(
                    new ResourceLocation(DOTHMod.MODID, "latch_player"),
                    new LatchProvider(player)
            );
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        ILatchParasitePlayer old = event.getOriginal().getCapability(LATCH_PLAYER, null);
        ILatchParasitePlayer newInst = event.getEntityPlayer().getCapability(LATCH_PLAYER, null);
        if (old instanceof LatchParasitePlayer && newInst instanceof LatchParasitePlayer) {
            NBTTagCompound nbt = ((LatchParasitePlayer) old).serializeNBT();
            ((LatchParasitePlayer) newInst).deserializeNBT(nbt);
            // 恢复储存的寄生虫
            if (((LatchParasitePlayer) old).getStoredNBT() != null) {
                ((LatchParasitePlayer) newInst).setStoredNBT(
                        ((LatchParasitePlayer) old).getStoredNBT().copy());
            }
        }
    }

    /**
     * 获取玩家的 latch 能力
     */
    @Nullable
    public static ILatchParasitePlayer get(EntityPlayer player) {
        if (player == null) return null;
        return player.getCapability(LATCH_PLAYER, null);
    }

    private static class LatchProvider implements ICapabilityProvider, INBTSerializable<NBTTagCompound> {
        private final LatchParasitePlayer instance;

        LatchProvider(EntityPlayer player) {
            this.instance = new LatchParasitePlayer(player);
        }

        @Override
        public boolean hasCapability(@Nonnull Capability<?> capability, @Nullable EnumFacing facing) {
            return capability == LATCH_PLAYER;
        }

        @Nullable
        @Override
        public <T> T getCapability(@Nonnull Capability<T> capability, @Nullable EnumFacing facing) {
            return capability == LATCH_PLAYER ? LATCH_PLAYER.cast(instance) : null;
        }

        @Override
        public NBTTagCompound serializeNBT() {
            return instance.serializeNBT();
        }

        @Override
        public void deserializeNBT(NBTTagCompound nbt) {
            instance.deserializeNBT(nbt);
        }
    }
}
