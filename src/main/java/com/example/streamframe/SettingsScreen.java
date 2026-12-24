package com.example.streamframe;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Einstellungsmenü im Weihnachts-Look. Das Fenster dahinter zeigt jede Änderung sofort an. */
public class SettingsScreen extends XmasScreen {
	private EditBox urlField;

	public SettingsScreen(Screen parent) {
		super(parent, "Frohe Weihnachten");
	}

	@Override
	protected void build() {
		int left = MenuStyle.panelLeft(width);
		int cx = left + MenuStyle.INNER;
		int cw = MenuStyle.innerWidth();
		int half = (cw - 4) / 2;

		int y = MenuStyle.CONTENT_Y;

		urlField = addField(new EditBox(font, cx, y, cw, ROW_H, Component.literal("Adresse")));
		urlField.setMaxLength(512);
		urlField.setValue(cfg.url);
		urlField.setResponder(s -> cfg.url = s.trim());
		y += ROW_STEP;

		int third = (cw - 8) / 3;
		addBtn(cx, y, third, "Twitch", () -> setUrl("https://www.twitch.tv/"));
		addBtn(cx + third + 4, y, third, "YouTube", () -> setUrl("https://www.youtube.com/"));
		addBtn(cx + 2 * (third + 4), y, third, "Google", () -> setUrl("https://www.google.com/"));
		y += ROW_STEP;

		Btn themeBtn = addBtn(cx, y, cw, themeLabel(), null);
		themeBtn.action = () -> {
			cycleTheme();
			themeBtn.label = themeLabel();
		};
		y += ROW_STEP;

		addSlider(cx, y, half, "Breite", 160, 640, cfg.width, v -> cfg.width = v);
		addSlider(cx + half + 4, y, half, "Höhe", 90, 360, cfg.height, v -> cfg.height = v);
		y += ROW_STEP;

		addSlider(cx, y, half, "X", 0, Math.max(1, width - 160), cfg.x, v -> cfg.x = v);
		addSlider(cx + half + 4, y, half, "Y", 0, Math.max(1, height - 90), cfg.y, v -> cfg.y = v);
		y += ROW_STEP;

		addSlider(cx, y, half, "Rahmen", 2, 16, cfg.frameThickness, v -> cfg.frameThickness = v);
		Btn animBtn = addBtn(cx + half + 4, y, half, animLabel(), null);
		animBtn.action = () -> {
			cfg.animations = !cfg.animations;
			animBtn.label = animLabel();
		};
		y += ROW_STEP;

		Btn visibleBtn = addBtn(cx, y, half, visibleLabel(), null);
		visibleBtn.action = () -> {
			cfg.visible = !cfg.visible;
			visibleBtn.label = visibleLabel();
		};
		addBtn(cx + half + 4, y, half, "Bedienen (F10)", () -> {
			cfg.save();
			minecraft.gui.setScreen(new BrowserScreen());
		});
		y += ROW_STEP;

		Btn flipBtn = addBtn(cx, y, half, flipLabel(), null);
		flipBtn.action = () -> {
			cfg.flipBrowser = !cfg.flipBrowser;
			flipBtn.label = flipLabel();
		};
		addBtn(cx + half + 4, y, half, "Fertig", this::onClose);
	}

	private void setUrl(String url) {
		urlField.setValue(url);
		cfg.url = url;
	}

	private String themeLabel() {
		if (cfg.autoTheme) {
			return "Design: Automatisch (" + Seasons.current().label + ")";
		}
		return "Design: " + cfg.effectiveTheme().label;
	}

	/** Reihenfolge: Automatisch, dann jedes Design einzeln, danach wieder von vorn. */
	private void cycleTheme() {
		FrameTheme[] all = FrameTheme.values();
		if (cfg.autoTheme) {
			cfg.autoTheme = false;
			cfg.theme = all[0].name();
			return;
		}
		int next = cfg.effectiveTheme().ordinal() + 1;
		if (next >= all.length) {
			cfg.autoTheme = true;
		} else {
			cfg.theme = all[next].name();
		}
	}

	private String animLabel() {
		return "Animation: " + (cfg.animations ? "an" : "aus");
	}

	private String flipLabel() {
		return "Bild kippen: " + (cfg.flipBrowser ? "an" : "aus");
	}

	private String visibleLabel() {
		return "Fenster: " + (cfg.visible ? "an" : "aus");
	}
}
