package com.headchanger.texture;

import com.headchanger.HeadChanger;
import com.headchanger.config.HeadEntry;
import com.headchanger.manager.HeadManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

/**
 * Owns every GPU texture created by the mod. One texture per library head (created lazily,
 * never duplicated) plus one temporary preview texture for the import screen.
 * All methods must be called on the client (render) thread.
 */
public final class HeadTextureManager {
	/** A registered texture and its edge length in pixels (64 for normal skins). */
	public record Loaded(Identifier id, int size) {
	}

	private static final Map<String, Loaded> CACHE = new HashMap<>();
	private static final Map<String, String> FAILED = new HashMap<>();

	private static final Identifier PREVIEW_ID = Identifier.of(HeadChanger.MOD_ID, "import_preview");
	private static Loaded preview;

	private HeadTextureManager() {
	}

	private static Identifier textureId(String headId) {
		return Identifier.of(HeadChanger.MOD_ID, "heads/" + headId);
	}

	/** Returns the texture of a library head, loading it from disk on first use. Null if unusable. */
	public static Loaded getOrLoad(HeadEntry entry) {
		if (entry == null || entry.id == null) {
			return null;
		}
		Loaded cached = CACHE.get(entry.id);
		if (cached != null) {
			return cached;
		}
		if (FAILED.containsKey(entry.id)) {
			return null;
		}

		NativeImage image = null;
		try {
			image = SkinImageLoader.load(HeadManager.pathOf(entry));
			int size = image.getWidth();
			NativeImageBackedTexture texture = new NativeImageBackedTexture(image); // takes ownership
			image = null;
			Identifier id = textureId(entry.id);
			MinecraftClient.getInstance().getTextureManager().registerTexture(id, texture);
			Loaded loaded = new Loaded(id, size);
			CACHE.put(entry.id, loaded);
			return loaded;
		} catch (Exception e) {
			if (image != null) {
				image.close();
			}
			FAILED.put(entry.id, String.valueOf(e.getMessage()));
			HeadChanger.LOGGER.warn("Could not load head texture '{}': {}", entry.id, e.getMessage());
			return null;
		}
	}

	public static String failureOf(HeadEntry entry) {
		return entry == null ? null : FAILED.get(entry.id);
	}

	/** Frees the texture of one head (used when it is deleted). */
	public static void release(String headId) {
		Loaded loaded = CACHE.remove(headId);
		FAILED.remove(headId);
		if (loaded != null) {
			MinecraftClient.getInstance().getTextureManager().destroyTexture(loaded.id());
		}
	}

	/** Drops the cache after a resource reload; textures are re-created lazily from disk. */
	public static void invalidateAll() {
		releaseAll();
	}

	/** Frees every texture owned by the mod. */
	public static void releaseAll() {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client != null && client.getTextureManager() != null) {
			for (Loaded loaded : CACHE.values()) {
				client.getTextureManager().destroyTexture(loaded.id());
			}
		}
		CACHE.clear();
		FAILED.clear();
		clearPreview();
	}

	// ---- import preview -------------------------------------------------------------------

	/** Registers the image as the import preview. Takes ownership of the image. */
	public static void setPreview(NativeImage image) {
		clearPreview();
		int size = image.getWidth();
		NativeImageBackedTexture texture = new NativeImageBackedTexture(image);
		MinecraftClient.getInstance().getTextureManager().registerTexture(PREVIEW_ID, texture);
		preview = new Loaded(PREVIEW_ID, size);
	}

	public static Loaded preview() {
		return preview;
	}

	public static void clearPreview() {
		if (preview != null) {
			MinecraftClient client = MinecraftClient.getInstance();
			if (client != null && client.getTextureManager() != null) {
				client.getTextureManager().destroyTexture(PREVIEW_ID);
			}
			preview = null;
		}
	}
}
