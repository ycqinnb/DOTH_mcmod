package yc.ycqin.doth.common.entity;

import com.dhanantry.scapeandrunparasites.client.particle.ParticleSpawner;
import com.dhanantry.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.dhanantry.scapeandrunparasites.entity.ai.misc.EntityPStationary;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import com.dhanantry.scapeandrunparasites.init.SRPSounds;
import com.dhanantry.scapeandrunparasites.util.ParasiteEventEntity;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfig;
import com.dhanantry.scapeandrunparasites.util.config.SRPConfigSystems;
import com.google.common.base.Optional;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.entity.*;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.MobEffects;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import yc.ycqin.doth.common.entity.ai.EntityAILatchAttackDOTH;

public class EntityLatchDOTH extends EntityPConditionalMalleableDOTH implements IProjectile {
    public static final DataParameter<Boolean> RETRACTING = EntityDataManager.createKey(EntityLatchDOTH.class, DataSerializers.BOOLEAN);
    public static final DataParameter<Float> MIN_DISTANCE = EntityDataManager.createKey(EntityLatchDOTH.class, DataSerializers.FLOAT);
    public static final DataParameter<Integer> VICTIM_ID = EntityDataManager.createKey(EntityLatchDOTH.class, DataSerializers.VARINT);
    public static final DataParameter<Optional<UUID>> OWNER_UUID = EntityDataManager.createKey(EntityLatchDOTH.class, DataSerializers.OPTIONAL_UNIQUE_ID);
    public static final float MAW_POS = 0.6F;
    public static final int NUM_SEGMENTS = 10;
    private static final boolean ENABLED = true;
    private static final double THROW_POWER = 1.75D;
    private static final double THROW_POWER_SNEAKING = 3.0D;
    public int giveEffectsCooldown;
    @Nullable
    private EntityPlayer ownerCached;
    @Nullable
    private EntityLivingBase victim;
    private byte tier;
    int unboundTicks;


    public EntityLatchDOTH(World worldIn) {
        this(worldIn, (EntityPlayer)null);
    }

    public EntityLatchDOTH(World worldIn, @Nullable EntityPlayer owner) {
        super(worldIn);
        this.unboundTicks = 0;
        this.setOwner(owner);
        this.damageCap = 0;
        if (owner != null) {
            for(PotionEffect effect : owner.getActivePotionEffects()) {
                this.addPotionEffect(new PotionEffect(effect));
            }
            this.setPositionAndUpdate(owner.posX, owner.posY + (double)owner.getEyeHeight(), owner.posZ);
            this.tier = (byte)LatchParasiteHelper.getBloom(owner);
            int attrmulti = Math.max(0, this.tier - 1);
            this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue((5.0D + (double)attrmulti * 2.0D) * (double)SRPConfig.globalHealthMultiplier);
            this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue((5.0D + (double)attrmulti * 2.0D) * (double)SRPConfig.globalDamageMultiplier);
            this.setHealth(this.getMaxHealth());
            this.damageCap = this.tier;
            this.canAdapt = this.tier > 1;
        }
        this.setNoGravity(false);
        this.setSize(0.25F, 0.25F);
        this.type = 5;
        this.MiniDamage = (float)1.0D;
        this.experienceValue = 0;
        this.valueEvDeath = 0;
        this.setMallFields(this.tier);
        this.canD = false;
        this.giveEffectsCooldown = 20;
    }

    public int canBeStored() {
        return 999;
    }

    public void applyEntityCollision(@Nonnull Entity entityIn) {
    }

    protected void collideWithNearbyEntities() {
    }

    public void fall(float distance, float damageMultiplier) {
    }

    @Nullable
    public EntityPlayer getOwner() {
        Optional<UUID> uuid = this.getOwnerUUID();
        if (!uuid.isPresent()) {
            this.ownerCached = null;
            return null;
        } else {
            if (this.ownerCached != null && !this.ownerCached.getPersistentID().equals(uuid.get())) {
                this.ownerCached = null;
            }

            if (this.ownerCached == null) {
                this.ownerCached = this.world.getPlayerEntityByUUID(uuid.get());
            }

            return this.ownerCached;
        }
    }

    public void setOwner(@Nullable EntityPlayer owner) {
        this.ownerCached = owner;
        if (owner != null) {
            this.setOwnerUUID(owner.getPersistentID());
            ILatchParasitePlayer pp = LatchCapabilityHandler.get(owner);
            if (pp != null) {
                pp.setLatch(this);
            }
        } else {
            this.setOwnerUUID((UUID)null);
        }
    }

