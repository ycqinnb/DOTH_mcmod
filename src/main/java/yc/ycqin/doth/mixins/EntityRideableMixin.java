package yc.ycqin.doth.mixins;

import com.dhanantry.scapeandrunparasites.entity.ai.misc.*;
import com.dhanantry.scapeandrunparasites.entity.monster.inborn.*;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.init.SoundEvents;
import net.minecraft.pathfinding.PathNavigateClimber;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yc.ycqin.doth.common.Iplayer.IRideableParasite;

import javax.annotation.Nullable;
import java.util.Objects;

@Mixin({
        EntityPFeral.class, EntityPInfected.class, EntityPHijacked.class,
        EntityPCrude.class, EntityPMalleable.class, EntityNuuh.class,
        EntityMudo.class, EntityLodo.class, EntityKol.class
})
public abstract class EntityRideableMixin extends EntityParasiteBase implements IRideableParasite {

    @Unique
    protected float jumpPower = 0.0F;
    @Unique
    protected boolean horseJumping = false;
    @Unique
    private byte flyState = 0;
    @Unique
    private int mountFlag = 0;

    // 在 EntityRideableMixin 中
    @Override
    public boolean canBeRidden(Entity rider) {
        return true;  // 允许任何实体骑乘
    }

    @SuppressWarnings("unused")
    private EntityRideableMixin(World worldIn) {
        super(worldIn);
    }

    // ===== IRideableParasite 接口实现 =====
    @Override
    public void doJump() {
        this.jump();
    }

    @Unique
    public boolean isHorseJumping() {
        return this.horseJumping;
    }

    @Unique
    public void setHorseJumping(boolean jumping) {
        this.horseJumping = jumping;
    }

    @Nullable
    @Override
    public EntityPlayer getRider() {
        for (Entity passenger : this.getPassengers()) {
            if (passenger instanceof EntityPlayer) {
                return (EntityPlayer) passenger;
            }
        }
        return null;
    }

    @Override
    public byte getFlyState() {
        return this.flyState;
    }

    @Override
    public void setFlyState(byte flyState) {

        this.flyState = flyState;
    }

    @Override
    public void setMountFlag(int mountFlag) {
        this.mountFlag = mountFlag;
    }

    @Override
    public int getMountFlag() {
        return this.mountFlag;
    }

    @Override
    public Vec3d getDirectionalVector(float pitch, float yaw) {
        float f = MathHelper.cos(-yaw * 0.017453292F - (float) Math.PI);
        float f1 = MathHelper.sin(-yaw * 0.017453292F - (float) Math.PI);
        float f2 = -MathHelper.cos(-pitch * 0.017453292F);
        return new Vec3d(f1 * f2, 0.0D, f * f2).normalize();
    }

    // ===== onUpdate: 在 TAIL 注入下马逻辑，不覆盖 SRP 原生 onUpdate =====

    @Inject(method = "func_70071_h_", at = @At("TAIL"),remap = false)
    private void injectOnUpdateTail(CallbackInfo ci) {
        if (!this.world.isRemote) {
            EntityPlayer rider = this.getRider();
            if (rider != null && rider.isSneaking()) {
                rider.dismountRidingEntity();
                this.flyState = 0;
                this.mountFlag = 0;
                this.setHorseJumping(false);
            }
        }
    }

    @Override
    public boolean canBeSteered() {
        return super.canBeSteered() || this.getRider() != null;
    }

    @SideOnly(Side.CLIENT)
    public void setJumpPower(int jumpPowerIn) {
        if (jumpPowerIn < 0) jumpPowerIn = 0;
        if (jumpPowerIn >= 90) {
            this.jumpPower = 1.0F;
        } else {
            this.jumpPower = 0.4F + 0.4F * (float) jumpPowerIn / 90.0F;
        }
    }

    @Override
    public boolean shouldDismountInWater(Entity rider) {
        // 原 SRPC 检查骑手是否为寄生虫，我们简化：任何骑手在水中都强制下马（原版行为）
        return true;
    }

