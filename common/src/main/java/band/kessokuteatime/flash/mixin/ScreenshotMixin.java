package band.kessokuteatime.flash.mixin;

import band.kessokuteatime.flash.Flash;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;
import java.util.function.Consumer;

@Mixin(Screenshot.class)
public abstract class ScreenshotMixin {
	@Inject(
			method = "grab(Ljava/io/File;Ljava/lang/String;Lcom/mojang/blaze3d/pipeline/RenderTarget;ILjava/util/function/Consumer;)V",
			at = @At("HEAD")
	)
	private static void flash$playShutter(
			File gameDirectory,
			String fileName,
			RenderTarget renderTarget,
			int downscaleFactor,
			Consumer<Component> messageReceiver,
			CallbackInfo ci
	) {
		Flash.playCameraShutter();
	}

	@ModifyArg(
			method = "grab(Ljava/io/File;Ljava/lang/String;Lcom/mojang/blaze3d/pipeline/RenderTarget;ILjava/util/function/Consumer;)V",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/Screenshot;takeScreenshot(Lcom/mojang/blaze3d/pipeline/RenderTarget;ILjava/util/function/Consumer;)V"
			),
			index = 2
	)
	private static Consumer<NativeImage> flash$capture(Consumer<NativeImage> receiver) {
		return image -> {
			Flash.capture(image);
			receiver.accept(image);
		};
	}
}
