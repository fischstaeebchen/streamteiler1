package com.example.streamframe;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Zeichnet Rahmen und Browser oben links im HUD. */
public final class OverlayRenderer {
	/** Zuletzt gezeichnete Position der Innenfläche in GUI-Pixeln, wird vom Bedien-Bildschirm gebraucht. */
	public static int areaX;
	public static int areaY;
	public static int areaW;
	public static int areaH;
	public static double pixelScale = 1.0;
	public static boolean drawn;

	private OverlayRenderer() {}

	public static void render(GuiGraphicsExtractor g, DeltaTracker tickCounter) {
		drawn = false;
		FrameConfig cfg = FrameConfig.get();
		Minecraft mc = Minecraft.getInstance();
		if (!cfg.visible) {
			return;
		}

		int t = cfg.frameThickness;
		int screenW = mc.getWindow().getGuiScaledWidth();
		int screenH = mc.getWindow().getGuiScaledHeight();
		int w = Math.min(cfg.width, screenW - 2 * t);
		int h = Math.min(cfg.height, screenH - 2 * t);
		int x = Math.max(t, Math.min(cfg.x, screenW - w - t));
		int y = Math.max(t, Math.min(cfg.y, screenH - h - t));

		double scale = (double) mc.getWindow().getGuiScale();
		BrowserBridge.tick(cfg.url, Math.max(1, (int) (w * scale)), Math.max(1, (int) (h * scale)));

		FrameTheme theme = cfg.effectiveTheme();
		ThemeRenderer.drawFrame(g, theme, x, y, w, h, t, cfg.animations);

		if (!BrowserBridge.draw(g, x, y, w, h, cfg.flipBrowser)) {
			g.fill(x, y, x + w, y + h, 0xFF101010);
			String title = "Stream-Fenster";
			String status = BrowserBridge.status();
			g.text(mc.font, title, x + (w - mc.font.width(title)) / 2, y + h / 2 - 10, 0xFFFFFFFF, true);
			g.text(mc.font, status, x + (w - mc.font.width(status)) / 2, y + h / 2 + 2, 0xFFAAAAAA, true);
		}

		ThemeRenderer.drawEffects(g, theme, x, y, w, h, cfg.animations);

		areaX = x;
		areaY = y;
		areaW = w;
		areaH = h;
		pixelScale = scale;
		drawn = true;
	}
}
