package zone.rong.mixinbooter;

import java.util.List;

public interface IEarlyMixinLoader {
    List<String> getMixinConfigs();

    default boolean shouldMixinConfigQueue(Context context) {
        return this.shouldMixinConfigQueue(context.mixinConfig());
    }

    default boolean shouldMixinConfigQueue(String mixinConfig) {
        return true;
    }

    default void onMixinConfigQueued(Context context) {
        this.onMixinConfigQueued(context.mixinConfig());
    }

    default void onMixinConfigQueued(String mixinConfig) {
    }
}