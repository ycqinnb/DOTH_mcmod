package yc.ycqin.doth.common.spell;

import electroblob.wizardry.registry.WizardrySounds;
import electroblob.wizardry.spell.Spell;
import electroblob.wizardry.util.RayTracer;
import electroblob.wizardry.util.SpellModifiers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import yc.ycqin.doth.client.ClientManager;
import yc.ycqin.doth.common.entity.EntityIceMagicPro;
import yc.ycqin.doth.network.NetworkHandler;
import yc.ycqin.doth.network.SPacketMagicOne;

public class SpellIceMagicPro extends Spell {

    public SpellIceMagicPro() {
        super("doth", "ice_magic_pro", EnumAction.BOW, true);
    }

    @Override
    public boolean cast(World world, EntityPlayer caster, EnumHand hand,
                        int ticksInUse, SpellModifiers modifiers) {
        if (world.isRemote) return false;
        NetworkHandler.INSTANCE.sendToAll(new SPacketMagicOne(caster.getPosition().down(),70));
        Vec3d origin = caster.getPositionEyes(1.0F);
        // 获取视线方向向量并延长至 RANGE
        Vec3d lookVec = caster.getLook(1.0F);
        Vec3d endpoint = origin.add(lookVec.scale(32));

        // 执行射线追踪
        RayTraceResult result = RayTracer.rayTrace(
                world,
                origin,
                endpoint,
                0,
                false,              // hitLiquids: 不检测液体
                true,              // ignoreUncollidables: 不忽略不可碰撞方块（如空气）
                false,              // returnLastUncollidable: 不返回最后一个不可碰撞方块
                Entity.class,       // 检测所有实体
                RayTracer.ignoreEntityFilter(caster)
        );
        if (result == null || result.typeOfHit == RayTraceResult.Type.MISS) {
            return false;
        }

        // 确定目标实体（优先实体，若没有则取方块位置作为“伪目标”）
        EntityLivingBase target = null;
        if (result.typeOfHit == RayTraceResult.Type.ENTITY && result.entityHit instanceof EntityLivingBase) {
            target = (EntityLivingBase) result.entityHit;
        } else {
            return false;
        }

        // 生成 12 个冰弹
        int count = 12;
        for (int i = 0; i < count; i++) {
            EntityIceMagicPro pro = new EntityIceMagicPro(world, caster, target, i, count);
            // 注意：构造函数中已经设置了位置和速度，无需额外设置
            world.spawnEntity(pro);
        }

        world.playSound(null, caster.posX, caster.posY, caster.posZ,
                WizardrySounds.ENTITY_ICE_SHARD_HIT,
                net.minecraft.util.SoundCategory.PLAYERS, 1.0F, 1.0F);

        caster.stopActiveHand();

        return true;
    }
}
