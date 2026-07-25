package yc.ycqin.doth.mixins;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityPolarBear;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import yc.ycqin.doth.common.Iplayer.IRideableParasite;

import javax.annotation.Nullable;

@Mixin(EntityPolarBear.class)
public abstract class EntityPolarBearMixin extends EntityLivingBase implements IRideableParasite {

    @Unique
    private byte flyState = 0;
    @Unique
    private int mountFlag = 0;

    public EntityPolarBearMixin(World p_i1594_1_) {
        super(p_i1594_1_);
    }

    // 获取骑手
    @Override
    @Nullable
    public EntityPlayer getRider() {
        EntityPolarBear self = (EntityPolarBear) (Object) this;
        for (Entity passenger : self.getPassengers()) {
            if (passenger instanceof EntityPlayer) {
                return (EntityPlayer) passenger;
            }
        }
        return null;
    }

    @Override
    public void doJump() {
        // 北极熊跳跃（如果需要的话）
        this.jump();
    }

    @Override
    public byte getFlyState() {
        return this.flyState;
    }

    @Override
    public void setFlyState(byte state) {
        this.flyState = state;
    }

    @Override
    public void setMountFlag(int flag) {
        this.mountFlag = flag;
    }

    @Override
    public int getMountFlag() {
        return this.mountFlag;
    }

    @Override
    public net.minecraft.util.math.Vec3d getDirectionalVector(float pitch, float yaw) {
        float f = net.minecraft.util.math.MathHelper.cos(-yaw * 0.017453292F - (float) Math.PI);
        float f1 = net.minecraft.util.math.MathHelper.sin(-yaw * 0.017453292F - (float) Math.PI);
        float f2 = -net.minecraft.util.math.MathHelper.cos(-pitch * 0.017453292F);
        return new net.minecraft.util.math.Vec3d(f1 * f2, 0.0D, f * f2).normalize();
    }

    /**
     * 覆盖 travel 方法，让骑手控制移动
     */
    @Override
    public void travel(float strafe, float vertical, float forward) {
        EntityPolarBear self = (EntityPolarBear) (Object) this;
        EntityPlayer rider = this.getRider();

        if (rider != null && self.isBeingRidden()) {
            // 同步角度
            self.rotationYaw = rider.rotationYaw;
            self.prevRotationYaw = self.rotationYaw;
            self.rotationPitch = rider.rotationPitch * 0.5F;
            this.setRotation(self.rotationYaw, self.rotationPitch);
            self.renderYawOffset = self.rotationYaw;
            self.prevRenderYawOffset = self.renderYawOffset;

            // 读取输入
            strafe = rider.moveStrafing * 0.5F;
            forward = rider.moveForward;

            if (forward <= 0.0F) {
                forward *= 0.35F;
            }

            // 北极熊在陆地上移动
            self.prevPosX = self.posX;
            self.prevPosY = self.posY;
            self.prevPosZ = self.posZ;

            // 调用父类的 travel，但传入 vertical = 0（因为我们自己控制垂直）
            super.travel(strafe, 0.0F, forward);

            // 客户端动画
            if (self.world.isRemote) {
                self.limbSwingAmount = self.prevLimbSwingAmount;
                double dx = self.posX - self.prevPosX;
                double dz = self.posZ - self.prevPosZ;
                float f2 = net.minecraft.util.math.MathHelper.sqrt(dx * dx + dz * dz) * 4.0F;
                if (f2 > 1.0F) f2 = 1.0F;
                self.limbSwingAmount += (f2 - self.limbSwingAmount) * 0.4F;
                self.limbSwing += self.limbSwingAmount;
            }
        } else {
            // 无人骑乘，执行默认 AI
            super.travel(strafe, vertical, forward);
        }
    }

    /**
     * 允许被骑乘
     */
    @Override
    public boolean canBeRidden(Entity rider) {
        return true;
    }

    /**
     * 获取控制者（骑手）
     */
    @Override
    @Nullable
    public Entity getControllingPassenger() {
        EntityPolarBear self = (EntityPolarBear) (Object) this;
        return self.getPassengers().isEmpty() ? null : self.getPassengers().get(0);
    }

    /**
     * 骑手攻击免疫
     */
    @Override
    public boolean attackEntityFrom(net.minecraft.util.DamageSource source, float amount) {
        EntityPolarBear self = (EntityPolarBear) (Object) this;
        Entity attacker = source.getTrueSource();
        if (attacker instanceof EntityPlayer && this.getRider() == attacker) {
            return false;
        }
        return super.attackEntityFrom(source, amount);
    }

    /**
     * 潜行下马（服务端）
     */
    @Override
    public void onUpdate() {
        EntityPolarBear self = (EntityPolarBear) (Object) this;
        super.onUpdate();

        if (!self.world.isRemote) {
            EntityPlayer rider = this.getRider();
            if (rider != null && rider.isSneaking()) {
                rider.dismountRidingEntity();
                this.flyState = 0;
                this.mountFlag = 0;
            }
        }
    }
}
