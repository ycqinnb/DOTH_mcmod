package yc.ycqin.doth.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import yc.ycqin.doth.DOTHMod;
import yc.ycqin.doth.client.render.block.IBlockCosmicRenderer;
import yc.ycqin.doth.common.item.ItemReg;

import javax.annotation.Nullable;

/**
 * BlueCreeper 方块 —— 六个面全部渲染宇宙星云效果。
 *
 * 方块本体用 JSON 模型正常渲染（chunk 管线），
 * TESR 在此基础上叠加 cosmic shader 实现流光星云。
 *
 * 要让你的任何方块接入此效果，只需：
 * 1. implements ITileEntityProvider, IBlockCosmicRenderer
 * 2. createNewTileEntity() 返回 new TileEntityCosmic()
 */
public class BlockBlueCreeper extends Block implements ITileEntityProvider, IBlockCosmicRenderer {

    public BlockBlueCreeper() {
        super(Material.IRON);
        setRegistryName("blue_creeper_block");
        setUnlocalizedName("doth.blue_creeper_block");
        setCreativeTab(ItemReg.DOTH_TABLE);
        setHardness(5.0F);
        setResistance(2000.0F);
        setLightLevel(0.6F);
    }

    // ---- TileEntity（TESR 锚点，不存数据） ----
    @Override
    public boolean hasTileEntity(IBlockState state) { return true; }

    @Nullable
    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityCosmic();
    }

    // 正常方块，不透明满立方体
    @Override
    public boolean isOpaqueCube(IBlockState state) { return true; }
    @Override
    public boolean isFullCube(IBlockState state) { return true; }

    // ---- IBlockCosmicRenderer ----
    // mask 纹理决定星云效果在每个面上的覆盖区域。
    // 使用 white_smooth（纯白）→ 六个面全部满覆盖。
    // 如果要做局部覆盖，换成类似 blue_creeper_sword_mask 那样的带透明通道的纹理。
    @Override
    @SideOnly(Side.CLIENT)
    public TextureAtlasSprite getMaskTexture(IBlockState state) {
        return Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(
                new ResourceLocation(DOTHMod.MODID, "blocks/white_smooth").toString()
        );
    }

    @Override
    @SideOnly(Side.CLIENT)
    public float getMaskOpacity(IBlockState state) {
        return 1.0F;
    }
}
