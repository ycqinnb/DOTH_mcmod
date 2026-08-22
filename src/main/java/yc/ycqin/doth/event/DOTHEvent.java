package yc.ycqin.doth.event;

import com.dhanantry.scapeandrunparasites.SRPMain;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.network.SRPPacketParticle;
import electroblob.wizardry.spell.Spell;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.TextComponentString;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import yc.ycqin.doth.IPlayerModelParts;
import yc.ycqin.doth.IPlayerShadow;
import yc.ycqin.doth.common.Iplayer.IPlayerPuller;
import yc.ycqin.doth.common.Iplayer.IRideableParasite;
import yc.ycqin.doth.common.capability.CapabilityShadow;
import yc.ycqin.doth.common.entity.EntityLatchDOTH;
import yc.ycqin.doth.common.item.ItemReg;
import yc.ycqin.doth.common.skill.NeuroLinkSkill;
import yc.ycqin.doth.common.skill.SkillDragonSlash;
import yc.ycqin.doth.common.spell.SpellIceMagicPro;
import yc.ycqin.doth.common.spell.iceMagicOne;
import yc.ycqin.doth.network.CPacketMountRequest;
import yc.ycqin.doth.network.NetworkHandler;
import yc.ycqin.doth.network.SPacketSyncShadow;
import yc.ycqin.doth.server.PlayerFlamManager;

import static yc.ycqin.doth.core.ProtectHelper.hasItemInInventory;

public class DOTHEvent {
    @SubscribeEvent
    public void register(RegistryEvent.Register<Spell> event) {
        event.getRegistry().register(new iceMagicOne());
        event.getRegistry().register(new SpellIceMagicPro());
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        EntityPlayer player = event.player;
        NeuroLinkSkill.onPlayerTick(player);
        if (player.world.isRemote) return;
        IPlayerPuller puller = player.getCapability(CapabilityHandler.PLAYER_PULLER, null);
        if (puller != null) {
            puller.tick();
        }
    }

    @SubscribeEvent
    public void onEntityInteract(PlayerInteractEvent.EntityInteractSpecific event) {
        // srpc 兼容模式：禁用右键骑乘寄生虫（兼容寄生蜂等修改 SRP 的 mod）
        if (yc.ycqin.doth.config.SRPCompatConfig.enabled) return;
        EntityPlayer player = event.getEntityPlayer();
        // 客户端发送请求包给服务端
        if (!player.world.isRemote) return;
        if (!(event.getTarget() instanceof IRideableParasite)) return;
        IPlayerModelParts parts = player.getCapability(CapabilityHandler.PLAYER_MODEL_PARTS, null);
        if (parts == null || !parts.useMonsterParts()) return;
        if (player.isSneaking()) return;

        NetworkHandler.INSTANCE.sendToServer(new CPacketMountRequest(
                event.getTarget().getEntityId(),
                !player.isRiding() // true=骑乘, false=下马
        ));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        EntityPlayer player = event.getEntityPlayer();

        // 必须蹲下且目标实体是寄生虫
        if (player.isSneaking() && event.getTarget() instanceof EntityParasiteBase && !(event.getTarget() instanceof EntityLatchDOTH) && player.getHeldItemMainhand().isEmpty()) {
            EntityParasiteBase parasite = (EntityParasiteBase) event.getTarget();
            // 仅在服务端执行，避免双端重复
            if (!parasite.world.isRemote) {
                IPlayerModelParts parts = player.getCapability(CapabilityHandler.PLAYER_MODEL_PARTS, null);
                if (parts != null && parts.useMonsterParts()) {
                    float maxHealth = parasite.getMaxHealth();
                    float healAmount = Math.max(1.0F, maxHealth * 0.1F);
                    // 给玩家恢复生命值
                    player.heal(healAmount);
                    // 附加粒子效果（增强视觉）
                    for (int i = 0; i < 10; i++) {
                        double dx = parasite.world.rand.nextGaussian() * 0.5;
                        double dy = parasite.world.rand.nextGaussian() * 0.5;
                        double dz = parasite.world.rand.nextGaussian() * 0.5;
                        parasite.world.spawnParticle(EnumParticleTypes.EXPLOSION_LARGE,
                                parasite.posX + dx, parasite.posY + parasite.height / 2 + dy, parasite.posZ + dz,
                                0, 0, 0);
                        SRPMain.network.sendToAll(new SRPPacketParticle(parasite.posX + dx, parasite.posY + dy, parasite.posZ + dz, parasite.width, parasite.height, (byte)1));
                    }

                    parasite.setDead();
                    event.setCanceled(true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        PlayerFlamManager.removeAllForPlayer(event.player);
    }
    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        PlayerFlamManager.removeAllForPlayer(event.player);
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity() instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) event.getEntity();
            if (hasItemInInventory(player, ItemReg.BLUE_CREEPER_SWORD)){
                event.setAmount(0);
            }
            IPlayerShadow shadow = player.getCapability(CapabilityShadow.PLAYER_SHADOW, null);
            if (shadow != null && shadow.isShadowActive()) {
                shadow.setShadowDamageR(0.6F);
                if (!player.world.isRemote) {
                    SPacketSyncShadow packet = new SPacketSyncShadow(player.getEntityId(), shadow.isShadowActive(), shadow.getShadowDamageR(),shadow.getShadowType());
                    for (EntityPlayerMP other : player.getServer().getEntityWorld().getPlayers(EntityPlayerMP.class, p -> true)) {
                        NetworkHandler.INSTANCE.sendTo(packet, other);
                    }

                }
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onLivingDeath(LivingDeathEvent event){
        Entity entity = event.getEntity();
        if (entity instanceof EntityPlayer){
            EntityPlayer player = (EntityPlayer) entity;
            if (hasItemInInventory(player, ItemReg.BLUE_CREEPER_SWORD)){
                player.isDead = false;
                event.setCanceled(true);
            }
            IPlayerShadow shadow = player.getCapability(CapabilityShadow.PLAYER_SHADOW, null);
            if (shadow != null && shadow.isShadowActive()) {
                player.isDead = false;
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public void onLivingDamageEvent(LivingDamageEvent event){
        Entity entity = event.getEntity();
        if (entity instanceof EntityPlayer){
            if (hasItemInInventory((EntityPlayer) entity, ItemReg.BLUE_CREEPER_SWORD)){
                event.setAmount(0);
            }
        }
    }
}
