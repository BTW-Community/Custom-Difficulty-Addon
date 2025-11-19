package btw.community.arminias.customdifficulty.mixin;

import btw.AddonHandler;
import btw.BTWAddon;
import btw.community.arminias.customdifficulty.CustomDifficultyAddon;
import btw.world.util.WorldUtils;
import net.minecraft.src.EntityPlayerMP;
import net.minecraft.src.NetServerHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AddonHandler.class)
public class BTWAddonMixin {
    @Inject(method = "serverPlayerConnectionInitialized", at = @At("RETURN"))
    private static void sendDifficultyToClient(NetServerHandler serverHandler, EntityPlayerMP playerMP, CallbackInfo ci) {
        if (serverHandler.mcServer.worldServers[0].worldInfo.getDifficulty() == CustomDifficultyAddon.getInstance().getCustomDifficulty()) {
            WorldUtils.sendPacketToPlayer(serverHandler, CustomDifficultyAddon.createCustomDifficultyPacket(serverHandler.mcServer));
        }
    }
}
