package dev.blade.utils;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.Arrays;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.TextureSetup;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

/** Growable coloured quad list that is submitted to the GUI as a single batched element. */
final class Mesh {
	private float[] xy = new float[256];
	private int[] colors = new int[128];
	private int count;

	void clear() {
		count = 0;
	}

	boolean isEmpty() {
		return count == 0;
	}

	void vertex(float x, float y, int color) {
		if (count == colors.length) {
			xy = Arrays.copyOf(xy, xy.length * 2);
			colors = Arrays.copyOf(colors, colors.length * 2);
		}
		xy[count * 2] = x;
		xy[count * 2 + 1] = y;
		colors[count++] = color;
	}

	State build(Matrix3x2fc pose, ScreenRect scissor) {
		float minX = Float.MAX_VALUE;
		float minY = Float.MAX_VALUE;
		float maxX = -Float.MAX_VALUE;
		float maxY = -Float.MAX_VALUE;
		for (int i = 0; i < count; i++) {
			float px = xy[i * 2];
			float py = xy[i * 2 + 1];
			float x = pose.m00() * px + pose.m10() * py + pose.m20();
			float y = pose.m01() * px + pose.m11() * py + pose.m21();
			minX = Math.min(minX, x);
			minY = Math.min(minY, y);
			maxX = Math.max(maxX, x);
			maxY = Math.max(maxY, y);
		}
		int left = (int) Math.floor(minX);
		int top = (int) Math.floor(minY);
		ScreenRect bounds = new ScreenRect(left, top, (int) Math.ceil(maxX) - left, (int) Math.ceil(maxY) - top);
		if (scissor != null) {
			bounds = scissor.intersection(bounds);
		}
		return bounds == null ? null
			: new State(new Matrix3x2f(pose), Arrays.copyOf(xy, count * 2), Arrays.copyOf(colors, count), scissor, bounds);
	}

	record State(Matrix3x2fc pose, float[] xy, int[] colors, ScreenRect scissorArea, ScreenRect bounds) implements SimpleGuiElementRenderState {
		@Override
		public void setupVertices(VertexConsumer vertices) {
			for (int i = 0; i < colors.length; i++) {
				vertices.vertex(pose, xy[i * 2], xy[i * 2 + 1]).color(colors[i]);
			}
		}

		@Override
		public RenderPipeline pipeline() {
			return RenderPipelines.GUI;
		}

		@Override
		public TextureSetup textureSetup() {
			return TextureSetup.empty();
		}
	}
}
