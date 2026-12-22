package com.example.streamframe;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

import java.util.Arrays;

/** Totem-Studio: ein kleiner 16x16-Pixel-Editor im selben Weihnachts-Menü. */
public class PixelEditorScreen extends XmasScreen {
	private static final int CELL = 8;
	private static final int SWATCH = 14;
	private static final int SWATCH_STEP = 16;
	private static final int[] PALETTE = {
			0xFFFFC107, 0xFFFFE082, 0xFFFF8F00, 0xFF9A6200,
			0xFF2ECC71, 0xFF1B7A3E, 0xFF69F0AE, 0xFF26C6DA,
			0xFFFFFFFF, 0xFFB0B0B0, 0xFF555555, 0xFF1B1B1B,
			0xFFE53935, 0xFF1E88E5, 0xFF8E24AA, 0xFFF48FB1
	};

	private final int[] pixels = TotemArt.pixels().clone();
	private int selected = 0;
	private boolean eraser = false;
	private boolean dirty = false;
	private int gridX;
	private int gridY;
	private int paletteX;

	public PixelEditorScreen(Screen parent) {
		super(parent, "Totem-Studio");
	}

	@Override
	protected void build() {
		int left = MenuStyle.panelLeft(width);
		int cx = left + MenuStyle.INNER;
		int cw = MenuStyle.innerWidth();
		int half = (cw - 4) / 2;

		gridX = cx;
		gridY = MenuStyle.CONTENT_Y;
		paletteX = gridX + TotemArt.SIZE * CELL + 14;

		// Reiter
		addBtn(cx, MenuStyle.TAB_Y, half, "Fenster", () -> minecraft.gui.setScreen(new SettingsScreen(parent)));
		addBtn(cx + half + 4, MenuStyle.TAB_Y, half, "Totem-Studio", () -> {}).selected = true;

		// Werkzeuge
		int y = 192;
		int bw = (cw - 12) / 4;
		Btn eraserBtn = addBtn(cx, y, bw, "Radierer", null);
		eraserBtn.selected = eraser;
		eraserBtn.action = () -> {
			eraser = !eraser;
			eraserBtn.selected = eraser;
		};
		addBtn(cx + (bw + 4), y, bw, "Leeren", () -> {
			Arrays.fill(pixels, 0);
			markDirty();
		});
		addBtn(cx + 2 * (bw + 4), y, bw, "Vorlage", () -> {
			System.arraycopy(TotemArt.defaultPixels(), 0, pixels, 0, pixels.length);
			markDirty();
		});
		addBtn(cx + 3 * (bw + 4), y, bw, "Fertig", this::onClose);
	}

	/** Beim ersten Pinselstrich wird das Totem-Design aktiviert, so siehst du dein Totem sofort im Rahmen. */
	private void markDirty() {
		if (!dirty) {
			dirty = true;
			cfg.autoTheme = false;
			cfg.theme = FrameTheme.TOTEM.name();
		}
		cfg.totem = pixels;
	}

	private boolean inGrid(double mx, double my) {
		return mx >= gridX && my >= gridY
				&& mx < gridX + TotemArt.SIZE * CELL && my < gridY + TotemArt.SIZE * CELL;
	}

	private void paintAt(double mx, double my, int button) {
		if (!inGrid(mx, my)) {
			return;
		}
		int cx = (int) ((mx - gridX) / CELL);
		int cy = (int) ((my - gridY) / CELL);
		int value = (button == 1 || eraser) ? 0 : PALETTE[selected];
		int index = cy * TotemArt.SIZE + cx;
		if (pixels[index] != value) {
			pixels[index] = value;
			markDirty();
		}
	}

	private int swatchAt(double mx, double my) {
		for (int i = 0; i < PALETTE.length; i++) {
			int sx = paletteX + (i % 4) * SWATCH_STEP;
			int sy = gridY + (i / 4) * SWATCH_STEP;
			if (mx >= sx && mx < sx + SWATCH && my >= sy && my < sy + SWATCH) {
				return i;
			}
		}
		return -1;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mx = event.x();
		double my = event.y();
		if (inGrid(mx, my)) {
			paintAt(mx, my, event.button());
			return true;
		}
		int swatch = swatchAt(mx, my);
		if (swatch >= 0) {
			selected = swatch;
			eraser = false;
			rebuildWidgets(); // baut die Knöpfe neu auf, damit "Radierer" wieder aus ist
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (inGrid(event.x(), event.y())) {
			paintAt(event.x(), event.y(), event.button());
			return true;
		}
		return super.mouseDragged(event, dx, dy);
	}

	@Override
	protected void drawContent(GuiGraphicsExtractor g, int mouseX, int mouseY) {
		// Zeichenfläche
		g.fill(gridX - 1, gridY - 1, gridX + TotemArt.SIZE * CELL + 1, gridY + TotemArt.SIZE * CELL + 1, 0xFFFFD54F);
		for (int row = 0; row < TotemArt.SIZE; row++) {
			for (int col = 0; col < TotemArt.SIZE; col++) {
				int x = gridX + col * CELL;
				int y = gridY + row * CELL;
				g.fill(x, y, x + CELL, y + CELL, ((row + col) & 1) == 0 ? 0xFF3A3A3A : 0xFF4A4A4A);
				int color = pixels[row * TotemArt.SIZE + col];
				if ((color >>> 24) != 0) {
					g.fill(x, y, x + CELL, y + CELL, color);
				}
			}
		}

		// Farbpalette
		for (int i = 0; i < PALETTE.length; i++) {
			int sx = paletteX + (i % 4) * SWATCH_STEP;
			int sy = gridY + (i / 4) * SWATCH_STEP;
			g.fill(sx, sy, sx + SWATCH, sy + SWATCH, PALETTE[i]);
			if (i == selected && !eraser) {
				g.outline(sx - 1, sy - 1, SWATCH + 2, SWATCH + 2, 0xFFFFFFFF);
			}
		}

		// Vorschau und Hinweis
		MenuStyle.text(g, font, "Vorschau", paletteX, gridY + 4 * SWATCH_STEP + 4, 0xFFFFD54F);
		TotemArt.draw(g, pixels, paletteX, gridY + 4 * SWATCH_STEP + 18, 1);
		TotemArt.draw(g, pixels, paletteX + 24, gridY + 4 * SWATCH_STEP + 18, 2);
		MenuStyle.text(g, font, "Links malen, rechts löschen", gridX, gridY + TotemArt.SIZE * CELL + 6, 0xFFC8E6C9);
	}

	@Override
	public void removed() {
		if (dirty) {
			cfg.totem = pixels.clone();
		}
		cfg.save();
	}
}
