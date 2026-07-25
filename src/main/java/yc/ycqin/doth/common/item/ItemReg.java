package yc.ycqin.doth.common.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class ItemReg {
    public static final CreativeTabs DOTH_TABLE = new CreativeTabs("doth") {
        @Override
        public ItemStack getTabIconItem() {
            return new ItemStack(ITEM_DOTH);
        }
    };

    public static final ItemDoth ITEM_DOTH = new ItemDoth();
    public static final ItemACOH ITEM_ACOH = new ItemACOH();
    public static final ItemRobber ITEM_ROBBER = new ItemRobber();
    public static final BlueCreeperSword BLUE_CREEPER_SWORD = new BlueCreeperSword();

    public static final ItemCushion CUSHION_WHITE = new ItemCushion(EnumDyeColor.WHITE);
    public static final ItemCushion CUSHION_ORANGE = new ItemCushion(EnumDyeColor.ORANGE);
    public static final ItemCushion CUSHION_MAGENTA = new ItemCushion(EnumDyeColor.MAGENTA);
    public static final ItemCushion CUSHION_LIGHT_BLUE = new ItemCushion(EnumDyeColor.LIGHT_BLUE);
    public static final ItemCushion CUSHION_YELLOW = new ItemCushion(EnumDyeColor.YELLOW);
    public static final ItemCushion CUSHION_LIME = new ItemCushion(EnumDyeColor.LIME);
    public static final ItemCushion CUSHION_PINK = new ItemCushion(EnumDyeColor.PINK);
    public static final ItemCushion CUSHION_GRAY = new ItemCushion(EnumDyeColor.GRAY);
    public static final ItemCushion CUSHION_SILVER = new ItemCushion(EnumDyeColor.SILVER);
    public static final ItemCushion CUSHION_CYAN = new ItemCushion(EnumDyeColor.CYAN);
    public static final ItemCushion CUSHION_PURPLE = new ItemCushion(EnumDyeColor.PURPLE);
    public static final ItemCushion CUSHION_BLUE = new ItemCushion(EnumDyeColor.BLUE);
    public static final ItemCushion CUSHION_BROWN = new ItemCushion(EnumDyeColor.BROWN);
    public static final ItemCushion CUSHION_GREEN = new ItemCushion(EnumDyeColor.GREEN);
    public static final ItemCushion CUSHION_RED = new ItemCushion(EnumDyeColor.RED);
    public static final ItemCushion CUSHION_BLACK = new ItemCushion(EnumDyeColor.BLACK);

    public ItemReg() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().registerAll(
                ITEM_DOTH, ITEM_ACOH, ITEM_ROBBER, BLUE_CREEPER_SWORD,
                CUSHION_WHITE, CUSHION_ORANGE, CUSHION_MAGENTA, CUSHION_LIGHT_BLUE,
                CUSHION_YELLOW, CUSHION_LIME, CUSHION_PINK, CUSHION_GRAY,
                CUSHION_SILVER, CUSHION_CYAN, CUSHION_PURPLE, CUSHION_BLUE,
                CUSHION_BROWN, CUSHION_GREEN, CUSHION_RED, CUSHION_BLACK
        );
    }

    public static Item getCushionByColor(EnumDyeColor color) {
        switch (color) {
            case WHITE: return CUSHION_WHITE;
            case ORANGE: return CUSHION_ORANGE;
            case MAGENTA: return CUSHION_MAGENTA;
            case LIGHT_BLUE: return CUSHION_LIGHT_BLUE;
            case YELLOW: return CUSHION_YELLOW;
            case LIME: return CUSHION_LIME;
            case PINK: return CUSHION_PINK;
            case GRAY: return CUSHION_GRAY;
            case SILVER: return CUSHION_SILVER;
            case CYAN: return CUSHION_CYAN;
            case PURPLE: return CUSHION_PURPLE;
            case BLUE: return CUSHION_BLUE;
            case BROWN: return CUSHION_BROWN;
            case GREEN: return CUSHION_GREEN;
            case RED: return CUSHION_RED;
            case BLACK: return CUSHION_BLACK;
            default: return CUSHION_WHITE;
        }
    }
}
