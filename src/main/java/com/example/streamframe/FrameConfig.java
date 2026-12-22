package com.example.streamframe;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FrameConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("streamframe.json");
	private static FrameConfig instance;

	public boolean visible = true;
	public String url = "https://www.twitch.tv/";
	public int x = 8;
	public int y = 8;
	public int width = 320;
	public int height = 180;
	public int frameThickness = 6;
	public boolean autoTheme = true;
	public String theme = FrameTheme.STANDARD.name();
	public boolean animations = true;
	/** Selbst gemaltes Totem: 16x16 Farben (ARGB), 0 = durchsichtig. null = Vorlage. */
	public int[] totem = null;

	public static FrameConfig get() {
		if (instance == null) {
			instance = load();
		}
		return instance;
	}

	private static FrameConfig load() {
		try {
			if (Files.exists(FILE)) {
				FrameConfig loaded = GSON.fromJson(Files.readString(FILE), FrameConfig.class);
				if (loaded != null) {
					loaded.sanitize();
					return loaded;
				}
			}
		} catch (Exception e) {
			StreamFrameClient.LOGGER.warn("Konfiguration konnte nicht gelesen werden, nutze Standardwerte", e);
		}
		return new FrameConfig();
	}

	public void save() {
		sanitize();
		try {
			Files.writeString(FILE, GSON.toJson(this));
		} catch (IOException e) {
			StreamFrameClient.LOGGER.warn("Konfiguration konnte nicht gespeichert werden", e);
		}
	}

	private void sanitize() {
		width = Math.max(160, Math.min(width, 1280));
		height = Math.max(90, Math.min(height, 720));
		frameThickness = Math.max(2, Math.min(frameThickness, 16));
		x = Math.max(0, x);
		y = Math.max(0, y);
		if (url == null || url.isBlank()) {
			url = "https://www.twitch.tv/";
		}
		if (!url.contains("://")) {
			url = "https://" + url;
		}
		if (totem != null && totem.length != TotemArt.SIZE * TotemArt.SIZE) {
			totem = null;
		}
	}

	public FrameTheme effectiveTheme() {
		if (autoTheme) {
			return Seasons.current();
		}
		try {
			return FrameTheme.valueOf(theme);
		} catch (Exception e) {
			return FrameTheme.STANDARD;
		}
	}
}
