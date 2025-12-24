package btw.community.arminias.customdifficulty;

import btw.community.arminias.customdifficulty.mixin.DifficultyAccessor;
import api.world.difficulty.Difficulty;
import api.world.difficulty.DifficultyParam;
import api.world.difficulty.DifficultyProvider;
import btw.community.arminias.customdifficulty.mixin.DifficultyProviderAccessor;
import btw.world.BTWDifficulties;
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
        for (Class<? extends DifficultyParam<?>> paramClass : DifficultyProviderAccessor.getDefaults().keySet()) {
            if (!params.containsKey(paramClass)) {
                params.put(paramClass, DifficultyProviderAccessor.getDefaults().get(paramClass));
            }
        }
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
        return generateBaseProperties(properties, DifficultyProviderAccessor.getDefaults());
    }

    public static HashMap<String, Object> generateBaseProperties(HashMap<String, Object> properties, HashMap<Class<? extends DifficultyParam<?>>, Object> params) {
        return generateBaseProperties(properties, params, BTWDifficulties.STANDARD);
    }

    public static HashMap<String, Object> generateBaseProperties(HashMap<String, Object> properties, Difficulty difficulty) {
        return generateBaseProperties(properties, DifficultyProviderAccessor.getDefaults(), difficulty);
    }

    public static HashMap<String, Object> generateBaseProperties(HashMap<String, Object> properties, HashMap<Class<? extends DifficultyParam<?>>, Object> defaults, Difficulty difficulty) {
        HashMap<Class<? extends DifficultyParam<?>>, Object> params_difficulty = ((DifficultyAccessor) (Object) difficulty).getParams();
        for (Class<? extends DifficultyParam<?>> paramClass : defaults.keySet()) {
            String key = paramClass.getSimpleName();
            properties.put(key, defaults.get(paramClass));
        }
        for (Class<? extends DifficultyParam<?>> paramClass : params_difficulty.keySet()) {
            String key = paramClass.getSimpleName();
            properties.put(key, params_difficulty.get(paramClass));
        }
        return properties;
    }
}
