package btw.community.arminias.customdifficulty.mixin;

import api.world.difficulty.Difficulty;
import api.world.difficulty.DifficultyParam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.HashMap;

@Mixin(Difficulty.class)
public interface DifficultyAccessor {
    @Accessor(remap = false)
    HashMap<Class<? extends DifficultyParam<?>>, Object> getParams();
}
