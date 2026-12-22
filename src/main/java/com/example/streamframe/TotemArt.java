package com.example.streamframe;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Das Pixel-Totem (16x16). Die Vorlage ist eine eigene, einfache Zeichnung,
 * im Editor kann jeder sein eigenes Totem malen.
 */
public final class TotemArt {
	public static final int SIZE = 16;

	private static final String[] TEMPLATE = {
			"................",
			"....gggggggg....",
			"...gGGGGGGGGg...",
			"...gGWKGGKWGg...",
			"...gGGGGGGGGg...",
			"...gGGeEEeGGg...",
			"....gGGGGGGg....",
			"ggggGGGEEGGGgggg",
			"gGGGGGGEEGGGGGGg",
			"ggggGGGEEGGGgggg",
			"....gGGGGGGg....",
			"....gGGeeGGg....",
			"....gGGGGGGg....",
			"....gGG..GGg....",
			"....gGg..gGg....",
			"...ggg....ggg..."
	};

	private static int[] templateCache;

	private TotemArt() {}

	public static int[] defaultPixels() {
		if (templateCache == null) {
			int[] px = new int[SIZE * SIZE];
			for (int row = 0; row < SIZE; row++) {
				for (int col = 0; col < SIZE; col++) {
					px[row * SIZE + col] = colorOf(TEMPLATE[row].charAt(col));
				}
			}
			templateCache = px;
		}
		return templateCache.clone();
	}

	/** Das aktuell gespeicherte Totem oder die Vorlage, falls noch keins gemalt wurde. */
	public static int[] pixels() {
		int[] saved = FrameConfig.get().totem;
		if (saved != null && saved.length == SIZE * SIZE) {
			return saved;
		}
		if (templateCache == null) {
			defaultPixels();
		}
		return templateCache;
	}

	public static void draw(GuiGraphicsExtractor ctx, int[] px, int x, int y, int scale) {
		for (int i = 0; i < px.length; i++) {
			int color = px[i];
			if ((color >>> 24) == 0) {
				continue;
			}
			int cx = x + (i % SIZE) * scale;
			int cy = y + (i / SIZE) * scale;
			ctx.fill(cx, cy, cx + scale, cy + scale, color);
		}
	}

	private static int colorOf(char c) {
		return switch (c) {
			case 'G' -> 0xFFFFC107;
			case 'g' -> 0xFF9A6200;
			case 'W' -> 0xFFFFFFFF;
			case 'K' -> 0xFF1B1B1B;
			case 'E' -> 0xFF2ECC71;
			case 'e' -> 0xFF1B7A3E;
			default -> 0;
		};
	}
}
