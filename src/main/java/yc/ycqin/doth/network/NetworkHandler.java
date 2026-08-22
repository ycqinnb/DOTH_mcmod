package yc.ycqin.doth.network;

import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import yc.ycqin.doth.DOTHMod;

public class NetworkHandler {
    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(DOTHMod.MODID);
    private static int id = 0;

    public static void registerMessages() {
        INSTANCE.registerMessage(CPacketToggleMonsterParts.Handler.class, CPacketToggleMonsterParts.class, id++, Side.SERVER);
        INSTANCE.registerMessage(SPacketSyncMonsterParts.Handler.class, SPacketSyncMonsterParts.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(CPacketShootWorm.Handler.class, CPacketShootWorm.class, id++, Side.SERVER);
        INSTANCE.registerMessage(CPacketShootAlafhaBall.Handler.class, CPacketShootAlafhaBall.class, id++, Side.SERVER);
        INSTANCE.registerMessage(CPacketShootNade.Handler.class, CPacketShootNade.class, id++, Side.SERVER);
        INSTANCE.registerMessage(CPacketShootSpineball.Handler.class, CPacketShootSpineball.class, id++, Side.SERVER);
        INSTANCE.registerMessage(CPacketShootLenciaBall.Handler.class, CPacketShootLenciaBall.class, id++, Side.SERVER);
        INSTANCE.registerMessage(CPacketShootPullball.Handler.class, CPacketShootPullball.class, id++, Side.SERVER);
        INSTANCE.registerMessage(MessagePullBeam.Handle.class, MessagePullBeam.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(CPacketSpawnOrbVoid.Handler.class, CPacketSpawnOrbVoid.class, id++, Side.SERVER);
        INSTANCE.registerMessage(CPacketShootFlam.Handler.class, CPacketShootFlam.class, id++, Side.SERVER);
        INSTANCE.registerMessage(CPacketToggleShadow.Handler.class, CPacketToggleShadow.class, id++, Side.SERVER);
        INSTANCE.registerMessage(SPacketSyncShadow.Handler.class, SPacketSyncShadow.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(SPacketSyncNeuroLink.Handler.class, SPacketSyncNeuroLink.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(CPacketNeuroLink.Handler.class, CPacketNeuroLink.class, id++, Side.SERVER);
        INSTANCE.registerMessage(CPacketKirinSkill.Handler.class, CPacketKirinSkill.class, id++, Side.SERVER);
        INSTANCE.registerMessage(SPacketKirinFrameStart.Handler.class,SPacketKirinFrameStart.class,id++,Side.CLIENT);
        INSTANCE.registerMessage(CPacketKirinExecute.Handler.class,CPacketKirinExecute.class,id++,Side.SERVER);
        INSTANCE.registerMessage(SPacketMagicOne.Handler.class,SPacketMagicOne.class,id++,Side.CLIENT);
        INSTANCE.registerMessage(SPacketIceExplosion.Handler.class,SPacketIceExplosion.class,id++,Side.CLIENT);
        INSTANCE.registerMessage(CPacketSpawnLightBarrage.Handler.class,CPacketSpawnLightBarrage.class, id++, Side.SERVER);
        INSTANCE.registerMessage(CPacketFlyState.Handler.class, CPacketFlyState.class, id++, Side.SERVER);
        INSTANCE.registerMessage(CPacketMountRequest.Handler.class, CPacketMountRequest.class, id++, Side.SERVER);
        INSTANCE.registerMessage(SPacketMountSync.Handler.class, SPacketMountSync.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(PacketFlyStateSync.Handler.class, PacketFlyStateSync.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(CPacketC2SDropTears.Handler.class, CPacketC2SDropTears.class, id++, Side.SERVER);
        INSTANCE.registerMessage(SPacketS2CDropTears.Handler.class, SPacketS2CDropTears.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(SPacketSyncTextureVariant.Handler.class, SPacketSyncTextureVariant.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(CPacketChangeTextureVariant.Handler.class, CPacketChangeTextureVariant.class, id++, Side.SERVER);
        INSTANCE.registerMessage(CPacketPoseChange.Handler.class,CPacketPoseChange.class,id++,Side.SERVER);
        INSTANCE.registerMessage(SPacketPoseSync.Handler.class,SPacketPoseSync.class,id++,Side.CLIENT);
        INSTANCE.registerMessage(CPacketAuxP.Handler.class,CPacketAuxP.class,id++,Side.SERVER);
        INSTANCE.registerMessage(CPacketSpawnFleshParticle.Handler.class,CPacketSpawnFleshParticle.class,id++,Side.SERVER);
        INSTANCE.registerMessage(SPacketAuxP.Handler.class,SPacketAuxP.class,id++,Side.CLIENT);
        INSTANCE.registerMessage(SPacketDragonSlash.Handler.class, SPacketDragonSlash.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(CPacketDragonSlash.Handler.class, CPacketDragonSlash.class, id++, Side.SERVER);
        INSTANCE.registerMessage(SPacketKillNumber.Handler.class, SPacketKillNumber.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(CPacketLatchDOTH.Handler.class, CPacketLatchDOTH.class, id++, Side.SERVER);
        INSTANCE.registerMessage(SPacketLatchTrackDOTH.Handler.class, SPacketLatchTrackDOTH.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(CPacketAltarEditor.Handler.class, CPacketAltarEditor.class, id++, Side.SERVER);
        INSTANCE.registerMessage(CPacketKirinSlashRelease.Handler.class, CPacketKirinSlashRelease.class, id++, Side.SERVER);
    }
}