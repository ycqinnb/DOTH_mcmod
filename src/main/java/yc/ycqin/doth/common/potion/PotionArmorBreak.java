package yc.ycqin.doth.common.potion;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AbstractAttributeMap;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.UUID;

@Mod.EventBusSubscriber(modid = "doth")
public class PotionArmorBreak extends Potion {
    public static final PotionArmorBreak INSTANCE = new PotionArmorBreak();
    private static final UUID ARMOR_MODIFIER_UUID = UUID.fromString("ada53b94-a452-4e08-9b27-889dbd61e6d5");
    private static final String MODIFIER_NAME = "ArmorBreakModifier";
    public PotionArmorBreak() {
        super(false, 0x8B5A2B); // 褐色液体颜色
        setRegistryName(new ResourceLocation("doth", "armor_break"));
        setPotionName("effect.doth.armor_break");
    }


    /**
     * 药水效果开始生效时，给实体添加属性修饰符，将护甲值降为0
     */
    @Override
    public void applyAttributesModifiersToEntity(EntityLivingBase entity, AbstractAttributeMap attributeMap, int amplifier) {
        super.applyAttributesModifiersToEntity(entity, attributeMap, amplifier);
        // 获取护甲属性实例
        IAttributeInstance armor = attributeMap.getAttributeInstance(SharedMonsterAttributes.ARMOR);
        if (armor != null) {
            // 移除旧的修饰符，防止重复添加
            armor.removeModifier(ARMOR_MODIFIER_UUID);
            // 获取当前护甲值
            double currentArmor = armor.getAttributeValue();
            // 添加修饰符：将护甲减少到0（减去当前护甲值）
            AttributeModifier modifier = new AttributeModifier(ARMOR_MODIFIER_UUID, MODIFIER_NAME, -currentArmor, 0);
            armor.applyModifier(modifier);
        }
    }

    /**
     * 药水效果结束时，移除修饰符，恢复原有护甲
     */
    @Override
    public void removeAttributesModifiersFromEntity(EntityLivingBase entity, AbstractAttributeMap attributeMap, int amplifier) {
        super.removeAttributesModifiersFromEntity(entity, attributeMap, amplifier);
        IAttributeInstance armor = attributeMap.getAttributeInstance(SharedMonsterAttributes.ARMOR);
        if (armor != null) {
            armor.removeModifier(ARMOR_MODIFIER_UUID);
        }
    }
    @SubscribeEvent
    public static void registerPotion(RegistryEvent.Register<Potion> event) {
        event.getRegistry().register(INSTANCE);
    }
}