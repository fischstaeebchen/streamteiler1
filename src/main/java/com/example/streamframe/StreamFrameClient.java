package com.example.streamframe;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StreamFrameClient implements ClientModInitializer {
	public static final String MOD_ID = "streamframe";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static KeyMapping toggleKey;
	private static KeyMapping settingsKey;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

		toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.streamframe.toggle", InputConstants.Type.KEYSYM, InputConstants.KEY_F8, category));
		settingsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.streamframe.settings", InputConstants.Type.KEYSYM, InputConstants.KEY_F9, category));

		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath(MOD_ID, "frame"),
				OverlayRenderer::render);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			FrameConfig cfg = FrameConfig.get();
			while (toggleKey.consumeClick()) {
				cfg.visible = !cfg.visible;
				cfg.save();
			}
			while (settingsKey.consumeClick()) {
				client.gui.setScreen(new SettingsScreen(null));
			}
		});

		LOGGER.info("Stream-Fenster geladen (F8 ein/aus, F9 Einstellungen)");
	}
}
