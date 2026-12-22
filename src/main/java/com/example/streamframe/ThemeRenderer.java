package com.example.streamframe;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Zeichnet die Rahmen-Designs komplett per Code, es werden keine Texturen gebraucht. */
public final class ThemeRenderer {
	private ThemeRenderer() {}

	private interface CellPainter {
		void paint(GuiGraphicsExtractor ctx, int index, int x0, int y0, int x1, int y1);
	}

	/** Zeichnet den Rahmen um das Fenster (x, y, w, h = Innenfläche). */
	public static void drawFrame(GuiGraphicsExtractor ctx, FrameTheme theme, int x, int y, int w, int h, int t, boolean anim) {
		int ox = x - t;
		int oy = y - t;
		int ow = w + 2 * t;
		int oh = h + 2 * t;
		int blink = anim ? (int) ((System.currentTimeMillis() / 350) % 1000) : 0;

		switch (theme) {
			case WEIHNACHTEN -> {
				int[] lights = {0xFFFFD54F, 0xFFFF5252, 0xFF69F0AE, 0xFF40C4FF};
				ring(ctx, ox, oy, ow, oh, t, (c, i, x0, y0, x1, y1) -> {
					c.fill(x0, y0, x1, y1, i % 2 == 0 ? 0xFFB3261E : 0xFF1E6B35);
					boolean lit = ((i + blink) % 2) == 0;
					int color = lit ? lights[(i + blink / 2) % 4] : 0xFF3A3A3A;
					dot(c, x0, y0, x1, y1, t, color);
				});
				ctx.outline(x - 1, y - 1, w + 2, h + 2, 0xFFFFD54F);
			}
			case SCHNEE -> {
				ring(ctx, ox, oy, ow, oh, t, (c, i, x0, y0, x1, y1) ->
						c.fill(x0, y0, x1, y1, i % 2 == 0 ? 0xFFDCEEFB : 0xFFB5D6F2));
				ctx.outline(x - 1, y - 1, w + 2, h + 2, 0xFFFFFFFF);
				// Schneehaube auf der Oberkante
				for (int px = ox; px < ox + ow; px += 3) {
					int cap = 2 + hash(px / 3) % (t / 2 + 3);
					ctx.fill(px, oy - cap, Math.min(px + 3, ox + ow), oy, 0xFFFFFFFF);
				}
			}
			case OSTERN -> {
				int[] pastel = {0xFFF8BBD0, 0xFFFFF59D, 0xFFB9F6CA, 0xFFD1C4E9, 0xFFFFCCBC};
				ring(ctx, ox, oy, ow, oh, t, (c, i, x0, y0, x1, y1) -> {
					c.fill(x0, y0, x1, y1, pastel[i % pastel.length]);
					int cy = (y0 + y1) / 2;
					c.fill(x0, cy, x1, cy + 1, 0x88FFFFFF);
					dot(c, x0, y0, x1, y1, t, 0xFFFFFFFF);
				});
				ctx.outline(x - 1, y - 1, w + 2, h + 2, 0xFFFFFFFF);
				// Gras unter dem Rahmen
				for (int px = ox; px < ox + ow; px += 2) {
					int blade = 2 + hash(px) % 5;
					ctx.fill(px, oy + oh, px + 1, oy + oh + blade, 0xFF7CB342);
				}
			}
			case HALLOWEEN -> {
				ring(ctx, ox, oy, ow, oh, t, (c, i, x0, y0, x1, y1) -> {
					c.fill(x0, y0, x1, y1, i % 2 == 0 ? 0xFFFF7A00 : 0xFF1A1A1A);
					boolean lit = ((i + blink) % 3) != 0;
					dot(c, x0, y0, x1, y1, t, lit ? 0xFFB04BFF : 0xFF4A235A);
				});
				ctx.outline(x - 1, y - 1, w + 2, h + 2, 0xFFB04BFF);
			}
			case TOTEM -> {
				ring(ctx, ox, oy, ow, oh, t, (c, i, x0, y0, x1, y1) ->
						c.fill(x0, y0, x1, y1, i % 2 == 0 ? 0xFFE0A800 : 0xFF1B7A3E));
				ctx.outline(x - 1, y - 1, w + 2, h + 2, 0xFFFFE082);
				// Dein Totem sitzt in allen vier Ecken
				int[] art = TotemArt.pixels();
				int scale = Math.max(1, (t * 3) / TotemArt.SIZE);
				int size = TotemArt.SIZE * scale;
				int[][] corners = {{ox, oy}, {ox + ow, oy}, {ox, oy + oh}, {ox + ow, oy + oh}};
				for (int[] corner : corners) {
					TotemArt.draw(ctx, art, Math.max(0, corner[0] - size / 2), Math.max(0, corner[1] - size / 2), scale);
				}
			}
			default -> {
				ring(ctx, ox, oy, ow, oh, t, (c, i, x0, y0, x1, y1) -> c.fill(x0, y0, x1, y1, 0xFF202020));
				ctx.outline(x - 1, y - 1, w + 2, h + 2, 0xFF9146FF);
			}
		}
	}

	/** Effekte über dem Fensterinhalt, z. B. fallender Schnee. */
	public static void drawEffects(GuiGraphicsExtractor ctx, FrameTheme theme, int x, int y, int w, int h, boolean anim) {
		if (!theme.snow) {
			return;
		}
		long now = System.currentTimeMillis();
		for (int i = 0; i < 45; i++) {
			double speed = 0.02 + (hash(i * 13) % 100) / 100.0 * 0.04; // Pixel pro Millisekunde
			int flakeX = x + hash(i * 31 + 7) % Math.max(1, w);
			if (anim) {
				flakeX += (int) (Math.sin(now / 700.0 + i) * 3);
			}
			double fall = (anim ? now : 0L) * speed + hash(i * 17 + 3);
			int flakeY = y + (int) (fall % Math.max(1, h));
			int size = (i % 3 == 0) ? 2 : 1;
			ctx.fill(flakeX, flakeY, flakeX + size, flakeY + size, 0xCCFFFFFF);
		}
	}

	private static void dot(GuiGraphicsExtractor c, int x0, int y0, int x1, int y1, int t, int color) {
		int cx = (x0 + x1) / 2;
		int cy = (y0 + y1) / 2;
		int s = Math.max(1, t / 4);
		c.fill(cx - s, cy - s, cx + s, cy + s, color);
	}

	/** Teilt den Rahmen in quadratische Zellen und lässt jede einzeln zeichnen. */
	private static void ring(GuiGraphicsExtractor ctx, int ox, int oy, int ow, int oh, int t, CellPainter painter) {
		int idx = 0;
		for (int px = ox; px < ox + ow; px += t) {
			int w = Math.min(t, ox + ow - px);
			painter.paint(ctx, idx++, px, oy, px + w, oy + t);
		}
		for (int py = oy + t; py < oy + oh - t; py += t) {
			int h = Math.min(t, oy + oh - t - py);
			painter.paint(ctx, idx++, ox + ow - t, py, ox + ow, py + h);
		}
		for (int px = ox + ow; px > ox; px -= t) {
			int x0 = Math.max(ox, px - t);
			painter.paint(ctx, idx++, x0, oy + oh - t, px, oy + oh);
		}
		for (int py = oy + oh - t; py > oy + t; py -= t) {
			int y0 = Math.max(oy + t, py - t);
			painter.paint(ctx, idx++, ox, y0, ox + t, py);
		}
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
