package btw.community.arminias.customdifficulty;

import btw.community.arminias.customdifficulty.mixin.DifficultyAccessor;
import btw.world.util.difficulty.Difficulties;
import btw.world.util.difficulty.Difficulty;
import btw.world.util.difficulty.DifficultyParam;
import btw.world.util.difficulty.DifficultyProvider;
import net.minecraft.src.ResourceLocation;
import org.lwjgl.Sys;

import java.util.HashMap;

public class DifficultyGenerator {

    public static Difficulty generateDifficulty(HashMap<String, Object> properties) {
        Difficulty custom = DifficultyProvider.getBuilder(new ResourceLocation("customdiff:custom")).build();
        applyParams(properties, custom);
        return custom;
    }

    public static void applyParams(HashMap<String, Object> properties, Difficulty custom) {
        HashMap<Class<? extends DifficultyParam<?>>, Object> params = ((DifficultyAccessor) (Object) custom).getParams();
        for (String key : properties.keySet()) {
            try {
                Class<? extends DifficultyParam<?>> paramClass = params.keySet().stream()
                        .filter(c -> c.getSimpleName().equalsIgnoreCase(key))
                        .findFirst()
                        .orElseThrow(() -> new IllegalArgumentException("No DifficultyParam found for key: " + key));
                params.put(paramClass, properties.get(key));
            } catch (Exception e) {
                System.err.println("Error setting difficulty parameter: " + key);
                e.printStackTrace();
            }
        }
    }

    public static HashMap<String, Object> generateBaseProperties(HashMap<String, Object> properties) {
        return generateBaseProperties(properties, Difficulties.STANDARD);
    }

    public static HashMap<String, Object> generateBaseProperties(HashMap<String, Object> properties, Difficulty difficulty) {
        HashMap<Class<? extends DifficultyParam<?>>, Object> params = ((DifficultyAccessor) (Object) difficulty).getParams();
        for (Class<? extends DifficultyParam<?>> paramClass : params.keySet()) {
            String key = paramClass.getSimpleName();
            properties.put(key, params.get(paramClass));
        }
        return properties;
    }
}
