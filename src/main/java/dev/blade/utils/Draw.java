package dev.blade.utils;

import dev.blade.mixin.DrawContextAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.item.ItemStack;
import org.joml.Matrix3x2fStack;

/**
 * Anti-aliased 2D drawing on top of {@link DrawContext}. Shapes are tessellated with a one-pixel feathered edge and go
 * through the vanilla GUI pipeline, so they batch normally and need no custom shaders.
 */
public final class Draw {
	private static final Mesh MESH = new Mesh();
	private static final float CAP_HEIGHT = 0.727f;
	private static final float ICON_BASELINE = 0.5f;
	/** Inter size whose cap height matches the vanilla font. */
	private static final float MC_FONT_SIZE = 10f;

	public final DrawContext ctx;
	private final Matrix3x2fStack matrices;
	private final float guiScale;
	/** Multiplied into every colour; items and skins are unaffected. */
	public float alpha = 1;

	private float gx;
	private float gy;
	private float gw;
	private float gh;
	private int colorA;
	private int colorB;
	private boolean vertical;

	public Draw(DrawContext ctx) {
		this.ctx = ctx;
		this.matrices = ctx.getMatrices();
		this.guiScale = MinecraftClient.getInstance().getWindow().getScaleFactor();
	}

	// Transform

	public void push() {
		matrices.pushMatrix();
	}

	public void pop() {
		matrices.popMatrix();
	}

	public void translate(float x, float y) {
		matrices.translate(x, y);
	}

	public void scale(float s) {
		matrices.scale(s, s);
	}

	/** Physical pixels per local unit. */
	public float px() {
		return guiScale * (float) Math.hypot(matrices.m00(), matrices.m01());
	}

	public void scissor(float x, float y, float w, float h) {
		ctx.enableScissor((int) Math.floor(x), (int) Math.floor(y), (int) Math.ceil(x + w), (int) Math.ceil(y + h));
	}

	public void endScissor() {
		ctx.disableScissor();
	}

	// Shapes

	private void paint(int color) {
		colorA = colorB = Colors.mulAlpha(color, alpha);
	}

	private void paint(float x, float y, float w, float h, int a, int b, boolean vertical) {
		gx = x;
		gy = y;
		gw = w;
		gh = h;
		colorA = Colors.mulAlpha(a, alpha);
		colorB = Colors.mulAlpha(b, alpha);
		this.vertical = vertical;
	}

	private int colorAt(float x, float y) {
		return colorA == colorB ? colorA : Colors.lerp(colorA, colorB, vertical ? (y - gy) / gh : (x - gx) / gw);
	}

	private boolean invisible() {
		return Colors.alpha(colorA) == 0 && Colors.alpha(colorB) == 0;
	}

	private void submit() {
		if (!MESH.isEmpty()) {
			ScreenRect scissor = ctx.scissorStack.peekLast();
			Mesh.State state = MESH.build(matrices, scissor);
			if (state != null) {
				((DrawContextAccessor) ctx).blade$state().addSimpleElement(state);
			}
			MESH.clear();
		}
	}

	private void quad(float x, float y, float w, float h) {
		if (w > 0 && h > 0 && !invisible()) {
			MESH.vertex(x, y, colorAt(x, y));
			MESH.vertex(x, y + h, colorAt(x, y + h));
			MESH.vertex(x + w, y + h, colorAt(x + w, y + h));
			MESH.vertex(x + w, y, colorAt(x + w, y));
			submit();
		}
	}

	public void rect(float x, float y, float w, float h, int color) {
		paint(color);
		quad(x, y, w, h);
	}

	public void gradient(float x, float y, float w, float h, int from, int to, boolean vertical) {
		paint(x, y, w, h, from, to, vertical);
		quad(x, y, w, h);
	}

	public void round(float x, float y, float w, float h, float r, int color) {
		paint(color);
		fillRound(x, y, w, h, r);
	}

	public void roundGradient(float x, float y, float w, float h, float r, int from, int to, boolean vertical) {
		paint(x, y, w, h, from, to, vertical);
		fillRound(x, y, w, h, r);
	}

	public void circle(float cx, float cy, float r, int color) {
		round(cx - r, cy - r, r * 2, r * 2, r, color);
	}

	private void fillRound(float x, float y, float w, float h, float r) {
		if (w <= 0 || h <= 0 || invisible()) {
			return;
		}
		float half = 0.5f / px();
		float inset = Math.min(half, Math.min(w, h) / 2);
		Outline o = outline(x, y, w, h, Math.min(r, Math.min(w, h) / 2));
		for (int i = 1; i < o.n - 1; i += 2) {
			vertex(o, 0, -inset, 1);
			vertex(o, i, -inset, 1);
			vertex(o, i + 1, -inset, 1);
			vertex(o, Math.min(i + 2, o.n - 1), -inset, 1);
		}
		ring(o, -inset, 1, half, 0);
		submit();
	}

