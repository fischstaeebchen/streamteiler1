package com.example.streamframe;

public enum FrameTheme {
	STANDARD("Standard", false),
	WEIHNACHTEN("Weihnachten", true),
	SCHNEE("Winter / Schnee", true),
	OSTERN("Ostern", false),
	HALLOWEEN("Halloween", false),
	TOTEM("Totem", false);

	public final String label;
	public final boolean snow;

	FrameTheme(String label, boolean snow) {
		this.label = label;
		this.snow = snow;
	}
}
