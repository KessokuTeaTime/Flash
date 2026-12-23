package band.kessokuteatime.flash;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import org.lwjgl.glfw.GLFW;

public final class Flash {
	public static final String NAME = "Flash";
	public static final String ID = "flash";
	public static final Identifier CAMERA_SHUTTER_ID = id("camera_shutter");
	public static final Identifier KEY_CATEGORY_ID = id("category");
	public static final Identifier SCREENSHOT_TEXTURE_ID = id("screenshot");
	public static final SoundEvent CAMERA_SHUTTER = SoundEvent.createVariableRangeEvent(CAMERA_SHUTTER_ID);

	static final double MIN_WIDTH = 0.764;
	static final double MIN_HEIGHT = 0.672;
	static final double MIN_SCALE = 0.875;
	static final double MIN_SPEED = 0.195;
	static final float BORDER = 1.0F;

	private static final double SHRINK_DURATION_MILLIS = 572.0;
	private static final double DROP_DURATION_MILLIS = 620.0;

	private static KeyMapping clearKey;
	private static DynamicTexture screenshotTexture;
	private static double animationMillis;
	private static long lastUpdateNanos;

	private Flash() {
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(ID, path);
	}

	public static KeyMapping createClearKey(KeyMapping.Category category) {
		return new KeyMapping(
				"key.flash.clear",
				InputConstants.Type.KEYSYM,
				GLFW.GLFW_KEY_LEFT_ALT,
				category
		);
	}

	public static void setClearKey(KeyMapping keyMapping) {
		clearKey = keyMapping;
	}

	public static void playCameraShutter() {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(CAMERA_SHUTTER, 1.0F));
	}

	public static void capture(NativeImage source) {
		NativeImage copy = new NativeImage(source.format(), source.getWidth(), source.getHeight(), false);
		copy.copyFrom(source);
		Minecraft minecraft = Minecraft.getInstance();
		minecraft.schedule(() -> installScreenshot(minecraft, copy));
	}

	public static void tick(Minecraft minecraft) {
		if (clearKey != null && clearKey.consumeClick()) {
			clear(minecraft);
			return;
		}

		advance(minecraft);
	}

	public static Frame frame(Minecraft minecraft) {
		advance(minecraft);
		if (screenshotTexture == null) {
			return null;
		}

		double shrinkProgress = Math.min(animationMillis / SHRINK_DURATION_MILLIS, 1.0);
		double dropProgress = Math.min(animationMillis / DROP_DURATION_MILLIS, 1.0);
		return new Frame(
				easeOutQuint(shrinkProgress),
				easeInExpo(dropProgress),
				screenshotTexture
		);
	}

	private static void installScreenshot(Minecraft minecraft, NativeImage image) {
		DynamicTexture texture = new DynamicTexture(() -> NAME + " screenshot", image);
		minecraft.getTextureManager().register(SCREENSHOT_TEXTURE_ID, texture);
		screenshotTexture = texture;
		animationMillis = 0.0;
		lastUpdateNanos = System.nanoTime();
	}

	private static void advance(Minecraft minecraft) {
		if (screenshotTexture == null) {
			return;
		}

		long now = System.nanoTime();
		if (lastUpdateNanos != 0L) {
			double speed = minecraft.options.keyShift.isDown() ? MIN_SPEED : 1.0;
			animationMillis += (now - lastUpdateNanos) / 1_000_000.0 * speed;
		}
		lastUpdateNanos = now;

		if (animationMillis >= DROP_DURATION_MILLIS) {
			clear(minecraft);
		}
	}

	private static void clear(Minecraft minecraft) {
		if (screenshotTexture != null) {
			minecraft.getTextureManager().release(SCREENSHOT_TEXTURE_ID);
			screenshotTexture = null;
		}
		animationMillis = 0.0;
		lastUpdateNanos = 0L;
	}

	private static double easeOutQuint(double progress) {
		double inverse = 1.0 - progress;
		return 1.0 - inverse * inverse * inverse * inverse * inverse;
	}

	private static double easeInExpo(double progress) {
		return progress == 0.0 ? 0.0 : Math.pow(2.0, 10.0 * progress - 10.0);
	}

	public record Frame(double shrink, double drop, DynamicTexture texture) {
	}
}
