package yc.ycqin.doth.common.entity;

import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import electroblob.wizardry.entity.projectile.EntityMagicArrow;
import electroblob.wizardry.registry.WizardryPotions;
import electroblob.wizardry.registry.WizardrySounds;
import electroblob.wizardry.util.MagicDamage;
import electroblob.wizardry.util.ParticleBuilder;
import electroblob.wizardry.util.ParticleBuilder.Type;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData;
import yc.ycqin.doth.common.potion.PotionArmorBreak;
import yc.ycqin.doth.network.NetworkHandler;
import yc.ycqin.doth.network.SPacketIceExplosion;

import java.lang.ref.WeakReference;
import java.util.ArrayDeque;
import java.util.Deque;

public class EntityIceMagicPro extends EntityMagicArrow implements IEntityAdditionalSpawnData {

    // ---------- 核心参数 ----------
    private static final int SPREAD_TICKS = 8;
    private static final double SPREAD_SPEED = 0.6;
    private static final double MAX_SPEED = 3.5;
    private static final double TURN_RATE = 0.07;
    private static final double ACCELERATION = 0.08;
    private static final double DAMAGE = 12.0;
    private static final int FROST_DURATION = 60;
    private static final int FROST_AMPLIFIER = 0;
    // ---------- 拖尾 ----------
    private Deque<Vec3d> trail = new ArrayDeque<>();
    private static final int MAX_TRAIL_LENGTH = 20;

    private WeakReference<EntityLivingBase> targetRef;
    private int index, total;
    private int phase = 0;
    private int spreadTicks = 0;
    private Vec3d spreadDir;

    public EntityIceMagicPro(World world) {
        super(world);
    }

    @Override
    protected void entityInit() {

    }

    public EntityIceMagicPro(World world, EntityLivingBase caster, EntityLivingBase target, int index, int total) {
        super(world);
        this.setCaster(caster);
        this.targetRef = new WeakReference<>(target);
        this.index = index;
        this.total = total;

        // ----- 孔雀开屏式发射方向 -----
        if (caster != null) {
            // 玩家水平朝向向量 (忽略俯仰)
            float yawRad = (float) Math.toRadians(caster.rotationYaw);
            Vec3d forward = new Vec3d(-Math.sin(yawRad), 0, Math.cos(yawRad));
            Vec3d right = forward.rotateYaw((float) Math.PI / 2);
            Vec3d up = new Vec3d(0, 1, 0);

            double horizontalAngle = (index / (double) (total - 1)) * 3.6 - 1.8;
            double elevationAngle = 0.4 + 1.2 * (index / (double) (total - 1));

            // 合成速度方向：向上为主 + 水平扇开
            Vec3d dir = up.scale(Math.sin(elevationAngle))
                    .add(forward.scale(Math.cos(elevationAngle) * Math.cos(horizontalAngle)))
                    .add(right.scale(Math.cos(elevationAngle) * Math.sin(horizontalAngle)))
                    .normalize();

            // 设置位置在玩家前方0.5格，上方1格，避免卡地面
            this.setPosition(
                    caster.posX + forward.x * 0.5,
                    caster.posY + caster.getEyeHeight() + 1.0,
                    caster.posZ + forward.z * 0.5
            );

            // 应用速度
            this.motionX = dir.x * SPREAD_SPEED;
            this.motionY = dir.y * SPREAD_SPEED;
            this.motionZ = dir.z * SPREAD_SPEED;
        }
    }

    @Override public double getDamage() { return 1; }
    @Override public int getLifetime() { return -1; }
    @Override public MagicDamage.DamageType getDamageType() { return MagicDamage.DamageType.FROST; }
    @Override public boolean doGravity() { return false; }
    @Override public boolean doDeceleration() { return false; }