    protected void applyEntityAttributes() {
        super.applyEntityAttributes();
        this.getEntityAttribute(SharedMonsterAttributes.MAX_HEALTH).setBaseValue(5.0D * (double)SRPConfig.globalHealthMultiplier);
        this.getEntityAttribute(SharedMonsterAttributes.ARMOR).setBaseValue(0.0D * (double)SRPConfig.globalArmorMultiplier);
        this.getEntityAttribute(SharedMonsterAttributes.ARMOR_TOUGHNESS).setBaseValue(0.0D);
        this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).setBaseValue(0.0D);
        this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).setBaseValue(0.0D);
        this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(5.0D * (double)SRPConfig.globalDamageMultiplier);
        this.getEntityAttribute(SharedMonsterAttributes.KNOCKBACK_RESISTANCE).setBaseValue(0.0D);
    }

    public int getParasiteIDRegister() {
        return 300;
    }

    protected void initEntityAI() {
        super.initEntityAI();
        this.tasks.addTask(0, new EntityAILatchAttackDOTH(this));
    }

    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(RETRACTING, false);
        this.dataManager.register(MIN_DISTANCE, 10.0F);
        this.dataManager.register(VICTIM_ID, -1);
        this.dataManager.register(OWNER_UUID, Optional.absent());
    }

    private void setMinDistance(float minDistance) {
        this.dataManager.set(MIN_DISTANCE, minDistance);
    }

    private float getMinDistance() {
        return this.dataManager.get(MIN_DISTANCE);
    }

    private void setOwnerUUID(@Nullable UUID uuid) {
        this.dataManager.set(OWNER_UUID, uuid == null ? Optional.absent() : Optional.of(uuid));
    }

    private Optional<UUID> getOwnerUUID() {
        return this.dataManager.get(OWNER_UUID);
    }

    public void readEntityFromNBT(@Nonnull NBTTagCompound compound) {
        super.readEntityFromNBT(compound);
        this.setRetracting(compound.getBoolean("retracting"));
        this.tier = compound.getByte("tier");
        this.setOwnerUUID(compound.getUniqueId("owner"));
    }

    public void writeEntityToNBT(@Nonnull NBTTagCompound compound) {
        super.writeEntityToNBT(compound);
        compound.setBoolean("retracting", this.isRetracting());
        compound.setByte("tier", this.tier);
        Optional<UUID> own = this.getOwnerUUID();
        if (own.isPresent()) {
            compound.setUniqueId("owner", own.get());
        }
    }

    public void shoot(Entity shooter, float pitch, float yaw, float pitchOffset, float velocity, float inaccuracy) {
        float xVel = -MathHelper.sin(yaw * 0.017453292F) * MathHelper.cos(pitch * 0.017453292F);
        float yVel = -MathHelper.sin((pitch + pitchOffset) * 0.017453292F);
        float zVel = MathHelper.cos(yaw * 0.017453292F) * MathHelper.cos(pitch * 0.017453292F);
        this.setThrowableHeading((double)xVel, (double)yVel, (double)zVel, velocity, inaccuracy);
        this.addVelocity(shooter.motionX, !shooter.onGround ? shooter.motionY : 0.0D, shooter.motionZ);
        if (!shooter.onGround) {
            this.motionY += shooter.motionY;
        }
    }

    public void shoot(float velocity) {
        EntityPlayer owner = this.getOwner();
        if (owner != null) {
            this.shoot(owner, owner.rotationPitch, owner.rotationYaw, 0.0F, velocity, 0.0F);
        }
    }

    public void setThrowableHeading(double x, double y, double z, float velocity, float inaccuracy) {
        this.motionX = x * (double)velocity;
        this.motionY = y * (double)velocity;
        this.motionZ = z * (double)velocity;
    }

    public void retract() {
        if (!this.isRetracting()) {
            this.setRetracting(true);
            this.setVictim((EntityLivingBase)null);
            this.particleStatus((byte)6);
        }
    }

    public void onDeath(@Nonnull DamageSource cause) {
        super.onDeath(cause);
        if (this.isDead && this.getOwner() != null) {
            ILatchParasitePlayer pp = LatchCapabilityHandler.get(this.getOwner());
            if (pp != null && this.equals(pp.getLatch())) {
                pp.setHideCooldown(100);
            }
        }
    }

    public boolean attackEntityFrom(DamageSource source, float amount) {
        if (source == DamageSource.OUT_OF_WORLD) {
            return false;
        } else {
            return super.attackEntityFrom(source, amount);
        }
    }

    public void handleStatusUpdate(byte id) {
        if (id == 6) {
            for(int i = 0; i <= 5; ++i) {
                this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 0, 0);
            }
        } else if (id == 7) {
            for(int i = 0; i <= 5; ++i) {
                this.spawnParticles(EnumParticleTypes.EXPLOSION_LARGE);
            }
        } else {
            super.handleStatusUpdate(id);
        }
    }

    public void spawnParticles(EnumParticleTypes particleType) {
        EntityPlayer owner = this.getOwner();
        if (owner == null) {
            super.spawnParticles(particleType);
        } else {
            Vec3d start = this.getPositionVector().addVector(0.0D, (double)(this.height / 2.0F), 0.0D);
            Vec3d end = owner.getPositionVector().addVector(0.0D, (double)(owner.height * 0.6F), 0.0D);
            Vec3d step = end.subtract(start).scale(0.1D);
            double dx = this.rand.nextGaussian() * 0.02D;
            double dy = this.rand.nextGaussian() * 0.02D;
            double dz = this.rand.nextGaussian() * 0.02D;

            for(int i = 0; i < 10; ++i) {
                this.world.spawnParticle(particleType,
                    start.x + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
                    start.y + (double)(this.rand.nextFloat() * this.height),
                    start.z + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
                    dx, dy, dz);
                start = start.add(step);
            }
        }
    }

    public void spawnParticles(SRPEnumParticle particleType, int r, int g, int b) {
        EntityPlayer owner = this.getOwner();
        if (owner == null) {
            super.spawnParticles(particleType, r, g, b);
        } else {
            Vec3d start = this.getPositionVector().addVector(0.0D, (double)(this.height / 2.0F), 0.0D);
            Vec3d end = owner.getPositionVector().addVector(0.0D, (double)(owner.height * 0.6F), 0.0D);
            Vec3d step = end.subtract(start).scale(0.1D);
            double dx = this.rand.nextGaussian() * 0.02D;
            double dy = this.rand.nextGaussian() * 0.02D;
            double dz = this.rand.nextGaussian() * 0.02D;

            for(int i = 0; i < 10; ++i) {
                ParticleSpawner.spawnParticle(particleType,
                    start.x + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
                    start.y + (double)(this.rand.nextFloat() * this.height),
                    start.z + (double)(this.rand.nextFloat() * this.width * 2.0F) - (double)this.width,
                    dx, dy, dz, r, g, b);
                start = start.add(step);
            }
        }
    }

    private void setRetracting(boolean retracting) {
        this.dataManager.set(RETRACTING, retracting);
    }

    @Override
    public boolean attackEntityAsMob(@Nonnull Entity entityIn) {
        if (entityIn instanceof EntityLivingBase && LatchParasiteHelper.forceUnhide((EntityLivingBase)entityIn)) {
            return false;
        } else {
            boolean flag = super.attackEntityAsMob(entityIn);
            this.setAttackCooldownAni(10);
            EntityPlayer owner = this.getOwner();
            ILatchParasitePlayer pp = LatchCapabilityHandler.get(owner);
            if (!flag || !(entityIn instanceof EntityLivingBase)) {
                return false;
            } else {
                EntityLivingBase target = (EntityLivingBase)entityIn;
                if (owner != null && pp != null && pp.isParasite()) {
                    LatchXPHelper.setAttackingPlayer(target, owner);
                    LatchParasiteHelper.inflictCOTH(owner, target, false);
                } else if (this.rand.nextDouble() < (double)SRPConfigSystems.cothInfected) {
                    if (!target.isPotionActive(SRPPotions.COTH_E)) {
                        if (target.isPotionActive(SRPPotions.EPEL_E)) {
                            if (this.rand.nextDouble() >= 0.2D) {
                                target.addPotionEffect(new PotionEffect(SRPPotions.COTH_E, 3600, 0, false, false));
                            }
                        } else {
                            target.addPotionEffect(new PotionEffect(SRPPotions.COTH_E, 3600, 0, false, false));
                        }
                    }
                }

                return flag;
            }
        }
    }

    public void onKillEntity(@Nonnull EntityLivingBase entityLivingIn) {
        if (this.getOwner() != null && !this.world.isRemote && SRPConfigSystems.useEvolution) {
            LatchParasiteHelper.processKillAddPoints(this.getOwner(), entityLivingIn);
            PotionEffect eff = this.getOwner().getActivePotionEffect(SRPPotions.PIVOT_E);
            int multi = eff != null ? SRPConfigSystems.pivotPointMultiplier * (eff.getAmplifier() + 1) : 1;
            LatchParasiteHelper.addKillsOnPlayerBehalf(this.getPosition(), this.getOwner(), multi * SRPConfigSystems.valueKill, this.world);
        }

        if (!entityLivingIn.isPotionActive(SRPPotions.COTH_E)) {
            entityLivingIn.addPotionEffect(new PotionEffect(SRPPotions.COTH_E, 3600, 0, false, false));
        }

        if (true && this.rand.nextDouble() <= 0.5D) {
            NBTTagCompound tags = entityLivingIn.getEntityData();
            Optional<UUID> u = this.getOwnerUUID();
            if (u.isPresent()) {
                tags.setUniqueId("manager", u.get());
            }

            ParasiteEventEntity.convertEntity(entityLivingIn, entityLivingIn.getEntityData(), true, SRPConfigSystems.COTHVictimParasite);
        }

        this.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 80, 0, false, false));
        this.setVictim((EntityLivingBase)null);
    }

    public void onUpdate() {
        super.onUpdate();
        EntityPlayer owner = this.getOwner();
        this.setKillC(0.0D);
        if (!this.world.isRemote && !ENABLED) {
            this.setDead();
            return;
        } else {
            if ((owner == null || !owner.isEntityAlive()) && this.unboundTicks++ > 20 && !this.world.isRemote) {
                this.setDead();
                return;
            }

            if (owner != null) {
                this.setGlowing(owner.isGlowing());
            }

            ILatchParasitePlayer pp = LatchCapabilityHandler.get(owner);
            if (pp == null) {
                return;
            } else {
                if (!this.world.isRemote) {
                    if (pp.getBloom() < 1) {
                        this.setDead();
                        return;
                    }

                    int attrmulti = Math.max(0, this.tier - 1);
                    double attackDamage = (5.0D + (double)attrmulti * 2.0D) * (double)SRPConfig.globalDamageMultiplier;
                    double playerDamage = owner.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).getBaseValue();
                    this.getEntityAttribute(SharedMonsterAttributes.ATTACK_DAMAGE).setBaseValue(Math.max(attackDamage, playerDamage));
                }

                if (!this.isRetracting() && (double)this.getDistance(owner) > 15.0D) {
                    this.retract();
                }

                if (this.world.isRemote) {
                    pp.setJawOpenAnimTime(20);
                    this.syncVictim();
                } else if (this.isBeingRidden()) {
                    owner.setFire(2);
                }

                if (pp.getLatch() != this) {
                    if (pp.getLatch() == null) {
                        pp.setLatch(this);
                    } else {
                        this.setOwner((EntityPlayer)null);
                        return;
                    }
                }

                if (LatchMathHelper.isBadPosition(this.victim) || LatchMathHelper.isBadPosition(this)) {
                    if (this.victim != null) {
                        this.victim.setPositionAndUpdate(owner.posX, owner.posY, owner.posZ);
                    }

                    this.setPositionAndUpdate(owner.posX, owner.posY, owner.posZ);
                }

                if (this.isRetracting()) {
                    this.selfExplode();
                } else if (this.victim != null) {
                    if (this.getDistanceSq(this.victim) > 4096.0D || !this.world.isBlockLoaded(this.victim.getPosition())) {
                        this.retract();
                        this.selfExplode();
                        return;
                    }

                    if (!this.world.isRemote) {
                        this.setMinDistance((float)(owner.isSneaking() ? 3.0D : 6.5D));
                    }

                    this.motionX = 0.0D;
                    this.motionY = 0.0D;
                    this.motionZ = 0.0D;
                    this.prevDistanceWalkedModified = this.distanceWalkedModified;
                    this.prevPosX = this.posX;
                    this.prevPosY = this.posY;
                    this.prevPosZ = this.posZ;
                    this.prevRotationPitch = this.rotationPitch;
                    this.prevRotationYaw = this.rotationYaw;
                    this.setPositionAndUpdate(this.victim.posX, this.victim.posY + (double)(this.victim.height * 0.6F), this.victim.posZ);
                    this.moveOwner();
                    if (!this.world.isRemote) {
                        if (!(this.victim instanceof EntityPStationary)) {
                            this.moveVictim();
                        }

                        if (this.giveEffectsCooldown > 0) {
                            --this.giveEffectsCooldown;
                            return;
                        }

                        if (this.ticksExisted % 40 == 0 && LatchParasiteHelper.isParasite(this.victim)) {
                            if (this.victim.isEntityAlive()) {
                                this.victim.addPotionEffect(new PotionEffect(MobEffects.REGENERATION, 41, 0, false, true));
                                this.victim.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 41, pp.getBloom() - 1, false, true));
                            }
                        }
                    } else if (this.victim instanceof EntityPlayer) {
                        this.moveVictim();
                    }
                }
            }
        }
    }

    public boolean isDead() {
        return super.isDead || this.isRetracting() || this.getVictim() != null;
    }

    public void despawnEntity() {
        if (!this.isRetracting()) {
            super.despawnEntity();
        }
    }

    private void syncVictim() {
        int id = this.dataManager.get(VICTIM_ID);
        if (id == -1) {
            this.setVictim((EntityLivingBase)null);
        } else if (this.victim == null || this.victim.getEntityId() != id) {
            Entity ent = this.world.getEntityByID(id);
            if (ent == null) {
                this.setVictim((EntityLivingBase)null);
            }

            if (ent instanceof EntityLivingBase) {
                this.setVictim((EntityLivingBase)ent);
            }
        }
    }

    public boolean isRetracting() {
        return this.dataManager.get(RETRACTING);
    }

    private void moveOwner() {
        double minDistance = (double)this.getMinDistance();
        EntityPlayer owner = this.getOwner();
        if (owner != null) {
            if (this.victim != null && this.victim.getRidingEntity() == owner) {
                return;
            }

            double distance = (double)this.getDistance(owner);
            if (distance >= minDistance) {
                Vec3d moveVec = (new Vec3d(this.posX - owner.posX, this.posY - owner.posY, this.posZ - owner.posZ)).normalize().scale(0.001D * (distance - minDistance));
                if (!LatchMathHelper.isBadPosition(moveVec)) {
                    if (moveVec.y > 0.0D) {
                        owner.fallDistance = 0.0F;
                    }

                    owner.addVelocity(moveVec.x, moveVec.y, moveVec.z);
                }
            }
        }
    }

    private void moveVictim() {
        double minDistance = (double)this.getMinDistance();
        EntityPlayer owner = this.getOwner();
        if (owner != null) {
            if (this.victim == null) {
                return;
            }

            if (this.victim.getRidingEntity() == owner) {
                return;
            }

            double distance = (double)this.getDistance(owner);
            if (distance >= minDistance) {
                Vec3d moveVec = (new Vec3d(this.posX - owner.posX, this.posY - owner.posY, this.posZ - owner.posZ)).normalize().scale(-0.5D * (distance - minDistance));
                if (!LatchMathHelper.isBadPosition(moveVec)) {
                    this.victim.fallDistance = 0.0F;
                    this.victim.addVelocity(moveVec.x, moveVec.y, moveVec.z);
                    this.victim.velocityChanged = true;
                }
            }
        }
    }

    @Nullable
    public EntityLivingBase getVictim() {
        return this.victim;
    }

    public void setVictim(@Nullable EntityLivingBase victim) {
        this.victim = victim;
        if (this.victim == null) {
            this.setAttackTarget((EntityLivingBase)null);
        }

        this.dataManager.set(VICTIM_ID, this.victim == null ? -1 : this.victim.getEntityId());
    }

    @Nullable
    public static EntityLatchDOTH getFromWorld(World world, int id) {
        Entity entity = world.getEntityByID(id);
        if (entity instanceof EntityLatchDOTH) {
            return (EntityLatchDOTH)entity;
        } else {
            return null;
        }
    }

    public void setDead() {
        EntityPlayer owner = this.getOwner();
        if (owner != null) {
            ILatchParasitePlayer pp = LatchCapabilityHandler.get(owner);
            if (pp != null && pp.getLatch() == this) {
                pp.setLatch((EntityLatchDOTH)null);
                pp.setJawOpenAnimTime(0);
            }
        }

        this.setOwner((EntityPlayer)null);
        super.setDead();
    }

    protected SoundEvent getHurtSound(@Nonnull DamageSource source) {
        return SRPSounds.ADAPTATION_P;
    }

    protected SoundEvent getDeathSound() {
        return SRPSounds.MUDO_DEATH;
    }

    public boolean shouldPhase() {
        return this.isRetracting();
    }

    @Override
    public World getWorld() {
        return null;
    }

    @Override
    public boolean attackEntityFromPart(MultiPartEntityPart multiPartEntityPart, DamageSource damageSource, float v) {
        return false;
    }

    @Override
    public void shoot(double v, double v1, double v2, float v3, float v4) {

    }
}
