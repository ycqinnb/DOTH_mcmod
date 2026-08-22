package yc.ycqin.doth.common.entity;

import electroblob.wizardry.Wizardry;
import electroblob.wizardry.client.renderer.entity.RenderMagicArrow;
import electroblob.wizardry.entity.projectile.EntityIceShard;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.DOTHMod;
import yc.ycqin.doth.client.render.RenderAltarController;
import yc.ycqin.doth.client.render.RenderCushion;
import yc.ycqin.doth.client.render.RenderIceMagicPro;
import yc.ycqin.doth.client.render.RenderLatchDOTH;
import yc.ycqin.doth.client.render.RenderWormProjectile;
import yc.ycqin.doth.common.entity.EntityLatchDOTH;
import yc.ycqin.doth.client.render.block.CosmicBlockTESR;
import yc.ycqin.doth.common.block.TileEntityCosmic;
import yc.ycqin.doth.common.entity.tileEntity.TileEntityAltarController;

@Mod.EventBusSubscriber(modid = DOTHMod.MODID)
public class EntityRegister {
    @SubscribeEvent
    public static void registerEntities(RegistryEvent.Register<EntityEntry> event) {
        event.getRegistry().register(EntityEntryBuilder.create()
                .entity(EntityWormProjectile.class)
                .id(new ResourceLocation(DOTHMod.MODID, "worm_projectile"), 0)
                .name(DOTHMod.MODID + ".worm_projectile")
                .tracker(64, 10, true)
                .build());
        event.getRegistry().register(EntityEntryBuilder.create()
                .entity(EntityIceShardOP.class)
                .id(new ResourceLocation(DOTHMod.MODID,"ice_shard_op"),1)
                .name(DOTHMod.MODID+".ice_shard_op")
                .tracker(64,10,true)
                .build());
        event.getRegistry().register(EntityEntryBuilder.create()
                .entity(EntityCushion.class)
                .id(new ResourceLocation(DOTHMod.MODID, "cushion"), 4)
                .name(DOTHMod.MODID + ".cushion")
                .tracker(64, 3, true)
                .build());
        event.getRegistry().register(EntityEntryBuilder.create()
                .entity(EntityLatchDOTH.class)
                .id(new ResourceLocation(DOTHMod.MODID, "latch"), 7)
                .name(DOTHMod.MODID + ".latch")
                .tracker(128, 5, true)
                .build());

    }

    @SideOnly(Side.CLIENT)
    public static void registerRenderers() {
        RenderingRegistry.registerEntityRenderingHandler(EntityWormProjectile.class, RenderWormProjectile::new);

        RenderAltarController renderAltarController = new RenderAltarController();

        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityAltarController.class, renderAltarController);
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityCosmic.class, new CosmicBlockTESR());

        RenderingRegistry.registerEntityRenderingHandler(EntityIceShardOP.class, manager -> new RenderMagicArrow(manager,
                new ResourceLocation(Wizardry.MODID, "textures/entity/ice_shard.png"), false, 8.0, 2.0, 16, 5, false));

        RenderingRegistry.registerEntityRenderingHandler(EntityIceMagicPro.class, RenderIceMagicPro::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityCushion.class, RenderCushion::new);
        RenderingRegistry.registerEntityRenderingHandler(EntityLatchDOTH.class, RenderLatchDOTH::new);
    }


    public static void registerTileEntities() {
        GameRegistry.registerTileEntity(TileEntityAltarController.class, new ResourceLocation(DOTHMod.MODID, "altar_controller"));
        GameRegistry.registerTileEntity(TileEntityCosmic.class, new ResourceLocation(DOTHMod.MODID, "cosmic_block"));
        EntityRegistry.registerModEntity(
                new ResourceLocation("doth", "ice_magic_circle"),
                EntityIceMagicCircle.class,
                "ice_magic_circle",
                2, // 实体ID
                DOTHMod.instance,
                64,
                10,
                true
        );
        EntityRegistry.registerModEntity(
                new ResourceLocation("doth", "ice_magic_pro"),
                EntityIceMagicPro.class,
                "ice_magic_pro",
                3, // 自增ID
                DOTHMod.instance,
                64, // 跟踪范围
                10, // 更新频率
                true
        );
    }
}
