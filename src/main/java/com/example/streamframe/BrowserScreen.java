package com.example.streamframe;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Leitet Maus und Tastatur an den Browser weiter, damit du im Fenster klicken, tippen und scrollen kannst. */
public class BrowserScreen extends Screen {
	private static final int KEY_ESCAPE = 256;

	public BrowserScreen() {
		super(Component.literal("Stream-Fenster bedienen"));
	}

	@Override
	protected void init() {
		BrowserBridge.focus(true);
	}

	public void removed() {
		BrowserBridge.focus(false);
	}

	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		// Absichtlich ohne super: kein Abdunkeln, das Fenster soll gut sichtbar bleiben.
		String hint = "ESC = zurück zum Spiel";
		g.text(font, hint, (width - font.width(hint)) / 2, height - 14, 0xFFFFFFFF, true);
	}

	private boolean inside(double mx, double my) {
		return OverlayRenderer.drawn
				&& mx >= OverlayRenderer.areaX && mx < OverlayRenderer.areaX + OverlayRenderer.areaW
				&& my >= OverlayRenderer.areaY && my < OverlayRenderer.areaY + OverlayRenderer.areaH;
	}

	private double bx(double mx) {
		return (mx - OverlayRenderer.areaX) * OverlayRenderer.pixelScale;
	}

	private double by(double my) {
		return (my - OverlayRenderer.areaY) * OverlayRenderer.pixelScale;
	}

	public void mouseMoved(double mouseX, double mouseY) {
		if (inside(mouseX, mouseY)) {
			BrowserBridge.mouseMoved((int) bx(mouseX), (int) by(mouseY));
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (inside(event.x(), event.y())) {
			BrowserBridge.mouseClicked(event, bx(event.x()), by(event.y()), doubleClick);
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (inside(event.x(), event.y())) {
			BrowserBridge.mouseReleased(event, bx(event.x()), by(event.y()));
			return true;
		}
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (inside(event.x(), event.y())) {
			BrowserBridge.mouseMoved((int) bx(event.x()), (int) by(event.y()));
			return true;
		}
		return super.mouseDragged(event, dx, dy);
	}

	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (inside(mouseX, mouseY)) {
			// Faktor 40 = Scrollgeschwindigkeit, bei Bedarf anpassen
			BrowserBridge.mouseScrolled((int) bx(mouseX), (int) by(mouseY), scrollY * 40);
			return true;
		}
		return false;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.key() == KEY_ESCAPE) {
			onClose();
			return true;
		}
		BrowserBridge.keyPressed(event);
		return true;
	}

	@Override
	public boolean keyReleased(KeyEvent event) {
		BrowserBridge.keyReleased(event);
		return true;
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		BrowserBridge.charTyped(event);
		return true;
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(null);
	}
}
