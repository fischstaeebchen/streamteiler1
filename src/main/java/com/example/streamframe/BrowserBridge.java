package com.example.streamframe;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

/**
 * Verbindung zu MCEF Modern (Chromium im Spiel). Alles läuft per Reflection, damit die Mod auch ohne MCEF
 * startet und unklare Minecraft-Namen beim Zeichnen nur eine Meldung im Fenster zeigen statt den Build zu brechen.
 */
public final class BrowserBridge {
	private static final String API = "net.dimaskama.mcef.api.MCEFApi";
	private static final String BROWSER = "net.dimaskama.mcef.api.MCEFBrowser";

	private static Class<?> apiClass;
	private static Class<?> browserClass;
	private static Object initialization;
	private static Object browser;
	private static String status = "Browser wird vorbereitet …";
	private static boolean failed;
	private static int currentW;
	private static int currentH;
	private static String loadedUrl = "";

	private static Method blit;
	private static Object sampler;
	private static Object pipeline;
	private static boolean drawFailed;
	private static String drawError = "";
	private static boolean inputWarned;

	private BrowserBridge() {}

	public static String status() {
		if (drawFailed) {
			return "Zeichnen fehlgeschlagen: " + drawError;
		}
		return status;
	}

	/** Pro Frame aufrufen: startet MCEF, erzeugt den Browser und hält Größe und Adresse aktuell. */
	public static void tick(String url, int pixelW, int pixelH) {
		if (failed) {
			return;
		}
		try {
			if (apiClass == null) {
				apiClass = Class.forName(API);
				browserClass = Class.forName(BROWSER);
			}
			if (browser == null) {
				if (initialization == null) {
					initialization = apiClass.getMethod("initialize").invoke(null);
				}
				Class<?> initClass = Class.forName(API + "$Initialization");
				boolean done = (Boolean) initClass.getMethod("isDone").invoke(initialization);
				if (!done) {
					Object stage = initClass.getMethod("getStage").invoke(initialization);
					float pct = ((Number) initClass.getMethod("getPercentage").invoke(initialization)).floatValue();
					if (pct <= 1.0f) {
						pct *= 100f;
					}
					status = "Browser lädt: " + stage + " " + Math.round(pct) + " %";
					return;
				}
				Object api = apiClass.getMethod("getInstance").invoke(null);
				browser = apiClass.getMethod("createBrowser", String.class, boolean.class).invoke(api, url, false);
				loadedUrl = url;
				currentW = 0;
				currentH = 0;
				status = "Seite wird geladen …";
			}
			if (pixelW != currentW || pixelH != currentH) {
				browserClass.getMethod("resize", int.class, int.class).invoke(browser, pixelW, pixelH);
				currentW = pixelW;
				currentH = pixelH;
			}
			if (!url.equals(loadedUrl)) {
				Object cef = browserClass.getMethod("getCefBrowser").invoke(browser);
				Class.forName("org.cef.browser.CefBrowser").getMethod("loadURL", String.class).invoke(cef, url);
				loadedUrl = url;
			}
		} catch (ClassNotFoundException e) {
			failed = true;
			status = "MCEF Modern fehlt im mods-Ordner";
		} catch (Throwable t) {
			fail(t);
		}
	}

	/** Zeichnet das Browserbild. Gibt false zurück, solange es (noch) nichts zu zeichnen gibt. */
	public static boolean draw(GuiGraphicsExtractor g, int x, int y, int w, int h, boolean flipY) {
		if (browser == null || failed || drawFailed) {
			return false;
		}
		try {
			Object view = browserClass.getMethod("getTextureView").invoke(browser);
			if (view == null) {
				return false;
			}
			if (blit == null) {
				prepareBlit();
			}
			Class<?>[] types = blit.getParameterTypes();
			Object[] args = new Object[types.length];
			int[] ints = {x, y, x + w, y + h};
			float[] floats = flipY ? new float[] {0f, 1f, 1f, 0f} : new float[] {0f, 1f, 0f, 1f}; // u1, u2, v1, v2
			int intIndex = 0;
			int floatIndex = 0;
			for (int i = 0; i < types.length; i++) {
				Class<?> p = types[i];
				String name = p.getSimpleName();
				if (name.equals("GpuTextureView")) {
					args[i] = view;
				} else if (name.equals("GpuSampler")) {
					args[i] = sampler;
				} else if (name.equals("RenderPipeline")) {
					args[i] = pipeline;
				} else if (p == int.class) {
					args[i] = ints[intIndex++];
				} else if (p == float.class) {
					args[i] = floats[floatIndex++];
				} else {
					throw new IllegalStateException("unbekannter blit-Parameter " + p.getName());
				}
			}
			blit.invoke(g, args);
			status = "";
			return true;
		} catch (Throwable t) {
			drawFailed = true;
			Throwable root = unwrap(t);
			drawError = root.getClass().getSimpleName() + ": " + String.valueOf(root.getMessage());
			StreamFrameClient.LOGGER.error("Browserbild konnte nicht gezeichnet werden", t);
			return false;
		}
	}

