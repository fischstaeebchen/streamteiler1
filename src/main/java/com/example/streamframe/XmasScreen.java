package com.example.streamframe;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/**
 * Basis für die Menüs im Weihnachts-Look. Knöpfe und Regler zeichnet und bedient diese Klasse selbst,
 * damit nur wenige Minecraft-Schnittstellen gebraucht werden.
 */
public abstract class XmasScreen extends Screen {
	protected static final int ROW_H = 18;
	protected static final int ROW_STEP = 20;

	protected static final class Btn {
		int x, y, w, h;
		String label;
		Runnable action;
		boolean selected;

		Btn(int x, int y, int w, int h, String label, Runnable action) {
			this.x = x;
			this.y = y;
			this.w = w;
			this.h = h;
			this.label = label;
			this.action = action;
		}

		boolean contains(double mx, double my) {
			return mx >= x && mx < x + w && my >= y && my < y + h;
		}
	}

	protected static final class Slid {
		final int x, y, w, h, min, max;
		final String label;
		final IntConsumer setter;
		double value;

		Slid(int x, int y, int w, int h, String label, int min, int max, int current, IntConsumer setter) {
			this.x = x;
			this.y = y;
			this.w = w;
			this.h = h;
			this.label = label;
			this.min = min;
			this.max = max;
			this.setter = setter;
			this.value = (Math.max(min, Math.min(current, max)) - min) / (double) (max - min);
		}

		int current() {
			return min + (int) Math.round(value * (max - min));
		}

		boolean contains(double mx, double my) {
			return mx >= x && mx < x + w && my >= y && my < y + h;
		}

		void dragTo(double mx) {
			value = Math.max(0.0, Math.min(1.0, (mx - x) / (double) w));
			setter.accept(current());
		}
	}

	protected final Screen parent;
	protected final FrameConfig cfg = FrameConfig.get();
	private final String panelTitle;
	private final List<Btn> buttons = new ArrayList<>();
	private final List<Slid> sliders = new ArrayList<>();
	private final List<AbstractWidget> extras = new ArrayList<>();
	private Slid dragging;

	protected XmasScreen(Screen parent, String panelTitle) {
		super(Component.literal(panelTitle));
		this.parent = parent;
		this.panelTitle = panelTitle;
	}

	/** Knöpfe, Regler und Felder anlegen. */
	protected abstract void build();

	/** Zusätzliche Zeichnungen (z. B. Zeichenfläche), liegt unter Knöpfen und Reglern. */
	protected void drawContent(GuiGraphicsExtractor g, int mouseX, int mouseY) {}

	@Override
	protected void init() {
		buttons.clear();
		sliders.clear();
		extras.clear();
		dragging = null;
		build();
	}

	protected Btn addBtn(int x, int y, int w, String label, Runnable action) {
		Btn b = new Btn(x, y, w, ROW_H, label, action);
		buttons.add(b);
		return b;
	}

	protected Slid addSlider(int x, int y, int w, String label, int min, int max, int current, IntConsumer setter) {
		Slid s = new Slid(x, y, w, ROW_H, label, min, max, current, setter);
		sliders.add(s);
		return s;
	}

	protected <T extends AbstractWidget> T addField(T widget) {
		extras.add(widget);
		addRenderableWidget(widget);
		return widget;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		// Absichtlich ohne super: so bleibt die Welt hell und man sieht den Rahmen live.
		MenuStyle.drawPanel(g, font, MenuStyle.panelLeft(width), panelTitle);
		drawContent(g, mouseX, mouseY);

		for (Slid s : sliders) {
			g.fill(s.x, s.y, s.x + s.w, s.y + s.h, (s.contains(mouseX, mouseY) || s == dragging) ? 0xFFFFD54F : 0xFFFFFFFF);
			g.fill(s.x + 1, s.y + 1, s.x + s.w - 1, s.y + s.h - 1, 0xFF0B1F14);
			int filled = (int) (s.value * (s.w - 2));
			if (filled > 0) {
				g.fillGradient(s.x + 1, s.y + 1, s.x + 1 + filled, s.y + s.h - 1, 0xFFD94A3F, 0xFF8E1B14);
			}
			int handle = s.x + 1 + filled;
			g.fill(Math.max(s.x + 1, handle - 2), s.y + 1, Math.min(s.x + s.w - 1, handle + 1), s.y + s.h - 1, 0xFFFFFFFF);
			MenuStyle.centered(g, font, s.label + ": " + s.current(), s.x + s.w / 2, s.y + (s.h - 8) / 2, 0xFFFFFFFF);
		}

		for (Btn b : buttons) {
			int fill = b.selected ? 0xFFFFB300 : (b.contains(mouseX, mouseY) ? 0xFFD94A3F : 0xFFA82219);
			g.fill(b.x, b.y, b.x + b.w, b.y + b.h, 0xFFFFFFFF);
			g.fill(b.x + 1, b.y + 1, b.x + b.w - 1, b.y + b.h - 1, fill);
			g.fill(b.x + 1, b.y + 1, b.x + b.w - 1, b.y + 2, 0x55FFFFFF);
			g.fill(b.x + 1, b.y + b.h - 2, b.x + b.w - 1, b.y + b.h - 1, 0x55000000);
			MenuStyle.centered(g, font, b.label, b.x + b.w / 2, b.y + (b.h - 8) / 2, b.selected ? 0xFF3B2A00 : 0xFFFFFFFF);
		}

		for (AbstractWidget w : extras) {
			w.extractRenderState(g, mouseX, mouseY, delta);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mx = event.x();
		double my = event.y();
		if (event.button() == 0) {
			for (Slid s : sliders) {
				if (s.contains(mx, my)) {
					dragging = s;
					s.dragTo(mx);
					return true;
				}
			}
			for (Btn b : buttons) {
				if (b.contains(mx, my)) {
					if (b.action != null) {
						b.action.run();
					}
					return true;
				}
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (dragging != null) {
			dragging.dragTo(event.x());
			return true;
		}
		return super.mouseDragged(event, dx, dy);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = null;
		return super.mouseReleased(event);
	}

	// Ohne @Override: Wenn der Name in 26.2 anders heißt, ist das nur ein toter Zusatz und der Build bricht nicht ab.
	public boolean isPauseScreen() {
		return false;
	}

	public void removed() {
		cfg.save();
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(parent);
	}
}
