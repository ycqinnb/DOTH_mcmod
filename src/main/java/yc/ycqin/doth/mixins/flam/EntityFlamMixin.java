package yc.ycqin.doth.mixins.flam;

import com.dhanantry.scapeandrunparasites.entity.EntityOrbScary;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPPreeminent;
import com.dhanantry.scapeandrunparasites.entity.monster.pure.preeminent.EntityFlam;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yc.ycqin.doth.common.Iplayer.IPlayerFlam;
import yc.ycqin.doth.common.Iplayer.IPlayerOrbScary;
import yc.ycqin.doth.server.PlayerFlamManager;

import javax.annotation.Nullable;

@Mixin(EntityFlam.class)
public abstract class EntityFlamMixin extends EntityPPreeminent implements IPlayerFlam {

    @Shadow(remap = false) private EntityPPreeminent father;
    @Shadow(remap = false) private int activationF;
    @Shadow(remap = false) private boolean moveM;

    @Shadow(
            remap = false
    )private BlockPos targetP;
    @Shadow(remap = false) private byte typeDead;
    @Shadow(remap = false) public abstract void DeadDead();
    @Shadow(remap = false) protected abstract void selfExplode();


    @Unique private EntityPlayer playerFather;

    @Override
    public void setPlayerFather(EntityPlayer player) {
        this.playerFather = player;
        float pitch = player.rotationPitch;
        float yaw = player.rotationYaw;
        double distance = 28.0;
        double dx = -MathHelper.sin(yaw * 0.017453292F) * MathHelper.cos(pitch * 0.017453292F) * distance;
        double dy = -MathHelper.sin(pitch * 0.017453292F) * distance;
        double dz = MathHelper.cos(yaw * 0.017453292F) * MathHelper.cos(pitch * 0.017453292F) * distance;
        BlockPos targetPos = new BlockPos(player.posX + dx, player.posY + player.getEyeHeight() + dy, player.posZ + dz);
        this.targetP = targetPos;
    }
    @Override
    public EntityPlayer getPlayerFather() { return playerFather; }
    @Override
    public void setTargetPos(BlockPos pos) { /* 可存储目标位置 */ }
    @Override
    public void detonate() {
        this.activationF += 5000;
        this.DeadDead();
    }

    // 替换父亲引用，防止 NPE
    @ModifyExpressionValue(method = {"func_70636_d", "func_70636_d"},
            at = @At(value = "FIELD", target = "Lcom/dhanantry/scapeandrunparasites/entity/monster/pure/preeminent/EntityFlam;father:Lcom/dhanantry/scapeandrunparasites/entity/ai/misc/EntityPPreeminent;", ordinal = 0),
            remap = false)
    private EntityPPreeminent redirectFather(EntityPPreeminent original) {
        return this.playerFather != null ? this : original;
    }

    // 覆写 DeadDead，实现玩家版本
    @Inject(method = "DeadDead", at = @At("HEAD"), cancellable = true, remap = false)
    private void onDeadDead(CallbackInfo ci) {
        if (this.playerFather == null) return;
        ci.cancel(); // 取消原逻辑，执行玩家版本

        this.activationF++;
        this.moveM = true;
        if (this.activationF < 20) return;

        // 传送：如果玩家蹲伏且周围20格有固体方块
        if (this.playerFather.isSneaking() && hasSolidBlockNearby(20)) {
            this.playerFather.setPositionAndUpdate(this.posX, this.posY, this.posZ);
            this.playerFather.playSound(net.minecraft.init.SoundEvents.ENTITY_ENDERMEN_TELEPORT, 1.0F, 1.0F);
        }

        // 生成 orb（EntityOrbScary）
        EntityOrbScary orb = new EntityOrbScary(this.world);
        orb.setFuseState(13);
        orb.setStartState(15);
        orb.setPosition(this.posX, this.posY, this.posZ);
        ((IPlayerOrbScary) orb).setPlayerFollowing(this.playerFather, false);
        this.world.spawnEntity(orb);
        // 播放声音
        this.playSound(net.minecraft.init.SoundEvents.ENTITY_GENERIC_EXPLODE, 1.0F, 1.0F);
        // 自爆（产生毒雾等）
        this.selfExplode();
        this.spawnCyst();
        this.setDead();
        PlayerFlamManager.removeFlam(this.playerFather);
    }

    // 检查周围固体方块
    private boolean hasSolidBlockNearby(int range) {
        for (int dx = -range; dx <= range; dx++)
            for (int dy = -range; dy <= range; dy++)
                for (int dz = -range; dz <= range; dz++) {
                    BlockPos pos = this.getPosition().add(dx, dy, dz);
                    IBlockState state = this.world.getBlockState(pos);
                    if (state.isFullBlock()) return true;
                }
        return false;
    }

    @Inject(method = "func_70106_y", at = @At("HEAD"), remap = false)
    private void onSetDead(CallbackInfo ci) {
        if (this.playerFather != null && !this.world.isRemote) {
            PlayerFlamManager.removeFlam(this.playerFather);
        }
    }

    // 添加无参构造
    public EntityFlamMixin(World worldIn) { super(worldIn); }
}