    // ===== travel: 骑乘时接管移动，无人骑乘不干预 SRP 原生逻辑 =====

    @Override
    public void travel(float strafe, float vertical, float forward) {
        if (!this.isBeingRidden() || !this.canBeSteered()) {
            // 无人骑乘：直接走父类逻辑，不做任何干预
            super.travel(strafe, vertical, forward);
            return;
        }

        // ===== 被骑乘：接管移动 =====
        EntityLivingBase rider = (EntityLivingBase) Objects.requireNonNull(this.getControllingPassenger());

        // ===== 同步角度 =====
        this.rotationYaw = rider.rotationYaw;
        this.prevRotationYaw = this.rotationYaw;
        this.rotationPitch = rider.rotationPitch * 0.5F;
        this.setRotation(this.rotationYaw, this.rotationPitch);
        this.renderYawOffset = this.rotationYaw;
        this.prevRenderYawOffset = this.renderYawOffset;

        // ===== 读取骑手输入 =====
        strafe = rider.moveStrafing * 0.5F;
        forward = rider.moveForward;
        if (forward <= 0.0F) {
            forward *= 0.35F;
        }

        // ===== 判断是否在地面（客户端用同步标志，服务端用 onGround） =====
        boolean grounded = this.world.isRemote ? (this.flyState & 4) == 4 : this.onGround;

        // ============================================================
        // ===== 1. 飞行模式（flyState 包含上升或下降指令） =====
        // ============================================================
        if ((this.flyState & 3) != 0) {
            forward *= 0.6F;
            strafe *= 0.6F;

            if ((this.flyState & 3) == 3) {
                if (this.getActivePotionEffect(MobEffects.LEVITATION) == null) {
                    this.motionY = 0.0D;
                }
            } else {
                if ((this.flyState & 1) != 0) {
                    this.motionY += 0.04D;
                    this.isAirBorne = true;
                }
                if ((this.flyState & 2) != 0) {
                    if (!grounded) {
                        this.motionY -= 0.04D;
                    }
                }
            }
        }

        // ============================================================
        // ===== 2. 跳跃模式（地面/水中，仅当无飞行指令时） =====
        // ============================================================
        else if (this.jumpPower > 0.0F && !this.horseJumping) {
            if (this.onGround) {
                this.motionY = (double) this.height * 0.5 * (double) this.jumpPower;
                if (this.isPotionActive(MobEffects.JUMP_BOOST)) {
                    this.motionY += (float) (this.getActivePotionEffect(MobEffects.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
                }
                this.setHorseJumping(true);
                this.isAirBorne = true;
                if (forward > 0.0F) {
                    float f = MathHelper.sin(this.rotationYaw * 0.017453292F);
                    float f1 = MathHelper.cos(this.rotationYaw * 0.017453292F);
                    this.motionX += -0.4F * f * this.jumpPower;
                    this.motionZ += 0.4F * f1 * this.jumpPower;
                    this.playSound(SoundEvents.ENTITY_HORSE_JUMP, 0.4F, 1.0F);
                }
                this.jumpPower = 0.0F;
            } else if (this.isInWater()) {
                this.motionY = (double) this.height * 0.5 * (double) this.jumpPower;
                if (this.isPotionActive(MobEffects.JUMP_BOOST)) {
                    this.motionY += (float) (this.getActivePotionEffect(MobEffects.JUMP_BOOST).getAmplifier() + 1) * 0.1F;
                }
                this.setHorseJumping(true);
                this.isAirBorne = true;
                if (forward > 0.0F) {
                    float f = MathHelper.sin(this.rotationYaw * 0.017453292F);
                    float f1 = MathHelper.cos(this.rotationYaw * 0.017453292F);
                    this.motionX += -0.4F * f * this.jumpPower;
                    this.motionZ += 0.4F * f1 * this.jumpPower;
                }
                this.jumpPower = 0.0F;
            }
        }

        // ============================================================
        // ===== 3. 水中游泳 =====
        // ============================================================
        if (this.isInWater()) {
            this.motionY += 0.08D;
            Vec3d vec = this.getDirectionalVector(this.rotationPitch, this.rotationYaw);
            this.motionX += (double) forward * vec.x * 0.2D;
            this.motionZ += (double) forward * vec.z * 0.2D;
            vec = this.getDirectionalVector(this.rotationPitch, this.rotationYaw - 90.0F);
            this.motionX += (double) strafe * vec.x * 0.1D;
            this.motionZ += (double) strafe * vec.z * 0.1D;
        }

        // ============================================================
        // ===== 4. 攀爬 =====
        // ============================================================
        else if (this.collidedHorizontally && (this.flyState & 3) == 0 && this.getNavigator() instanceof PathNavigateClimber) {
            this.motionX = MathHelper.clamp(this.motionX, -0.15D, 0.15D);
            this.motionZ = MathHelper.clamp(this.motionZ, -0.15D, 0.15D);
            this.fallDistance = 0.0F;
            this.motionY = 0.3D;
            this.isAirBorne = true;
        }

        // ============================================================
        // ===== 5. 速度缩放（按物种） =====
        // ============================================================
        float speed = (float) this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue();

        if (!(((EntityParasiteBase)this) instanceof EntityPFeral) && !(((EntityParasiteBase)this) instanceof EntityPPrimitive)) {
            if (((EntityParasiteBase)this) instanceof EntityPAdapted) {
                speed *= 1.8F;
            } else if (((EntityParasiteBase)this) instanceof EntityPPure) {
                speed *= 2.2F;
            } else if (((EntityParasiteBase)this) instanceof EntityPPreeminent) {
                speed *= 3.0F;
            } else if (((EntityParasiteBase)this) instanceof EntityPCosmical) {
                speed *= 3.5F;
            }
        } else {
            speed *= 1.4F;
        }
        this.setAIMoveSpeed(speed);

        // ============================================================
        // ===== 6. 执行基类移动 =====
        // ============================================================
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;

        super.travel(strafe, 0.0F, forward);

        if (this.onGround) {
            this.jumpPower = 0.0F;
            this.setHorseJumping(false);
        }

        // ============================================================
        // ===== 7. 客户端动画同步 =====
        // ============================================================
        if (this.world.isRemote) {
            this.limbSwingAmount = this.prevLimbSwingAmount;
            double dx = this.posX - this.prevPosX;
            double dz = this.posZ - this.prevPosZ;
            float f2 = MathHelper.sqrt(dx * dx + dz * dz) * 4.0F;
            if (f2 > 1.0F) f2 = 1.0F;
            this.limbSwingAmount += (f2 - this.limbSwingAmount) * 0.4F;
            this.limbSwing += this.limbSwingAmount;
        }

    }

    // ===== 辅助覆写 =====
    @Override
    @Nullable
    public Entity getControllingPassenger() {
        return this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
    }

    @Override
    public boolean canBeCollidedWith() {
        return this.getControllingPassenger() != null ? false : super.canBeCollidedWith();
    }

    @Override
    public boolean attackEntityFrom(net.minecraft.util.DamageSource source, float amount) {
        Entity attacker = source.getTrueSource();
        if (attacker instanceof EntityPlayer && this.getRider() == attacker) {
            return false;
        }
        return super.attackEntityFrom(source, amount);
    }

    @Override
    public void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        if (passenger instanceof EntityPlayer && !this.world.isRemote && this.isPotionActive(MobEffects.INVISIBILITY)) {
            ((EntityPlayer) passenger).addPotionEffect(new PotionEffect(MobEffects.INVISIBILITY, 99999, 0, false, true));
        }
    }

    @Override
    public void removePassenger(Entity passenger) {
        if (passenger instanceof EntityPlayer && !this.world.isRemote) {
            ((EntityPlayer) passenger).removePotionEffect(MobEffects.INVISIBILITY);
        }
        super.removePassenger(passenger);
    }
}