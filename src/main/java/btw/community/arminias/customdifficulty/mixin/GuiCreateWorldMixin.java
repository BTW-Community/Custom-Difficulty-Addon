package btw.community.arminias.customdifficulty.mixin;

import btw.community.arminias.customdifficulty.CustomDifficultyAddon;
import btw.world.util.difficulty.Difficulties;
import net.minecraft.src.GuiButton;
import net.minecraft.src.GuiCreateWorld;
import net.minecraft.src.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiCreateWorld.class)
public class GuiCreateWorldMixin extends GuiScreen {
    @Unique
    private GuiButton customizeDifficultyButton;

    @Shadow private int difficultyID;

    @Shadow private boolean moreOptions;

    @Inject(method = "initGui", at = @At(value = "INVOKE", target = "Lnet/minecraft/src/GuiButton;<init>(IIIIILjava/lang/String;)V", ordinal = 0))
    private void initGuiInject(CallbackInfo ci) {
        this.customizeDifficultyButton = new GuiButton(539, this.width / 2 + 155, 100, 20, 20, "+");
        this.buttonList.add(this.customizeDifficultyButton);
    }

    @Inject(method = "actionPerformed", at = @At(value = "FIELD", target = "Lbtw/world/util/difficulty/Difficulties;DIFFICULTY_LIST:Ljava/util/ArrayList;", remap = false, ordinal = 2))
    private void actionPerformedInject(GuiButton par1GuiButton, CallbackInfo ci) {
        if (this.difficultyID >= Difficulties.DIFFICULTY_LIST.size()) {
            this.difficultyID = 0;
        }
    }

    @Inject(method = "actionPerformed", at = @At("RETURN"))
    private void onCustomizeDifficultyButtonClicked(GuiButton par1GuiButton, CallbackInfo ci) {
        if (par1GuiButton.enabled && this.customizeDifficultyButton.id == par1GuiButton.id) {
            CustomDifficultyAddon.getInstance().openCustomDifficultyScreen(this);
        }
    }

    @Inject(method = {"updateButtonText", "func_82288_a"}, at = @At("RETURN"))
    private void updateButtonTextInject(CallbackInfo ci) {
        this.customizeDifficultyButton.drawButton =
                Difficulties.DIFFICULTY_LIST.get(this.difficultyID) == CustomDifficultyAddon.getInstance().getCustomDifficulty() && !this.moreOptions;
    }
}
