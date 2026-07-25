package yc.ycqin.doth.common.spell;

import electroblob.wizardry.spell.Spell;
import electroblob.wizardry.util.RayTracer;
import electroblob.wizardry.util.SpellModifiers;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import yc.ycqin.doth.common.entity.EntityIceMagicCircle;
import yc.ycqin.doth.network.NetworkHandler;
import yc.ycqin.doth.network.SPacketMagicOne;

import java.util.function.Predicate;

public class iceMagicOne extends Spell {

    public iceMagicOne() {
        super("doth", "yc_ice_magic_one", EnumAction.EAT, true);
    }

    @Override
    public boolean cast(World world, EntityPlayer caster, EnumHand hand,
                        int ticksInUse, SpellModifiers modifiers) {
        if (world.isRemote) return false;
        // 获取视线起点（玩家眼睛位置）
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

        BlockPos targetPos;
        if (result.typeOfHit == RayTraceResult.Type.BLOCK) {
            targetPos = result.getBlockPos();
        } else if (result.typeOfHit == RayTraceResult.Type.ENTITY) {
            targetPos = result.entityHit.getPosition();
        } else {
            return false;
        }

        // 生成法阵实体（持续100 tick）
        EntityIceMagicCircle circle = new EntityIceMagicCircle(world, targetPos, caster, 100);
        world.spawnEntity(circle);
        NetworkHandler.INSTANCE.sendToAll(new SPacketMagicOne(targetPos.up(14),100));
        if (ticksInUse == 22) caster.stopActiveHand();
        return true;
    }
}
