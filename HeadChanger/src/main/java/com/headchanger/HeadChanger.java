package com.headchanger;

import com.headchanger.manager.HeadManager;
import com.headchanger.texture.HeadTextureManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * HeadChanger – client-side only. Entry point.
 * Nothing here talks to the server: the mod only changes how the player-head
 * item worn in the helmet slot is DRAWN on this client.
 */
public final class HeadChanger implements ClientModInitializer {
	public static final String MOD_ID = "headchanger";
	public static final Logger LOGGER = LoggerFactory.getLogger("HeadChanger");

	@Override
	public void onInitializeClient() {
		HeadManager.init();

		// Free GPU/native memory when the game closes.
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> HeadTextureManager.releaseAll());

		// Resource reloads (F3+T, resource pack change) can invalidate registered textures:
		// drop our cache so textures are lazily re-created from disk on next use.
		ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(
				new SimpleSynchronousResourceReloadListener() {
					@Override
					public Identifier getFabricId() {
						return Identifier.of(MOD_ID, "head_textures");
					}

					@Override
					public void reload(ResourceManager manager) {
						HeadTextureManager.invalidateAll();
					}
				});

		LOGGER.info("HeadChanger initialised ({} heads in library)", HeadManager.heads().size());
	}
}
