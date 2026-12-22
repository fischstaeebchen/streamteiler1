package com.example.streamframe;

/**
 * Platzhalter für den eingebetteten Browser.
 * Die Anbindung an MCEF Modern (26.2) kommt, sobald dessen Schnittstelle bekannt ist.
 * Rahmen, Menü und Totem-Studio funktionieren schon ohne Browser.
 */
public final class BrowserBridge {
	private BrowserBridge() {}

	public static String status() {
		return "Browser folgt im nächsten Schritt";
	}
}
