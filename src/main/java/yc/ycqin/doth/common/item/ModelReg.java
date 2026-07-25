package yc.ycqin.doth.common.item;

import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import yc.ycqin.doth.common.block.BlockReg;

public class ModelReg {
    public ModelReg(){
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void registerModels(ModelRegistryEvent event) {
        registerModel(ItemReg.ITEM_DOTH);
        Item itemALTAR_CONTROLLER = Item.getItemFromBlock(BlockReg.ALTAR_CONTROLLER);
        registerModel(itemALTAR_CONTROLLER);
        Item itemBLUE_CREEPER = Item.getItemFromBlock(BlockReg.BLUE_CREEPER_BLOCK);
        registerModel(itemBLUE_CREEPER);
        Item itemRRWSCX = Item.getItemFromBlock(BlockReg.RRWSCX_BLOCK);
        registerModel(itemRRWSCX);
        Item itemGAZE = Item.getItemFromBlock(BlockReg.GAZE_OF_ORIGIN);
        registerModel(itemGAZE);
        // 坐垫 16色物品模型
        registerModel(ItemReg.CUSHION_WHITE);
        registerModel(ItemReg.CUSHION_ORANGE);
        registerModel(ItemReg.CUSHION_MAGENTA);
        registerModel(ItemReg.CUSHION_LIGHT_BLUE);
        registerModel(ItemReg.CUSHION_YELLOW);
        registerModel(ItemReg.CUSHION_LIME);
        registerModel(ItemReg.CUSHION_PINK);
        registerModel(ItemReg.CUSHION_GRAY);
        registerModel(ItemReg.CUSHION_SILVER);
        registerModel(ItemReg.CUSHION_CYAN);
        registerModel(ItemReg.CUSHION_PURPLE);
        registerModel(ItemReg.CUSHION_BLUE);
        registerModel(ItemReg.CUSHION_BROWN);
        registerModel(ItemReg.CUSHION_GREEN);
        registerModel(ItemReg.CUSHION_RED);
        registerModel(ItemReg.CUSHION_BLACK);
        registerModel(ItemReg.ITEM_ACOH);
        registerModel(ItemReg.ITEM_ROBBER);
        registerModel(ItemReg.BLUE_CREEPER_SWORD);
    }

    private void registerModel(Item item) {
        ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
    }
}
