package yc.ycqin.doth.client;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;


@SideOnly(Side.CLIENT)
public class DOTHKeyBind {
    public static KeyBinding TOGGLE_MONSTER_PARTS;
    public static KeyBinding TOGGLE_MONSTER_PARTS_TEX;
    public static KeyBinding SHOOT_WORM;
    public static KeyBinding SHOOT_ALAFHA;
    public static KeyBinding SHOOT_NADE;            // 新增
    public static KeyBinding SHOOT_SPINEBALL;       // 新增
    public static KeyBinding SHOOT_LENCIABALL;
    public static KeyBinding KEY_SHOOT_PULLBALL;
    public static KeyBinding SPAWN_ORB_VOID;
    public static KeyBinding SHOOT_FLAM;
    public static KeyBinding TOGGLE_SHADOW;
    public static KeyBinding TOGGLE_SHADOW_KL;
    public static KeyBinding NEURO_LINK;
    public static KeyBinding KIRIN_SKILL;
    public static KeyBinding HEBLU_LB;
    public static KeyBinding KEY_DESCEND;
    public static KeyBinding KEY_DROPTEARS;
    public static KeyBinding KEY_POSE_MENU;
    public static KeyBinding KEY_VOMIT_BLOOD;
    public static KeyBinding DRAGON_SLASH;
    public static KeyBinding KEY_FLESH_PARTICLE;
    public static KeyBinding LATCH_DOTH;
    public static KeyBinding KirinSlash;
    public static KeyBinding Filter;
    public static void register(FMLInitializationEvent event) {
        TOGGLE_MONSTER_PARTS = new KeyBinding("key.toggle_monster_parts", Keyboard.KEY_NONE, "key.categories.doth");
        TOGGLE_MONSTER_PARTS_TEX = new KeyBinding("key.toggle_monster_parts_tex", Keyboard.KEY_NONE, "key.categories.doth");
        SHOOT_WORM = new KeyBinding("key.shoot_worm", Keyboard.KEY_NONE, "key.categories.doth");
        SHOOT_ALAFHA = new KeyBinding("key.shoot_alafha", Keyboard.KEY_NONE, "key.categories.doth");
        SHOOT_NADE = new KeyBinding("key.shoot_nade", Keyboard.KEY_NONE, "key.categories.doth");
        SHOOT_SPINEBALL = new KeyBinding("key.shoot_spineball", Keyboard.KEY_NONE, "key.categories.doth");
        SHOOT_LENCIABALL = new KeyBinding("key.shoot_lenciaball", Keyboard.KEY_NONE, "key.categories.doth");
        KEY_SHOOT_PULLBALL = new KeyBinding("key.shoot_pullball", Keyboard.KEY_NONE, "key.categories.doth");
        SPAWN_ORB_VOID = new KeyBinding("key.spawn_orb_void", Keyboard.KEY_NONE, "key.categories.doth");
        SHOOT_FLAM = new KeyBinding("key.shoot_flam", Keyboard.KEY_NONE, "key.categories.doth");
        TOGGLE_SHADOW = new KeyBinding("key.toggle_shadow", Keyboard.KEY_NONE, "key.categories.doth");
        TOGGLE_SHADOW_KL = new KeyBinding("key.toggle_shadow_kl", Keyboard.KEY_NONE, "key.categories.doth");
        NEURO_LINK = new KeyBinding("key.neuro_link", Keyboard.KEY_NONE, "key.categories.doth");
        KIRIN_SKILL = new KeyBinding("key.kirin_skill", Keyboard.KEY_NONE, "key.categories.doth");
        HEBLU_LB = new KeyBinding("key.heblu_lb", Keyboard.KEY_NONE, "key.categories.doth");
        KEY_DESCEND = new KeyBinding("key.descend", Keyboard.KEY_NONE, "key.categories.doth");
        KEY_DROPTEARS = new KeyBinding("key.droptears", Keyboard.KEY_NONE, "key.categories.doth");
        KEY_POSE_MENU = new KeyBinding("key.pose_menu", Keyboard.KEY_NONE, "key.categories.doth");
        KEY_VOMIT_BLOOD = new KeyBinding("key.vomit_blood", Keyboard.KEY_NONE, "key.categories.doth");
        DRAGON_SLASH = new KeyBinding("key.dragon_slash", Keyboard.KEY_NONE,"key.categories.doth");
        KEY_FLESH_PARTICLE = new KeyBinding("key.flesh_particle", Keyboard.KEY_NONE, "key.categories.doth");
        LATCH_DOTH = new KeyBinding("key.doth.latch", Keyboard.KEY_NONE, "key.categories.doth");
        KirinSlash = new KeyBinding("key.doth.kirinslash", Keyboard.KEY_NONE, "key.categories.doth");
        Filter = new KeyBinding("key.doth.filter", Keyboard.KEY_NONE, "key.categories.doth");
        ClientRegistry.registerKeyBinding(Filter);
        ClientRegistry.registerKeyBinding(KirinSlash);
        ClientRegistry.registerKeyBinding(LATCH_DOTH);
        ClientRegistry.registerKeyBinding(DRAGON_SLASH);
        ClientRegistry.registerKeyBinding(KEY_FLESH_PARTICLE);
        ClientRegistry.registerKeyBinding(KEY_VOMIT_BLOOD);
        ClientRegistry.registerKeyBinding(KEY_POSE_MENU);
        ClientRegistry.registerKeyBinding(KEY_DROPTEARS);
        ClientRegistry.registerKeyBinding(KEY_DESCEND);
        ClientRegistry.registerKeyBinding(HEBLU_LB);
        ClientRegistry.registerKeyBinding(NEURO_LINK);
        ClientRegistry.registerKeyBinding(SHOOT_WORM);
        ClientRegistry.registerKeyBinding(TOGGLE_MONSTER_PARTS_TEX);
        ClientRegistry.registerKeyBinding(TOGGLE_MONSTER_PARTS);
        ClientRegistry.registerKeyBinding(SHOOT_ALAFHA);
        ClientRegistry.registerKeyBinding(SHOOT_NADE);
        ClientRegistry.registerKeyBinding(SHOOT_SPINEBALL);
        ClientRegistry.registerKeyBinding(SHOOT_LENCIABALL);
        ClientRegistry.registerKeyBinding(KEY_SHOOT_PULLBALL);
        ClientRegistry.registerKeyBinding(SPAWN_ORB_VOID);
        ClientRegistry.registerKeyBinding(SHOOT_FLAM);
        ClientRegistry.registerKeyBinding(TOGGLE_SHADOW);
        ClientRegistry.registerKeyBinding(TOGGLE_SHADOW_KL);
        ClientRegistry.registerKeyBinding(KIRIN_SKILL);

        System.out.println("[DOTHKeyBind] Registered key binding");
    }
}