    @Override
    public void onUpdate() {
        super.onUpdate(); // 处理碰撞、移动（使用当前motion）
        if (this.isDead) return;

        if (this.world.isRemote) {
            trail.addFirst(new Vec3d(this.posX, this.posY, this.posZ));
            while (trail.size() > MAX_TRAIL_LENGTH) {
                trail.removeLast();
            }
        }

        if (phase == 0) {
            spreadTicks++;
            if (spreadTicks >= SPREAD_TICKS) phase = 1;
        } else {
            EntityLivingBase target = targetRef != null ? targetRef.get() : null;
            if (target != null && target.isEntityAlive()) {
                Vec3d toTarget = new Vec3d(
                        target.posX - this.posX,
                        target.posY + target.getEyeHeight() * 0.5 - this.posY,
                        target.posZ - this.posZ
                );
                double dist = toTarget.lengthVector();
                if (dist > 0.1) {
                    Vec3d current = new Vec3d(this.motionX, this.motionY, this.motionZ);
                    double currentSpeed = current.lengthVector();
                    // 期望方向：指向目标
                    Vec3d desiredDir = toTarget.normalize();
                    // 期望速度大小：当前速度基础上加速，但不超过最大速度
                    double targetSpeed = Math.min(currentSpeed + ACCELERATION, MAX_SPEED);
                    Vec3d desired = desiredDir.scale(targetSpeed);
                    // 转向 + 加速（同时调整方向和大小）
                    Vec3d newMotion = current.add(desired.subtract(current).scale(TURN_RATE));
                    this.motionX = newMotion.x;
                    this.motionY = newMotion.y;
                    this.motionZ = newMotion.z;
                }
            }
            // 若目标丢失，保持当前速度不变
        }
    }

    @Override
    protected void readEntityFromNBT(NBTTagCompound nbtTagCompound) {

    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound nbtTagCompound) {

    }

    @Override
    protected void onEntityHit(EntityLivingBase entityHit) {
        entityHit.hurtResistantTime = 0;
        entityHit.attackEntityFrom(DamageSource.MAGIC, (float) DAMAGE);
        entityHit.hurtResistantTime = 0;
        entityHit.addPotionEffect(new PotionEffect(SRPPotions.RES_E, 900, 0));
        entityHit.addPotionEffect(new PotionEffect(PotionArmorBreak.INSTANCE, 900, 9));
        NetworkHandler.INSTANCE.sendToAllAround(
                new SPacketIceExplosion(entityHit.posX, entityHit.posY, entityHit.posZ),
                new net.minecraftforge.fml.common.network.NetworkRegistry.TargetPoint(
                        this.world.provider.getDimension(), entityHit.posX, entityHit.posY, entityHit.posZ, 64
                )
        );
        this.playSound(WizardrySounds.ENTITY_ICE_SHARD_HIT, 1.0F, 1.2F / (this.rand.nextFloat() * 0.2F + 0.9F));
    }

    @Override
    protected void onBlockHit(RayTraceResult hit) {
        spawnExplosionParticlesClient(this.world,hit.hitVec);
        this.playSound(WizardrySounds.ENTITY_ICE_SHARD_SMASH, 1.0F, this.rand.nextFloat() * 0.4F + 1.2F);
    }

    public static void spawnExplosionParticlesClient(World world, Vec3d pos) {
        if (!world.isRemote) return;

        // 闪光
        ParticleBuilder.create(Type.FLASH).pos(pos).clr(0.75F, 1.0F, 1.0F).spawn(world);

        // 冰晶烟花
        int count = 30 + world.rand.nextInt(20);
        for (int i = 0; i < count; i++) {
            double speed = 0.2 + world.rand.nextDouble() * 0.5;
            double theta = world.rand.nextDouble() * Math.PI * 2;
            double phi = world.rand.nextDouble() * Math.PI - Math.PI / 2;
            double vx = Math.cos(theta) * Math.cos(phi) * speed;
            double vy = Math.sin(phi) * speed;
            double vz = Math.sin(theta) * Math.cos(phi) * speed;

            ParticleBuilder.create(Type.ICE)
                    .pos(pos)
                    .vel(vx, vy, vz)
                    .time(15 + world.rand.nextInt(15))
                    .gravity(true)
                    .spawn(world);
        }
    }

    @Override
    public void writeSpawnData(ByteBuf buffer) {
        super.writeSpawnData(buffer);
        EntityLivingBase target = targetRef != null ? targetRef.get() : null;
        buffer.writeInt(target != null ? target.getEntityId() : -1);
        buffer.writeInt(index);
        buffer.writeInt(total);
    }

    @Override
    public void readSpawnData(ByteBuf buffer) {
        super.readSpawnData(buffer);
        int targetId = buffer.readInt();
        this.index = buffer.readInt();
        this.total = buffer.readInt();
        if (targetId != -1) {
            EntityLivingBase target = (EntityLivingBase) this.world.getEntityByID(targetId);
            if (target != null) this.targetRef = new WeakReference<>(target);
        }
    }

    @Override
    public void shoot(double v, double v1, double v2, float v3, float v4) {

    }

    public Deque<Vec3d> getTrail() {
        return trail;
    }
}