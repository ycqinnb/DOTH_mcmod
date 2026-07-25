package yc.ycqin.doth.common.entity;

import electroblob.wizardry.entity.projectile.EntityIceShard;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import yc.ycqin.doth.client.particle.ParticleIceMagic;

public class EntityIceMagicCircle extends Entity {

    private BlockPos targetPos;
    private EntityLivingBase caster;
    private int totalLifetime;
    private int age = 0;

    // 法阵参数
    private static final double HEIGHT_OFFSET = 14.0;      // 目标上方高度
    private static final int SPAWN_INTERVAL = 5;          // 每5 tick生成一批
    private static final int SPAWN_COUNT = 2;             // 每批生成2个冰碎片
    private static final float RADIUS_SMALL = 2.5F;       // 小环半径
    private static final float RADIUS_BIG = 4.5F;         // 大环半径

    public EntityIceMagicCircle(World world) {
        super(world);
        this.setSize(0.01F, 0.01F); // 不可碰撞
    }

    public EntityIceMagicCircle(World world, BlockPos target, EntityLivingBase caster, int duration) {
        this(world);
        this.targetPos = target;
        this.caster = caster;
        this.totalLifetime = duration;
        // 设置位置在目标上方
        double x = target.getX() + 0.5;
        double z = target.getZ() + 0.5;
        double y = target.getY() + HEIGHT_OFFSET;
        this.setPosition(x, y, z);
    }

    @Override
    protected void entityInit() {
        // 不需要数据同步
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        if (!world.isRemote) {
            // ----- 服务器逻辑 -----
            if (age >= totalLifetime) {
                setDead();
                return;
            }
            age++;

            if (age % SPAWN_INTERVAL == 0) {
                spawnIceShards();
            }
        }
    }

    /**
     * 生成一批冰碎片，从法阵上方随机位置下落
     */
    private void spawnIceShards() {
        for (int i = 0; i < SPAWN_COUNT; i++) {
            double angle = world.rand.nextDouble() * Math.PI * 2;
            double dist = world.rand.nextDouble() * RADIUS_BIG;
            double offsetX = Math.cos(angle) * dist;
            double offsetZ = Math.sin(angle) * dist;

            double posX = this.posX + offsetX;
            double posZ = this.posZ + offsetZ;
            double posY = this.posY + 1.0 + world.rand.nextDouble() * 2.0; // 法阵上方

            EntityIceShard shard = new EntityIceShardOP(world);
            shard.setPosition(posX, posY, posZ);

            // 速度：主要向下，带随机水平偏移
            double motionX = (world.rand.nextDouble() - 0.5) * 0.3;
            double motionZ = (world.rand.nextDouble() - 0.5) * 0.3;
            double motionY = -0.6 - world.rand.nextDouble() * 0.5;
            shard.motionX = motionX;
            shard.motionY = motionY;
            shard.motionZ = motionZ;

            // 设置施法者（用于伤害来源）
            if (caster != null) {
                shard.setCaster(caster);
            }

            world.spawnEntity(shard);
        }
    }


    // ---- 必要的NBT方法（虽然我们不需要保存，但以防万一） ----
    @Override
    protected void readEntityFromNBT(NBTTagCompound compound) {
        // 可读取存储的数据
    }

    @Override
    protected void writeEntityToNBT(NBTTagCompound compound) {
        // 可写入存储数据
    }
}
