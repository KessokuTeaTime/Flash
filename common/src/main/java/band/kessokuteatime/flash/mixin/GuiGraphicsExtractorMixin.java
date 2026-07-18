package band.kessokuteatime.flash.mixin;

import band.kessokuteatime.flash.FlashRenderer;
import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin {
	@Inject(method = "applyCursor", at = @At("HEAD"))
	private void flash$renderScreenshot(Window window, CallbackInfo ci) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.level != null && minecraft.gui.screen() == null) {
			FlashRenderer.render((GuiGraphicsExtractor) (Object) this);
		}
	}
}