	/** Stroke running just inside the rectangle's edge. */
	public void border(float x, float y, float w, float h, float r, float thickness, int color) {
		paint(color);
		if (w <= 0 || h <= 0 || invisible()) {
			return;
		}
		float half = 0.5f / px();
		float t = Math.max(thickness, half * 2);
		Outline o = outline(x, y, w, h, Math.min(r, Math.min(w, h) / 2));
		ring(o, -t - half, 0, -t + half, 1);
		ring(o, -t + half, 1, -half, 1);
		ring(o, -half, 1, half, 0);
		submit();
	}

	/** Soft drop shadow or glow around a rounded rectangle. */
	public void shadow(float x, float y, float w, float h, float r, float blur, int color) {
		paint(color);
		if (w <= 0 || h <= 0 || invisible()) {
			return;
		}
		Outline o = outline(x, y, w, h, Math.max(0.5f, Math.min(r, Math.min(w, h) / 2)));
		float previous = 1;
		int steps = 5;
		for (int i = 1; i <= steps; i++) {
			float next = (float) Math.pow(1 - i / (float) steps, 2);
			ring(o, blur * (i - 1) / steps, previous, blur * i / steps, next);
			previous = next;
		}
		submit();
	}

	public void line(float x1, float y1, float x2, float y2, float thickness, int color) {
		paint(color);
		float length = (float) Math.hypot(x2 - x1, y2 - y1);
		if (length == 0 || invisible()) {
			return;
		}
		float half = 0.5f / px();
		float nx = (y2 - y1) / length;
		float ny = -(x2 - x1) / length;
		float inner = Math.max(0, thickness / 2 - half);
		float outer = thickness / 2 + half;
		band(x1, y1, x2, y2, nx, ny, -outer, 0, -inner, 1);
		band(x1, y1, x2, y2, nx, ny, -inner, 1, inner, 1);
		band(x1, y1, x2, y2, nx, ny, inner, 1, outer, 0);
		submit();
	}

	private void band(float x1, float y1, float x2, float y2, float nx, float ny, float o1, float a1, float o2, float a2) {
		int c1 = Colors.mulAlpha(colorA, a1);
		int c2 = Colors.mulAlpha(colorA, a2);
		MESH.vertex(x1 + nx * o1, y1 + ny * o1, c1);
		MESH.vertex(x2 + nx * o1, y2 + ny * o1, c1);
		MESH.vertex(x2 + nx * o2, y2 + ny * o2, c2);
		MESH.vertex(x1 + nx * o2, y1 + ny * o2, c2);
	}

	/** Circular arc. Angles are in turns, clockwise from twelve o'clock. */
	public void arc(float cx, float cy, float r, float thickness, float from, float to, int color) {
		paint(color);
		if (to <= from || invisible()) {
			return;
		}
		float half = 0.5f / px();
		int segments = Math.max(2, (int) Math.ceil((to - from) * 48));
		float in = r - thickness / 2;
		float out = r + thickness / 2;
		float[][] bands = {{in - half, 0, in + half, 1}, {in + half, 1, out - half, 1}, {out - half, 1, out + half, 0}};
		for (int i = 0; i < segments; i++) {
			double a = (from + (to - from) * i / segments) * Math.PI * 2;
			double b = (from + (to - from) * (i + 1) / segments) * Math.PI * 2;
			float ax = (float) Math.sin(a);
			float ay = (float) -Math.cos(a);
			float bx = (float) Math.sin(b);
			float by = (float) -Math.cos(b);
			for (float[] band : bands) {
				int c1 = Colors.mulAlpha(colorA, band[1]);
				int c2 = Colors.mulAlpha(colorA, band[3]);
				MESH.vertex(cx + ax * band[2], cy + ay * band[2], c2);
				MESH.vertex(cx + ax * band[0], cy + ay * band[0], c1);
				MESH.vertex(cx + bx * band[0], cy + by * band[0], c1);
				MESH.vertex(cx + bx * band[2], cy + by * band[2], c2);
			}
		}
		submit();
	}

	/** Corner centres and unit normals along a rounded rectangle, counter-clockwise on screen. */
	private record Outline(float[] cx, float[] cy, float[] nx, float[] ny, float r, int n) {
	}

