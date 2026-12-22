package com.example.streamframe;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.resources.Identifier;

/** Gemeinsamer Weihnachts-Look für alle Menüs dieser Mod. */
public final class MenuStyle {
	public static final Identifier FONT_ID = Identifier.fromNamespaceAndPath(StreamFrameClient.MOD_ID, "xmas");

	public static final int PANEL_W = 270;
	public static final int PANEL_H = 220;
	public static final int PANEL_TOP = 4;
	/** Abstand vom Panel-Rand bis zum Inhalt (Zuckerstangen-Rand + Goldlinie). */
	public static final int INNER = 10;
	public static final int TAB_Y = 32;
	public static final int CONTENT_Y = 56;

	private MenuStyle() {}

	public static int panelLeft(int screenWidth) {
		return screenWidth - PANEL_W - 6;
	}

	public static int innerWidth() {
		return PANEL_W - 2 * INNER;
	}

	/** Text in der schönen Menü-Schrift (Young Serif). */
	public static Component fancy(String text) {
		return Component.literal(text).withStyle(style -> style.withFont(new FontDescription.Resource(FONT_ID)));
	}

	public static void text(GuiGraphicsExtractor g, Font font, String text, int x, int y, int color) {
		g.text(font, fancy(text), x, y, color, true);
	}

	public static void centered(GuiGraphicsExtractor g, Font font, String text, int cx, int y, int color) {
		Component c = fancy(text);
		g.text(font, c, cx - font.width(c) / 2, y, color, true);
	}

	public static void drawPanel(GuiGraphicsExtractor ctx, Font font, int left, String title) {
		int top = PANEL_TOP;
		int right = left + PANEL_W;
		int bottom = top + PANEL_H;
		long now = System.currentTimeMillis();

		// Schneehaube auf der Oberkante
		for (int px = left; px < right; px += 3) {
			int cap = 2 + hash(px / 3) % 4;
			ctx.fill(px, top - cap, Math.min(px + 3, right), top, 0xFFFFFFFF);
		}

		// dunkelgrüner Hintergrund
		ctx.fillGradient(left, top, right, bottom, 0xF01B4D2E, 0xF00A2013);

		// Zuckerstangen-Rand
		int k = 0;
		for (int px = left; px < right; px += 4, k++) {
			int end = Math.min(px + 4, right);
			boolean red = k % 2 == 0;
			ctx.fill(px, top, end, top + 4, red ? 0xFFD32F2F : 0xFFFFFFFF);
			ctx.fill(px, bottom - 4, end, bottom, red ? 0xFFFFFFFF : 0xFFD32F2F);
		}
		k = 0;
		for (int py = top + 4; py < bottom - 4; py += 4, k++) {
			int end = Math.min(py + 4, bottom - 4);
			boolean red = k % 2 == 0;
			ctx.fill(left, py, left + 4, end, red ? 0xFFFFFFFF : 0xFFD32F2F);
			ctx.fill(right - 4, py, right, end, red ? 0xFFD32F2F : 0xFFFFFFFF);
		}
		ctx.outline(left + 4, top + 4, PANEL_W - 8, PANEL_H - 8, 0xFFFFD54F);

		// fallender Schnee im Panel
		ThemeRenderer.drawEffects(ctx, FrameTheme.WEIHNACHTEN, left + 5, top + 5, PANEL_W - 10, PANEL_H - 10, true);

		// Lichterkette
		ctx.fill(left + 6, top + 8, right - 6, top + 9, 0xFF101010);
		int[] palette = {0xFFFFD54F, 0xFFFF5252, 0xFF69F0AE, 0xFF40C4FF};
		int phase = (int) ((now / 400) % 1000);
		for (int i = 0; i < (PANEL_W - 20) / 14; i++) {
			int bx = left + 12 + i * 14;
			int by = top + 9 + ((i & 1) == 0 ? 0 : 2);
			boolean lit = ((i + phase) % 2) == 0;
			int color = lit ? palette[(i + phase / 2) % 4] : 0xFF3A3A3A;
			ctx.fill(bx, by, bx + 1, by + 2, 0xFF101010);
			ctx.fill(bx - 1, by + 2, bx + 2, by + 5, color);
		}

		centered(ctx, font, title, left + PANEL_W / 2, top + 17, 0xFFFFD54F);
	}

	private static int hash(int n) {
		n = (n ^ 61) ^ (n >>> 16);
		n *= 9;
		n = n ^ (n >>> 4);
		n *= 0x27d4eb2d;
		n = n ^ (n >>> 15);
		return n & 0x7fffffff;
	}
}
