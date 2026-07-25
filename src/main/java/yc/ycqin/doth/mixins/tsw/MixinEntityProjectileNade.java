package yc.ycqin.doth.mixins.tsw;

import com.dhanantry.scapeandrunparasites.entity.projectile.EntityNade;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntityProjectileNade;
import com.dhanantry.scapeandrunparasites.entity.projectile.EntitySRPProjectile;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yc.ycqin.doth.common.Iplayer.IPlayerNade;

@Mixin(EntityProjectileNade.class)
public abstract class MixinEntityProjectileNade extends EntitySRPProjectile {


    @Shadow(remap = false)
    private int fuse;

    @Shadow(remap = false)
    private int duration;

    public MixinEntityProjectileNade(World worldIn) {
        super(worldIn);
    }

    @Inject(method = "func_70227_a", at = @At("HEAD"), cancellable = true, remap = false)
    private void onImpact(RayTraceResult result, CallbackInfo ci) {
        World world = ((EntityProjectileNade)(Object)this).world;
        if (world.isRemote) return;

        if (!(this.shootingEntity instanceof EntityPlayer)) return;

        EntityPlayer shooter = (EntityPlayer) this.shootingEntity;

        // 创建 Nade 实体
        EntityNade nade = new EntityNade(world, this.fuse, this.duration);
        nade.setPosition(((EntityProjectileNade)(Object)this).posX,
                ((EntityProjectileNade)(Object)this).posY,
                ((EntityProjectileNade)(Object)this).posZ);
        // 设置玩家作为所有者
        ((IPlayerNade) nade).setPlayerOwner(shooter);
        world.spawnEntity(nade);

        ((EntityProjectileNade)(Object)this).setDead();
        ci.cancel();
    }
}
