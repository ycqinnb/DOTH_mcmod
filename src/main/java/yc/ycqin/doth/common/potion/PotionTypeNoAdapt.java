package yc.ycqin.doth.common.potion;

import net.minecraft.init.MobEffects;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionType;
import net.minecraft.util.ResourceLocation;
import com.dhanantry.scapeandrunparasites.init.SRPPotions;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = "doth")
public class PotionTypeNoAdapt extends PotionType {
    public static final PotionType NO_ADAPT = new PotionTypeNoAdapt();
    public PotionTypeNoAdapt() {
        super(
                new PotionEffect(SRPPotions.RES_E, 900, 0),      // 无适应性 45秒 (900 ticks)
                new PotionEffect(MobEffects.WEAKNESS, 1200, 9), // 虚弱十 60秒 (1200 ticks), amplifier 9 = X级
                new PotionEffect(MobEffects.SLOWNESS, 1200, 4), // 缓慢五 60秒, amplifier 4 = V级
                new PotionEffect(PotionArmorBreak.INSTANCE, 900, 9), // 护甲削弱十 45秒, amplifier 9 = X级
                new PotionEffect(PotionDisorder.DISORDER, 900, 9)      // 失调十 45秒
        );
        setRegistryName(new ResourceLocation("doth", "no_adapt"));

    }

    @SubscribeEvent
    public static void registerPotions(RegistryEvent.Register<PotionType> event) {
        event.getRegistry().register(NO_ADAPT);
    }
}
