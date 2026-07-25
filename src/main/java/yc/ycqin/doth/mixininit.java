package yc.ycqin.doth;

import org.spongepowered.asm.mixin.Mixins;
import zone.rong.mixinbooter.MixinLoader;

@MixinLoader
public class mixininit {
    public mixininit(){
        Mixins.addConfiguration("mixins.doth.json");
    }
}