	private Outline outline(float x, float y, float w, float h, float r) {
		float pixels = r * px();
		int steps = pixels < 0.5f ? 0 : Math.clamp((int) Math.ceil(Math.sqrt(pixels) * 1.6), 2, 16);
		int n = (steps + 1) * 4;
		Outline o = new Outline(new float[n], new float[n], new float[n], new float[n], r, n);
		int i = 0;
		for (int corner = 0; corner < 4; corner++) {
			float cx = corner == 0 || corner == 1 ? x + r : x + w - r;
			float cy = corner == 0 || corner == 3 ? y + r : y + h - r;
			for (int s = 0; s <= steps; s++) {
				double t = steps == 0 ? Math.PI / 4 : Math.PI / 2 * s / steps;
				float k = steps == 0 ? (float) Math.sqrt(2) : 1;
				float sin = (float) Math.sin(t) * k;
				float cos = (float) Math.cos(t) * k;
				o.cx[i] = cx;
				o.cy[i] = cy;
				o.nx[i] = corner == 0 ? -sin : corner == 1 ? -cos : corner == 2 ? sin : cos;
				o.ny[i] = corner == 0 ? -cos : corner == 1 ? sin : corner == 2 ? cos : -sin;
				i++;
			}
		}
		return o;
	}

	private void vertex(Outline o, int i, float offset, float a) {
		float x = o.cx[i] + o.nx[i] * (o.r + offset);
		float y = o.cy[i] + o.ny[i] * (o.r + offset);
		MESH.vertex(x, y, Colors.mulAlpha(colorAt(x, y), a));
	}

	private void ring(Outline o, float innerOffset, float innerAlpha, float outerOffset, float outerAlpha) {
		for (int i = 0; i < o.n; i++) {
			int j = (i + 1) % o.n;
			vertex(o, i, innerOffset, innerAlpha);
			vertex(o, i, outerOffset, outerAlpha);
			vertex(o, j, outerOffset, outerAlpha);
			vertex(o, j, innerOffset, innerAlpha);
		}
	}

	// Text. Vertical positions are the optical centre of the line, which keeps labels aligned across fonts and sizes.

	public float width(Fonts font, String text, float size) {
		if (font == Fonts.MINECRAFT) {
			return font.line(0, text).width() * mcPixel(size) / px();
		}
		return font.line(Fonts.sizeIndex(size * px()), text).width() / px();
	}

	private int mcPixel(float size) {
		return Math.max(1, Math.round(size / MC_FONT_SIZE * px()));
	}

	public float text(Fonts font, String text, float x, float centerY, float size, int color) {
		return drawText(font, text, x, centerY, size, color, CAP_HEIGHT / 2);
	}

	private float drawText(Fonts font, String text, float x, float centerY, float size, int color, float baselineOffset) {
		if (text.isEmpty()) {
			return 0;
		}
		int c = Colors.mulAlpha(color, alpha);
		float px = px();
		boolean vanilla = font == Fonts.MINECRAFT;
		int index = vanilla ? 0 : Fonts.sizeIndex(size * px);
		Fonts.Line line = font.line(index, text);
		float texel = vanilla ? mcPixel(size) : 1;
		float baseline = vanilla ? 3.5f * texel : Fonts.pixelSize(index) * baselineOffset;
		if (Colors.alpha(c) >= 4) {
			float originX = guiScale * (matrices.m00() * x + matrices.m10() * centerY + matrices.m20());
			float originY = guiScale * (matrices.m01() * x + matrices.m11() * centerY + matrices.m21());
			matrices.pushMatrix();
			matrices.identity();
			matrices.scale(1 / guiScale, 1 / guiScale);
			// Baselines sit seven units below the text origin for every font provider.
			matrices.translate(Math.round(originX), Math.round(originY + baseline) - 7 * texel);
			matrices.scale(texel, texel);
			ctx.drawText(MinecraftClient.getInstance().textRenderer, line.text(), 0, 0, c, false);
			matrices.popMatrix();
		}
		return line.width() * texel / px;
	}

	public void textCentered(Fonts font, String text, float centerX, float centerY, float size, int color) {
		text(font, text, centerX - width(font, text, size) / 2, centerY, size, color);
	}

	public void textRight(Fonts font, String text, float rightX, float centerY, float size, int color) {
		text(font, text, rightX - width(font, text, size), centerY, size, color);
	}

	/** Icon centred on a point. */
	public void icon(String icon, float centerX, float centerY, float size, int color) {
		drawText(Fonts.ICONS, icon, centerX - width(Fonts.ICONS, icon, size) / 2, centerY, size, color, ICON_BASELINE);
	}

	public String trim(Fonts font, String text, float size, float maxWidth) {
		if (width(font, text, size) <= maxWidth) {
			return text;
		}
		int end = text.length();
		while (end > 0 && width(font, text.substring(0, end) + "…", size) > maxWidth) {
			end--;
		}
		return text.substring(0, end).stripTrailing() + "…";
	}

	public void item(ItemStack stack, float x, float y, float size) {
		matrices.pushMatrix();
		matrices.translate(x, y);
		matrices.scale(size / 16, size / 16);
		ctx.drawItem(stack, 0, 0);
		matrices.popMatrix();
	}
}
