package yc.ycqin.doth.common.item;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.DOTHMod;
import yc.ycqin.doth.client.render.item.ICosmicRenderItem;
import yc.ycqin.doth.common.skill.KirinSkillHelper;
import yc.ycqin.doth.config.ModConfig;
import yc.ycqin.doth.event.TooltipRenderer;
import yc.ycqin.doth.network.NetworkHandler;
import yc.ycqin.doth.network.SPacketKillNumber;

import java.util.List;

/**
 * 蓝C的小剑剑 —— 超强武器（宇宙星云）
 * 
 * - 左键点击任意实体 → 直接设 isDead=true
 * - 右键 → 10×10 范围内所有非玩家实体 isDead=true
 */
public class BlueCreeperSword extends ItemSword implements ICosmicRenderItem {

    private static final ToolMaterial MATERIAL = ToolMaterial.DIAMOND;

    public BlueCreeperSword() {
        super(MATERIAL);
        setUnlocalizedName("doth.blue_creeper_sword");
        setRegistryName("blue_creeper_sword");
        setCreativeTab(ItemReg.DOTH_TABLE);
    }

    // 无限耐久
    @Override
    public boolean isDamageable() {
        return false;
    }

    @Override
    public int getMaxDamage(ItemStack stack) {
        return 0;
    }

    // ==================== ICosmicRenderItem ====================

    @Override
    @SideOnly(Side.CLIENT)
    public TextureAtlasSprite getMaskTexture(ItemStack stack, net.minecraft.entity.EntityLivingBase player) {
        return Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(
                new ResourceLocation(DOTHMod.MODID, "items/blue_creeper_sword_mask").toString()
        );
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getMaskOpacity(ItemStack stack, net.minecraft.entity.EntityLivingBase player) {
        return 1.0F;
    }

    // ==================== 攻击逻辑 ====================

    /**
     * 左键点击实体 → isDead=true（包括玩家）
     */
    @Override
    public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity entity) {
        if (!player.world.isRemote) {
            if (entity instanceof EntityPlayer){
                return true;
            }
            entity.isDead = true;
        } else {
            TooltipRenderer.showTip("已清除实体："+ entity.getName());
        }
        return true;
    }

    /**
     * 右键 → 10×10 范围内所有非玩家实体 isDead=true
     */
    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        if (!world.isRemote) {
            AxisAlignedBB aabb = player.getEntityBoundingBox().grow(3.0D);
            boolean isSneaking = player.isSneaking(); // 获取潜行状态

            List<Entity> targets = world.getEntitiesWithinAABB(Entity.class, aabb,
                    e -> {
                        // 排除自身、其他玩家以及骑乘的实体
                        if (e == player || e instanceof EntityPlayer || e == player.getRidingEntity()) {
                            return false;
                        }
                        // 如果未潜行，则额外排除展示框和盔甲架
                        if (!isSneaking) {
                            if (e instanceof EntityItemFrame || e instanceof EntityArmorStand) {
                                return false;
                            }
                        }
                        return true;
                    }
            );

            int count = 0;
            for (Entity target : targets) {
                target.isDead = true; // 标记移除
                count++;
            }
            NetworkHandler.INSTANCE.sendTo(new SPacketKillNumber(count), (EntityPlayerMP) player);
        }
        player.setActiveHand(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    // ========== 右键格挡动画 ==========

    @Override
    public net.minecraft.item.EnumAction getItemUseAction(ItemStack stack) {
        return net.minecraft.item.EnumAction.BLOCK;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }
}
