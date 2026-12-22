package com.example.streamframe;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Zeichnet Rahmen und Fensterinhalt oben links im HUD. */
public final class OverlayRenderer {
	private OverlayRenderer() {}

	public static void render(GuiGraphicsExtractor g, DeltaTracker tickCounter) {
		FrameConfig cfg = FrameConfig.get();
		Minecraft mc = Minecraft.getInstance();
		if (!cfg.visible || mc.options.hideGui) {
			return;
		}

		int t = cfg.frameThickness;
		int screenW = mc.getWindow().getGuiScaledWidth();
		int screenH = mc.getWindow().getGuiScaledHeight();
		int w = Math.min(cfg.width, screenW - 2 * t);
		int h = Math.min(cfg.height, screenH - 2 * t);
		int x = Math.max(t, Math.min(cfg.x, screenW - w - t));
		int y = Math.max(t, Math.min(cfg.y, screenH - h - t));

		FrameTheme theme = cfg.effectiveTheme();
		ThemeRenderer.drawFrame(g, theme, x, y, w, h, t, cfg.animations);

		// Fensterinhalt (hier kommt später der Browser hin)
		g.fill(x, y, x + w, y + h, 0xFF101010);
		String title = "Stream-Fenster";
		String status = BrowserBridge.status();
		g.text(mc.font, title, x + (w - mc.font.width(title)) / 2, y + h / 2 - 10, 0xFFFFFFFF, true);
		g.text(mc.font, status, x + (w - mc.font.width(status)) / 2, y + h / 2 + 2, 0xFFAAAAAA, true);

		ThemeRenderer.drawEffects(g, theme, x, y, w, h, cfg.animations);
	}
}
