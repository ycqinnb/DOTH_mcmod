package yc.ycqin.doth.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.EntityRenderer;

import java.lang.reflect.Field;

public class ReflectionHelper {
    private static Field lightmapColorsField;

    static {
        try {
            lightmapColorsField = EntityRenderer.class.getDeclaredField("field_78504_Q");
            lightmapColorsField.setAccessible(true);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
    }

    public static int[] getLightmapColors() {
        if (lightmapColorsField == null) return null;
        try {
            EntityRenderer renderer = Minecraft.getMinecraft().entityRenderer;
            return (int[]) lightmapColorsField.get(renderer);
        } catch (IllegalAccessException e) {
            e.printStackTrace();
            return null;
        }
    }
}
