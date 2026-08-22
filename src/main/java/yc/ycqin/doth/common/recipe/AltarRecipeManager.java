package yc.ycqin.doth.common.recipe;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagString;
import net.minecraftforge.items.IItemHandler;

import java.io.File;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * 祭坛配方管理器：从 config/doth_altar_recipes.json 加载/保存配方，
 * 并提供配方匹配、材料消耗等功能。JEI 也直接读取这里的配方列表。
 */
public class AltarRecipeManager {

    private static final List<AltarRecipe> RECIPES = new ArrayList<>();
    /** 祭坛血槽容量（mb），可在配置文件里调整 */
    public static int tankCapacity = 20000;
    /** 每个槽位最多放多少个（每种物品可放多个） */
    public static int maxItemsPerSlot = 64;
    /** 配方配置文件（load 时记录，保存时使用） */
    private static File configFile;

    public static List<AltarRecipe> getRecipes() {
        return RECIPES;
    }

    /** 用新列表整体替换当前配方（配方编辑器使用） */
    public static void replaceRecipes(List<AltarRecipe> recipes) {
        RECIPES.clear();
        if (recipes != null) RECIPES.addAll(recipes);
    }

    /** 把当前配方保存回配置文件（配方编辑器使用）。保存后自动重新加载解析。 */
    public static boolean save() {
        if (configFile == null) return false;
        try {
            if (configFile.getParentFile() != null) configFile.getParentFile().mkdirs();
            JsonObject root = new JsonObject();
            root.addProperty("tankCapacity", tankCapacity);
            root.addProperty("maxItemsPerSlot", maxItemsPerSlot);
            JsonArray arr = new JsonArray();
            for (AltarRecipe r : RECIPES) {
                JsonObject ro = new JsonObject();
                JsonArray ins = new JsonArray();
                for (AltarRecipe.Ingredient ing : r.inputs) {
                    JsonObject io = new JsonObject();
                    io.addProperty("item", ing.itemName);
                    io.addProperty("meta", ing.meta);
                    io.addProperty("count", ing.count);
                    ins.add(io);
                }
                ro.add("inputs", ins);
                JsonObject oo = new JsonObject();
                oo.addProperty("item", r.getOutputName());
                oo.addProperty("meta", r.getOutputMeta());
                oo.addProperty("count", r.getOutputCount());
                if (r.getOutputNbt() != null) {
                    oo.add("nbt", nbtToJson(r.getOutputNbt())); // 产出 NBT
                }
                ro.add("output", oo);
                ro.addProperty("bloodCost", r.bloodCost);
                ro.addProperty("durationTicks", r.durationTicks);
                arr.add(ro);
            }
            root.add("recipes", arr);
            try (Writer w = Files.newBufferedWriter(configFile.toPath(), StandardCharsets.UTF_8)) {
                w.write(new GsonBuilder().setPrettyPrinting().create().toJson(root));
            }
            load(configFile); // 保存后重新加载解析，游戏内立即生效
            return true;
        } catch (Exception e) {
            System.err.println("[DOTH] 祭坛配方保存失败: " + e);
            return false;
        }
    }