	private static void prepareBlit() throws Exception {
		List<Method> candidates = new ArrayList<>();
		for (Method m : GuiGraphicsExtractor.class.getMethods()) {
			if (!m.getName().equals("blit")) {
				continue;
			}
			for (Class<?> p : m.getParameterTypes()) {
				if (p.getSimpleName().equals("GpuTextureView")) {
					candidates.add(m);
					break;
				}
			}
		}
		if (candidates.isEmpty()) {
			for (Method m : GuiGraphicsExtractor.class.getMethods()) {
				if (m.getName().equals("blit")) {
					StreamFrameClient.LOGGER.warn("blit-Variante: {}", m);
				}
			}
			throw new IllegalStateException("keine blit-Variante fuer Texturen gefunden");
		}
		Method best = candidates.get(0);
		for (Method m : candidates) {
			if (m.getParameterCount() < best.getParameterCount()) {
				best = m;
			}
		}
		StreamFrameClient.LOGGER.info("Browser nutzt blit-Variante: {}", best);

		for (Class<?> p : best.getParameterTypes()) {
			if (p.getSimpleName().equals("GpuSampler") && sampler == null) {
				sampler = findSampler();
			}
			if (p.getSimpleName().equals("RenderPipeline") && pipeline == null) {
				pipeline = Class.forName("net.minecraft.client.renderer.RenderPipelines").getField("GUI_TEXTURED").get(null);
			}
		}
		blit = best;
	}

	private static Object findSampler() throws Exception {
		Class<?> renderSystem = Class.forName("com.mojang.blaze3d.systems.RenderSystem");
		Object cache = renderSystem.getMethod("getSamplerCache").invoke(null);
		Method preferred = null;
		Method noArg = null;
		Method anyEnum = null;
		for (Method m : cache.getClass().getMethods()) {
			if (!m.getReturnType().getSimpleName().equals("GpuSampler")) {
				continue;
			}
			Class<?>[] ps = m.getParameterTypes();
			if (ps.length == 0 && noArg == null) {
				noArg = m;
			} else if (ps.length == 1 && ps[0].isEnum()) {
				if (m.getName().contains("ClampToEdge")) {
					preferred = m;
				} else if (anyEnum == null) {
					anyEnum = m;
				}
			}
		}
		Method use = preferred != null ? preferred : (anyEnum != null ? anyEnum : noArg);
		if (use == null) {
			throw new IllegalStateException("kein Sampler gefunden");
		}
		use.setAccessible(true);
		if (use.getParameterCount() == 0) {
			return use.invoke(cache);
		}
		Object[] constants = use.getParameterTypes()[0].getEnumConstants();
		Object chosen = constants[0];
		for (Object c : constants) {
			if (c.toString().equals("LINEAR")) {
				chosen = c;
			}
		}
		return use.invoke(cache, chosen);
	}

	// ---- Eingaben ----

	public static void focus(boolean focused) {
		quiet("setFocus", new Class<?>[] {boolean.class}, focused);
	}

	public static void mouseMoved(int bx, int by) {
		quiet("onMouseMoved", new Class<?>[] {int.class, int.class}, bx, by);
	}

	public static void mouseScrolled(int bx, int by, double amount) {
		quiet("onMouseScrolled", new Class<?>[] {int.class, int.class, double.class}, bx, by, amount);
	}

	public static void mouseClicked(MouseButtonEvent event, double bx, double by, boolean doubleClick) {
		quiet("onMouseClicked", new Class<?>[] {MouseButtonEvent.class, boolean.class}, withPosition(event, bx, by), doubleClick);
	}

	public static void mouseReleased(MouseButtonEvent event, double bx, double by) {
		quiet("onMouseReleased", new Class<?>[] {MouseButtonEvent.class}, withPosition(event, bx, by));
	}

	public static void keyPressed(KeyEvent event) {
		quiet("onKeyPressed", new Class<?>[] {KeyEvent.class}, event);
	}

	public static void keyReleased(KeyEvent event) {
		quiet("onKeyReleased", new Class<?>[] {KeyEvent.class}, event);
	}

	public static void charTyped(CharacterEvent event) {
		quiet("onCharTyped", new Class<?>[] {CharacterEvent.class}, event);
	}

	/** MCEF nutzt x und y des Ereignisses direkt als Browser-Pixel, deshalb rechnen wir sie vorher um. */
	private static MouseButtonEvent withPosition(MouseButtonEvent event, double x, double y) {
		try {
			RecordComponent[] components = MouseButtonEvent.class.getRecordComponents();
			if (components == null) {
				return event;
			}
			Class<?>[] types = new Class<?>[components.length];
			Object[] values = new Object[components.length];
			for (int i = 0; i < components.length; i++) {
				types[i] = components[i].getType();
				String name = components[i].getName();
				if (name.equals("x")) {
					values[i] = x;
				} else if (name.equals("y")) {
					values[i] = y;
				} else {
					values[i] = components[i].getAccessor().invoke(event);
				}
			}
			Constructor<MouseButtonEvent> constructor = MouseButtonEvent.class.getDeclaredConstructor(types);
			constructor.setAccessible(true);
			return constructor.newInstance(values);
		} catch (Throwable t) {
			if (!inputWarned) {
				inputWarned = true;
				StreamFrameClient.LOGGER.warn("Mausposition konnte nicht umgerechnet werden, Klicks sitzen evtl. falsch", t);
			}
			return event;
		}
	}

	private static void quiet(String name, Class<?>[] signature, Object... args) {
		if (browser == null || failed) {
			return;
		}
		try {
			browserClass.getMethod(name, signature).invoke(browser, args);
		} catch (Throwable t) {
			if (!inputWarned) {
				inputWarned = true;
				StreamFrameClient.LOGGER.warn("Eingabe '" + name + "' fehlgeschlagen", t);
			}
		}
	}

	private static void fail(Throwable t) {
		failed = true;
		Throwable root = unwrap(t);
		status = "MCEF-Fehler: " + root.getClass().getSimpleName();
		StreamFrameClient.LOGGER.error("Browser ist ausgefallen", t);
	}

	private static Throwable unwrap(Throwable t) {
		while (t instanceof InvocationTargetException && t.getCause() != null) {
			t = t.getCause();
		}
		return t;
	}
}
