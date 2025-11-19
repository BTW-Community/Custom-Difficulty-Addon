package btw.community.arminias.customdifficulty.mixin;

import btw.world.util.difficulty.Difficulty;
import btw.world.util.difficulty.DifficultyParam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.HashMap;

@Mixin(Difficulty.class)
public interface DifficultyAccessor {
    @Accessor(remap = false)
    HashMap<Class<? extends DifficultyParam<?>>, Object> getParams();
}
