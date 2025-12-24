package btw.community.arminias.customdifficulty.mixin;

import btw.community.arminias.customdifficulty.LoggingMinecraftServer;
import btw.world.BTWDifficulties;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Environment(EnvType.CLIENT)
@Mixin(BTWDifficulties.class)
public class BTWDifficultiesMixin {
    @Redirect(method = "getDifficultyFromID", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;getServer()Lnet/minecraft/server/MinecraftServer;"))
    private static MinecraftServer redirectGetServer() {
        MinecraftServer server = MinecraftServer.getServer();
        if (server == null) {
            server = new LoggingMinecraftServer();
        }
        return server;
    }

}
