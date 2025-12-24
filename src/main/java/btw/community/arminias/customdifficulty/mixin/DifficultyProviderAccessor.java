package btw.community.arminias.customdifficulty.mixin;

import api.world.difficulty.DifficultyParam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.HashMap;

@Mixin(api.world.difficulty.DifficultyProvider.class)
public interface DifficultyProviderAccessor {
    @Accessor(remap = false)
    static HashMap<Class<? extends DifficultyParam<?>>, Object> getDefaults() {
        throw new UnsupportedOperationException();
    }
}