    /** 从配置文件加载配方；文件不存在则生成默认配方文件；解析失败则备份并重置 */
    public static void load(File file) {
        RECIPES.clear();
        if (file == null) return;
        configFile = file;
        if (!file.exists()) {
            saveDefaults(file);
        }
        if (!parseFile(file)) {
            // 配置文件损坏（例如手改坏了 JSON）：备份后重置为默认配方
            System.err.println("[DOTH] 祭坛配方解析失败，备份损坏文件并重置为默认配方");
            try {
                File bak = new File(file.getParentFile(), file.getName() + ".bak");
                Files.move(file.toPath(), bak.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {}
            saveDefaults(file);
            parseFile(file);
        }
        System.out.println("[DOTH] 祭坛配方已加载 " + RECIPES.size() + " 条");
    }

    /** 解析配方文件，成功返回 true */
    private static boolean parseFile(File file) {
        try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            JsonObject root = new JsonParser().parse(reader).getAsJsonObject();
            if (root.has("tankCapacity")) {
                tankCapacity = Math.max(1000, root.get("tankCapacity").getAsInt());
            }
            if (root.has("maxItemsPerSlot")) {
                maxItemsPerSlot = Math.max(1, Math.min(64, root.get("maxItemsPerSlot").getAsInt()));
            }
            JsonArray arr = root.has("recipes") ? root.getAsJsonArray("recipes") : new JsonArray();
            for (JsonElement el : arr) {
                AltarRecipe r = parseRecipe(el.getAsJsonObject());
                if (r != null) RECIPES.add(r);
            }
            return true;
        } catch (Exception e) {
            System.err.println("[DOTH] 祭坛配方解析失败: " + e);
            RECIPES.clear();
            return false;
        }
    }

    private static AltarRecipe parseRecipe(JsonObject obj) {
        try {
            List<AltarRecipe.Ingredient> inputs = new ArrayList<>();
            if (obj.has("inputs")) {
                JsonArray ins = obj.getAsJsonArray("inputs");
                if (ins.size() < 1 || ins.size() > 6) return null; // 1~6 种材料
                for (JsonElement e : ins) {
                    JsonObject io = e.getAsJsonObject();
                    if (!io.has("item")) return null;
                    String name = io.get("item").getAsString();
                    if (name.isEmpty()) return null;
                    int meta = io.has("meta") ? io.get("meta").getAsInt() : 0;
                    if (meta < 0) meta = 32767;
                    int count = io.has("count") ? Math.max(1, io.get("count").getAsInt()) : 1;
                    inputs.add(new AltarRecipe.Ingredient(name, meta, count));
                }
            } else {
                return null;
            }
            if (!obj.has("output") || !obj.getAsJsonObject("output").has("item")) return null;
            JsonObject out = obj.getAsJsonObject("output");
            String outName = out.get("item").getAsString();
            if (outName.isEmpty()) return null;
            int outMeta = out.has("meta") ? out.get("meta").getAsInt() : 0;
            int outCount = out.has("count") ? Math.max(1, out.get("count").getAsInt()) : 1;
            NBTTagCompound outNbt = null;
            if (out.has("nbt") && out.get("nbt").isJsonObject()) {
                NBTBase n = jsonToNbt(out.get("nbt"));
                if (n instanceof NBTTagCompound) outNbt = (NBTTagCompound) n;
            }
            int bloodCost = obj.has("bloodCost") ? Math.max(1, obj.get("bloodCost").getAsInt()) : 1000;
            int durationTicks = obj.has("durationTicks") ? Math.max(1, obj.get("durationTicks").getAsInt()) : 80;
            return new AltarRecipe(inputs, outName, outMeta, outCount, outNbt, bloodCost, durationTicks);
        } catch (Exception e) {
            System.err.println("[DOTH] 祭坛配方条目解析失败: " + e);
            return null;
        }
    }

    /**
     * 强制解析所有配方（触发 Item.REGISTRY 查询）。
     * 注册表未就绪时调用（如 preInit）解析会失败，之后注册表就绪再调用即可成功。
     * 返回解析成功的配方数；解析失败的会在日志里提示（通常是注册名写错）。
     */
    public static int ensureResolved() {
        int ok = 0;
        for (AltarRecipe r : RECIPES) {
            if (r.isFullyResolved()) {
                ok++;
            } else {
                System.err.println("[DOTH] 祭坛配方物品解析失败（检查注册名是否正确）: " + describe(r));
            }
        }
        return ok;
    }

    private static String describe(AltarRecipe r) {
        StringBuilder sb = new StringBuilder();
        for (AltarRecipe.Ingredient ing : r.inputs) {
            if (sb.length() > 0) sb.append(" + ");
            sb.append(ing.count).append("x ").append(ing.itemName);
        }
        sb.append(" -> ").append(r.getOutputName());
        return sb.toString();
    }

    /**
     * 在祭坛 6 个槽位中查找命中的配方（每种材料各占一个槽位，不重复占用）。
     * 多个配方同时匹配时，选消耗材料总量最多的那个（更精确，避免小配方抢先）。
     */
    public static AltarRecipe findRecipe(IItemHandler inventory) {
        AltarRecipe best = null;
        int bestTotal = -1;
        for (AltarRecipe recipe : RECIPES) {
            int total = matchTotal(inventory, recipe);
            if (total > bestTotal) {
                bestTotal = total;
                best = recipe;
            }
        }
        return best;
    }

    /** 配方完全匹配返回消耗总数量，否则返回 -1 */
    private static int matchTotal(IItemHandler inventory, AltarRecipe recipe) {
        boolean[] used = new boolean[inventory.getSlots()];
        int total = 0;
        for (AltarRecipe.Ingredient ing : recipe.inputs) {
            boolean found = false;
            for (int s = 0; s < inventory.getSlots(); s++) {
                if (used[s]) continue;
                if (ing.matches(inventory.getStackInSlot(s))) {
                    used[s] = true;
                    found = true;
                    total += ing.count;
                    break;
                }
            }
            if (!found) return -1;
        }
        return total;
    }

    /** 按配方消耗材料（从对应槽位扣除指定数量） */
    public static void consumeInputs(IItemHandler inventory, AltarRecipe recipe) {
        boolean[] used = new boolean[inventory.getSlots()];
        for (AltarRecipe.Ingredient ing : recipe.inputs) {
            for (int s = 0; s < inventory.getSlots(); s++) {
                if (used[s]) continue;
                if (ing.matches(inventory.getStackInSlot(s))) {
                    inventory.extractItem(s, ing.count, false);
                    used[s] = true;
                    break;
                }
            }
        }
    }

    // ==================== NBT <-> JSON 通用转换 ====================

    /** NBTTagCompound -> JSON 对象（保存配方时用） */
    private static JsonElement nbtToJson(NBTBase tag) {
        if (tag instanceof NBTTagCompound) {
            JsonObject obj = new JsonObject();
            NBTTagCompound c = (NBTTagCompound) tag;
            for (String key : c.getKeySet()) {
                obj.add(key, nbtToJson(c.getTag(key)));
            }
            return obj;
        }
        if (tag instanceof NBTTagString) return new JsonPrimitive(((NBTTagString) tag).getString());
        if (tag instanceof NBTTagByte) {
            byte b = ((NBTTagByte) tag).getByte();
            // 0/1 存成布尔更直观，读回时仍是 byte
            if (b == 0 || b == 1) return new JsonPrimitive(b == 1);
            return new JsonPrimitive(b & 0xFF);
        }
        if (tag instanceof NBTTagShort) return new JsonPrimitive(((NBTTagShort) tag).getShort());
        if (tag instanceof NBTTagInt) return new JsonPrimitive(((NBTTagInt) tag).getInt());
        if (tag instanceof NBTTagLong) return new JsonPrimitive(((NBTTagLong) tag).getLong());
        if (tag instanceof NBTTagFloat) return new JsonPrimitive(((NBTTagFloat) tag).getFloat());
        if (tag instanceof NBTTagDouble) return new JsonPrimitive(((NBTTagDouble) tag).getDouble());
        if (tag instanceof NBTTagByteArray) {
            JsonArray a = new JsonArray();
            for (byte b : ((NBTTagByteArray) tag).getByteArray()) a.add(new JsonPrimitive(b & 0xFF));
            return a;
        }
        if (tag instanceof NBTTagIntArray) {
            JsonArray a = new JsonArray();
            for (int i : ((NBTTagIntArray) tag).getIntArray()) a.add(new JsonPrimitive(i));
            return a;
        }
        if (tag instanceof NBTTagList) {
            JsonArray a = new JsonArray();
            NBTTagList list = (NBTTagList) tag;
            for (int i = 0; i < list.tagCount(); i++) a.add(nbtToJson(list.get(i)));
            return a;
        }
        return new JsonPrimitive(tag.toString());
    }

    /** JSON 元素 -> NBT（加载配方时用） */
    private static NBTBase jsonToNbt(JsonElement el) {
        if (el == null || el.isJsonNull()) return new NBTTagByte((byte) 0);
        if (el.isJsonObject()) {
            NBTTagCompound c = new NBTTagCompound();
            for (java.util.Map.Entry<String, JsonElement> e : el.getAsJsonObject().entrySet()) {
                c.setTag(e.getKey(), jsonToNbt(e.getValue()));
            }
            return c;
        }
        if (el.isJsonArray()) {
            NBTTagList list = new NBTTagList();
            for (JsonElement e : el.getAsJsonArray()) list.appendTag(jsonToNbt(e));
            return list;
        }
        JsonPrimitive p = el.getAsJsonPrimitive();
        if (p.isBoolean()) return new NBTTagByte((byte) (p.getAsBoolean() ? 1 : 0));
        if (p.isNumber()) {
            double d = p.getAsDouble();
            if (d == Math.floor(d) && !Double.isInfinite(d)) {
                long l = p.getAsLong();
                if (l >= Integer.MIN_VALUE && l <= Integer.MAX_VALUE) return new NBTTagInt((int) l);
                return new NBTTagLong(l);
            }
            return new NBTTagDouble(d);
        }
        return new NBTTagString(p.getAsString());
    }

    /** 生成默认配方配置文件（注意：JSON 字符串内部的换行必须转义为 \n） */
    private static void saveDefaults(File file) {
        try {
            if (file.getParentFile() != null) file.getParentFile().mkdirs();
            String json = "{\n"
                    + "  \"_comment\": \"祭坛合成配方配置。\\n"
                    + "   - tankCapacity   : 血槽容量(mb)\\n"
                    + "   - maxItemsPerSlot: 每种物品在祭坛里最多放多少个(1-64)\\n"
                    + "   - recipes        : 配方列表，每条配方最多 6 种材料，每种材料可多个\\n"
                    + "     inputs   : 材料数组 [ {item:\"modid:物品注册名\", meta:0, count:数量} ]，meta 为 -1 表示任意\\n"
                    + "     output   : 产出 {item:\"...\", meta:0, count:数量, nbt:{...}}，nbt 可选，与游戏内物品 NBT 一致\\n"
                    + "     bloodCost: 消耗血液量(mb)\\n"
                    + "     durationTicks: 转换耗时(tick)，1 秒 = 20 tick，缺省 80\\n"
                    + "  注意：材料最多 6 种，不要超过；物品注册名错误会导致该配方被跳过\",\n"
                    + "  \"tankCapacity\": 20000,\n"
                    + "  \"maxItemsPerSlot\": 64,\n"
                    + "  \"recipes\": [\n"
                    + "    {\n"
                    + "      \"_comment\": \"时钟 -> 末日时钟(Doomsday Clock)\",\n"
                    + "      \"inputs\": [ { \"item\": \"minecraft:clock\", \"meta\": 0, \"count\": 1 } ],\n"
                    + "      \"output\": { \"item\": \"srparasites:evclock\", \"meta\": 0, \"count\": 1 },\n"
                    + "      \"bloodCost\": 1000,\n"
                    + "      \"durationTicks\": 80\n"
                    + "    },\n"
                    + "    {\n"
                    + "      \"_comment\": \"书 -> 复仇之书(The Book of Vengeance)\",\n"
                    + "      \"inputs\": [ { \"item\": \"minecraft:book\", \"meta\": 0, \"count\": 1 } ],\n"
                    + "      \"output\": { \"item\": \"srparasites:book_of_vengeance\", \"meta\": 0, \"count\": 1 },\n"
                    + "      \"bloodCost\": 1000,\n"
                    + "      \"durationTicks\": 80\n"
                    + "    },\n"
                    + "    {\n"
                    + "      \"_comment\": \"示例：3 个时钟 + 2 本书 -> 2 个末日时钟，改完保存重启生效\",\n"
                    + "      \"inputs\": [\n"
                    + "        { \"item\": \"minecraft:clock\", \"meta\": 0, \"count\": 3 },\n"
                    + "        { \"item\": \"minecraft:book\", \"meta\": 0, \"count\": 2 }\n"
                    + "      ],\n"
                    + "      \"output\": { \"item\": \"srparasites:evclock\", \"meta\": 0, \"count\": 2 },\n"
                    + "      \"bloodCost\": 2000,\n"
                    + "      \"durationTicks\": 120\n"
                    + "    }\n"
                    + "  ]\n"
                    + "}\n";
            try (Writer w = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
                w.write(json);
            }
        } catch (IOException e) {
            System.err.println("[DOTH] 祭坛配方默认配置写入失败: " + e);
        }
    }
}
