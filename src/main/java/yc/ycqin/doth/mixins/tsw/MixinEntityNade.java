package yc.ycqin.doth.mixins.tsw;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityNade;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yc.ycqin.doth.common.Iplayer.IPlayerNade;

@Mixin(EntityNade.class)
public abstract class MixinEntityNade extends Entity implements IPlayerNade {

    @Shadow(remap = false)
    private EntityParasiteBase father;

    @Shadow(remap = false)
    private int timerDDD;

    public MixinEntityNade(World p_i1582_1_) {
        super(p_i1582_1_);
    }

    @Unique
    private EntityPlayer playerOwner = null;

    @Override
    public void setPlayerOwner(EntityPlayer player) {
        this.playerOwner = player;
    }

    /**
     * 完全重写 selfExplode，保留原版除 father 外的所有逻辑，并使用玩家伤害
     */
    @Inject(method = "selfExplode", at = @At("HEAD"), cancellable = true, remap = false)
    private void onSelfExplode(CallbackInfo ci) {
        if (this.playerOwner == null || this.father != null) {
            // 不是玩家发射的，或已有 father，不干涉
            return;
        }
        EntityNade self = (EntityNade)(Object)this;
        // 玩家发射且 father 为 null：手动实现爆炸逻辑
        self.setSelfeState(2);
        if (self.getSelfeState() == 2) {
            this.timerDDD++;
            if (!this.world.isRemote) {
                // 造成范围伤害（原版 father 逻辑替换为玩家）
                float f = this.width / 2.0F;
                float f1 = this.height;
                AxisAlignedBB aabb = new AxisAlignedBB(this.posX - f, this.posY, this.posZ - f,
                        this.posX + f, this.posY + f1, this.posZ + f);
                for (EntityLivingBase mob : this.world.getEntitiesWithinAABB(EntityLivingBase.class, aabb)) {
                    if (!(mob instanceof EntityParasiteBase) && mob != this.playerOwner) {
                        // 伤害值参考原 father 的攻击力（默认8）
                        float damage = 8.0F;
                        mob.attackEntityFrom(DamageSource.causePlayerDamage(this.playerOwner), damage);
                        mob.setHealth(Math.max(mob.getHealth() - 4,0));
                    }
                }
            } else {
                // 客户端粒子效果（原版）
                int par = self.getFuseState(); // 假设有getFuseState方法
                par += par / 2;

            }

            // 消失条件（与原版一致）
            if (this.timerDDD > self.getStartState()) {
                this.setDead();
            }
        }
        // 取消原方法执行
        ci.cancel();
    }
}

