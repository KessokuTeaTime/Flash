package band.kessokuteatime.flash;

import band.kessokuteatime.flash.mixin.GuiGraphicsExtractorAccessor;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public final class FlashRenderer {
	private FlashRenderer() {
	}

	public static void render(GuiGraphicsExtractor graphics) {
		Minecraft minecraft = Minecraft.getInstance();
		Flash.Frame frame = Flash.frame(minecraft);
		if (frame == null) {
			return;
		}

		float guiWidth = graphics.guiWidth();
		float guiHeight = graphics.guiHeight();
		float animatedHeight = guiHeight * (float) (1.0 + 1.4 * frame.drop());
		float topWidth = guiWidth;
		float bottomWidth = guiWidth * (float) Mth.lerp(frame.shrink(), 1.0, Flash.MIN_WIDTH);
		float topHeight = animatedHeight * (float) Mth.lerp(frame.shrink(), 1.0, Flash.MIN_HEIGHT);
		float scale = (float) Mth.lerp(frame.shrink(), 1.0, Flash.MIN_SCALE);
		float centerX = guiWidth / 2.0F;
		float centerY = guiHeight / 2.0F + animatedHeight * (float) frame.drop();

		Quad border = quad(
				centerX,
				centerY,
				scale,
				topWidth + Flash.BORDER * 2.0F,
				bottomWidth + Flash.BORDER * 2.0F,
				-topHeight / 2.0F - Flash.BORDER,
				animatedHeight / 2.0F + Flash.BORDER
		);
		Quad screenshot = quad(
				centerX,
				centerY,
				scale,
				topWidth,
				bottomWidth,
				-topHeight / 2.0F,
				animatedHeight / 2.0F
		);

		GuiRenderState renderState = ((GuiGraphicsExtractorAccessor) graphics).flash$getGuiRenderState();
		renderState.addGuiElement(new ColoredQuadRenderState(border, borderColor(minecraft)));
		renderState.addGuiElement(new TexturedQuadRenderState(
				screenshot,
				TextureSetup.singleTexture(frame.texture().getTextureView(), frame.texture().getSampler())
		));
	}

	private static int borderColor(Minecraft minecraft) {
		int skyColor = ARGB.colorFromVector3f(
				minecraft.gameRenderer.gameRenderState().levelRenderState.skyRenderState.skyColor
		);
		float brightness = Math.max(
				ARGB.redFloat(skyColor),
				Math.max(ARGB.greenFloat(skyColor), ARGB.blueFloat(skyColor))
		);
		return ARGB.setBrightness(skyColor, 1.0F - brightness);
	}

	private static Quad quad(
			float centerX,
			float centerY,
			float scale,
			float topWidth,
			float bottomWidth,
			float top,
			float bottom
	) {
		float topLeftX = centerX - topWidth * scale / 2.0F;
		float topRightX = centerX + topWidth * scale / 2.0F;
		float bottomLeftX = centerX - bottomWidth * scale / 2.0F;
		float bottomRightX = centerX + bottomWidth * scale / 2.0F;
		float topY = centerY + top * scale;
		float bottomY = centerY + bottom * scale;
		return new Quad(
				topLeftX,
				topY,
				bottomLeftX,
				bottomY,
				bottomRightX,
				bottomY,
				topRightX,
				topY,
				bounds(topLeftX, topY, bottomLeftX, bottomY, bottomRightX, topRightX)
		);
	}

	private static ScreenRectangle bounds(
			float topLeftX,
			float topY,
			float bottomLeftX,
			float bottomY,
			float bottomRightX,
			float topRightX
	) {
		int left = Mth.floor(Math.min(topLeftX, bottomLeftX));
		int top = Mth.floor(topY);
		int right = Mth.ceil(Math.max(topRightX, bottomRightX));
		int bottom = Mth.ceil(bottomY);
		return new ScreenRectangle(left, top, right - left, bottom - top);
	}

	private record Quad(
			float topLeftX,
			float topLeftY,
			float bottomLeftX,
			float bottomLeftY,
			float bottomRightX,
			float bottomRightY,
			float topRightX,
			float topRightY,
			ScreenRectangle bounds
	) {
	}

	private record ColoredQuadRenderState(Quad quad, int color) implements GuiElementRenderState {
		@Override
		public void buildVertices(VertexConsumer vertices) {
			coloredVertex(vertices, quad.topLeftX(), quad.topLeftY(), color);
			coloredVertex(vertices, quad.bottomLeftX(), quad.bottomLeftY(), color);
			coloredVertex(vertices, quad.bottomRightX(), quad.bottomRightY(), color);
			coloredVertex(vertices, quad.topRightX(), quad.topRightY(), color);
		}

		@Override
		public RenderPipeline pipeline() {
			return RenderPipelines.GUI;
		}

		@Override
		public TextureSetup textureSetup() {
			return TextureSetup.noTexture();
		}

		@Override
		public ScreenRectangle scissorArea() {
			return null;
		}

		@Override
		public ScreenRectangle bounds() {
			return quad.bounds();
		}
	}

	private record TexturedQuadRenderState(Quad quad, TextureSetup textureSetup) implements GuiElementRenderState {
		@Override
		public void buildVertices(VertexConsumer vertices) {
			texturedVertex(vertices, quad.topLeftX(), quad.topLeftY(), 0.0F, 0.0F);
			texturedVertex(vertices, quad.bottomLeftX(), quad.bottomLeftY(), 0.0F, 1.0F);
			texturedVertex(vertices, quad.bottomRightX(), quad.bottomRightY(), 1.0F, 1.0F);
			texturedVertex(vertices, quad.topRightX(), quad.topRightY(), 1.0F, 0.0F);
		}

		@Override
		public RenderPipeline pipeline() {
			return RenderPipelines.GUI_TEXTURED;
		}

		@Override
		public ScreenRectangle scissorArea() {
			return null;
		}

		@Override
		public ScreenRectangle bounds() {
			return quad.bounds();
		}
	}

	private static void coloredVertex(VertexConsumer vertices, float x, float y, int color) {
		vertices.addVertex(x, y, 0.0F).setColor(color);
	}

	private static void texturedVertex(VertexConsumer vertices, float x, float y, float u, float v) {
		vertices.addVertex(x, y, 0.0F).setUv(u, v).setColor(-1);
	}
}
