package yc.ycqin.doth.common.potion;

import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = "doth")
public class PotionDisorder extends Potion {

    public static final Potion DISORDER = new PotionDisorder();

    public PotionDisorder() {
        super(false, 0x8844FF); // 紫色
        setRegistryName(new ResourceLocation("doth", "disorder"));
        setPotionName("effect.doth.disorder");
    }

    @SubscribeEvent
    public static void registerPotion(RegistryEvent.Register<Potion> event) {
        event.getRegistry().register(DISORDER);
    }
}