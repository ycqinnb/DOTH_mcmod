package yc.ycqin.doth.common.recipe;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * 祭坛合成配方。
 *
 * 一次最多 6 种材料（每种材料指定数量），消耗血液后产出物品。
 * 配方内容由 config/doth_altar_recipes.json 配置。
 *
 * 注意：物品以"注册名字符串"存储，ItemStack 采用懒解析（注册表在 mod 的
 * preInit 阶段还没填完，此时直接查注册表会全部失败，必须用到时再解析）。
 */
public class AltarRecipe {

    /** 单条材料需求：物品注册名 + meta + 数量 */
    public static class Ingredient {
        /** 物品注册名，如 "minecraft:clock" */
        public final String itemName;
        /** 需要 meta，32767 / -1 表示任意 */
        public final int meta;
        /** 需要多少个 */
        public final int count;

        private ItemStack cachedStack; // 懒解析缓存（null = 未解析）

        public Ingredient(String itemName, int meta, int count) {
            this.itemName = itemName;
            this.meta = meta;
            this.count = Math.max(1, count);
        }

        /** 懒解析：首次访问时从注册表取物品；注册名错误或注册表未就绪时返回 EMPTY */
        public ItemStack getStack() {
            if (cachedStack == null) {
                Item item = Item.REGISTRY.getObject(new ResourceLocation(itemName));
                cachedStack = (item == null) ? ItemStack.EMPTY : new ItemStack(item, 1, meta);
            }
            return cachedStack;
        }

        /** 该材料是否解析成功（物品存在） */
        public boolean isResolved() {
            return !getStack().isEmpty();
        }

        /** 判断槽位里的物品是否满足该材料需求（数量要够） */
        public boolean matches(ItemStack other) {
            if (other == null || other.isEmpty()) return false;
            ItemStack s = getStack();
            if (s.isEmpty() || !other.getItem().equals(s.getItem())) return false;
            int needMeta = s.getMetadata();
            if (needMeta != 32767 && needMeta != other.getMetadata()) return false;
            return other.getCount() >= count;
        }
    }

    /** 材料列表（1 ~ 6 种） */
    public final List<Ingredient> inputs = new ArrayList<>();
    /** 消耗血液量（mb） */
    public int bloodCost = 1000;
    /** 转换耗时（tick，默认 80 = 4 秒） */
    public int durationTicks = 80;

    private final String outputName;
    private final int outputMeta;
    private final int outputCount;
    private final NBTTagCompound outputNbt; // 产出 NBT（可空）
    private ItemStack cachedOutput; // 懒解析缓存

    public AltarRecipe(List<Ingredient> inputs, String outputName, int outputMeta, int outputCount,
                       int bloodCost, int durationTicks) {
        this(inputs, outputName, outputMeta, outputCount, null, bloodCost, durationTicks);
    }

    public AltarRecipe(List<Ingredient> inputs, String outputName, int outputMeta, int outputCount,
                       NBTTagCompound outputNbt, int bloodCost, int durationTicks) {
        if (inputs != null) this.inputs.addAll(inputs);
        this.outputName = outputName;
        this.outputMeta = outputMeta;
        this.outputCount = Math.max(1, outputCount);
        this.outputNbt = outputNbt != null ? outputNbt.copy() : null;
        this.bloodCost = Math.max(1, bloodCost);
        this.durationTicks = Math.max(1, durationTicks);
    }

    /** 懒解析产出物品（含 NBT） */
    public ItemStack getOutput() {
        if (cachedOutput == null) {
            Item item = Item.REGISTRY.getObject(new ResourceLocation(outputName));
            if (item == null) {
                cachedOutput = ItemStack.EMPTY;
            } else {
                cachedOutput = new ItemStack(item, outputCount, outputMeta);
                if (outputNbt != null) {
                    cachedOutput.setTagCompound(outputNbt.copy());
                }
            }
        }
        return cachedOutput;
    }

    /** 产出是否解析成功 */
    public boolean isResolved() {
        return !getOutput().isEmpty();
    }

    /** 产出注册名（用于日志/调试） */
    public String getOutputName() {
        return outputName;
    }

    /** 产出 meta */
    public int getOutputMeta() {
        return outputMeta;
    }

    /** 产出数量 */
    public int getOutputCount() {
        return outputCount;
    }

    /** 产出 NBT（可空） */
    public NBTTagCompound getOutputNbt() {
        return outputNbt;
    }

    /** 全部材料与产出是否都能解析 */
    public boolean isFullyResolved() {
        if (!isResolved()) return false;
        for (Ingredient ing : inputs) {
            if (!ing.isResolved()) return false;
        }
        return true;
    }
}
