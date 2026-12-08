package com.headchanger.manager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.headchanger.HeadChanger;
import com.headchanger.config.HeadChangerConfig;
import com.headchanger.config.HeadEntry;
import com.headchanger.texture.HeadTextureManager;
import com.headchanger.texture.SkinImageException;
import com.headchanger.texture.SkinImageLoader;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.texture.NativeImage;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * The head library + settings. Everything is persisted in
 * config/headchanger/headchanger.json and config/headchanger/heads/*.png.
 * Every mutation is saved immediately, so state survives restarts and crashes.
 */
public final class HeadManager {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Pattern SAFE_FILE = Pattern.compile("[a-z0-9_\\-]{1,64}\\.png");
	private static final int MAX_NAME_LENGTH = 32;

	private static Path configDir;
	private static Path headsDir;
	private static Path configFile;
	private static HeadChangerConfig config = new HeadChangerConfig();

	private HeadManager() {
	}

	public static synchronized void init() {
		configDir = FabricLoader.getInstance().getConfigDir().resolve("headchanger");
		headsDir = configDir.resolve("heads");
		configFile = configDir.resolve("headchanger.json");
		try {
			Files.createDirectories(headsDir);
		} catch (IOException e) {
			HeadChanger.LOGGER.error("Could not create {}", headsDir, e);
		}
		load();
	}

	public static HeadChangerConfig config() {
		return config;
	}

	// ---- persistence ----------------------------------------------------------------------

	public static synchronized void load() {
		HeadChangerConfig loaded = null;
		if (Files.isRegularFile(configFile)) {
			try (Reader reader = Files.newBufferedReader(configFile, StandardCharsets.UTF_8)) {
				loaded = GSON.fromJson(reader, HeadChangerConfig.class);
			} catch (IOException | JsonParseException e) {
				HeadChanger.LOGGER.warn("headchanger.json is unreadable, starting fresh (backup kept): {}", e.getMessage());
				try {
					Files.move(configFile, configDir.resolve("headchanger.json.broken"), StandardCopyOption.REPLACE_EXISTING);
				} catch (IOException ignored) {
				}
			}
		}
		config = sanitize(loaded == null ? new HeadChangerConfig() : loaded);
		save();
	}

	/** Removes entries that are malformed, duplicated or whose PNG vanished. Never throws. */
	private static HeadChangerConfig sanitize(HeadChangerConfig cfg) {
		List<HeadEntry> clean = new ArrayList<>();
		Set<String> seen = new HashSet<>();
		if (cfg.heads != null) {
			for (HeadEntry e : cfg.heads) {
				if (e == null || e.id == null || e.file == null) continue;
				if (!SAFE_FILE.matcher(e.file).matches()) continue;
				if (!seen.add(e.id)) continue;
				if (!Files.isRegularFile(headsDir.resolve(e.file))) continue;
				if (e.name == null || e.name.isBlank()) e.name = e.id;
				clean.add(e);
			}
		}
		cfg.heads = clean;
		if (cfg.selectedHeadId != null && find(cfg, cfg.selectedHeadId) == null) {
			cfg.selectedHeadId = null;
		}
		return cfg;
	}

	public static synchronized void save() {
		try {
			Files.createDirectories(configDir);
			Path tmp = configDir.resolve("headchanger.json.tmp");
			try (Writer writer = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
				GSON.toJson(config, writer);
			}
			try {
				Files.move(tmp, configFile, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (IOException atomicFailed) {
				Files.move(tmp, configFile, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException e) {
			HeadChanger.LOGGER.error("Could not save headchanger.json", e);
		}
	}

	// ---- queries --------------------------------------------------------------------------

	public static List<HeadEntry> heads() {
		return config.heads;
	}

	private static HeadEntry find(HeadChangerConfig cfg, String id) {
		for (HeadEntry e : cfg.heads) {
			if (e.id.equals(id)) return e;
		}
		return null;
	}

	public static HeadEntry find(String id) {
		return id == null ? null : find(config, id);
	}

	/** The selected head, or null when the original (server) texture should be shown. */
	public static HeadEntry selected() {
		return find(config.selectedHeadId);
	}

	public static Path pathOf(HeadEntry entry) {
		Path p = headsDir.resolve(entry.file).normalize();
		if (!p.startsWith(headsDir)) {
			throw new IllegalStateException("Illegal head path");
		}
		return p;
	}

	// ---- actions (all are render-only state; nothing is sent to the server) ---------------

	/** Selecting a head applies it immediately and also un-hides the head. */
	public static synchronized void select(String id) {
		if (find(id) == null) return;
		config.selectedHeadId = id;
		config.hidden = false;
		save();
	}

	/** Reset Original: drop the replacement and show the server's own head again. */
	public static synchronized void resetOriginal() {
		config.selectedHeadId = null;
		config.hidden = false;
		save();
	}

	public static synchronized void setHidden(boolean hidden) {
		config.hidden = hidden;
		save();
	}

	/**
	 * Validates the image, copies it into config/headchanger/heads/ and adds it to the library.
	 * @throws SkinImageException a readable message if the image/name is unusable
	 */
	public static synchronized HeadEntry addHead(String rawName, Path source) throws SkinImageException {
		String name = rawName == null ? "" : rawName.trim();
		if (name.isEmpty()) {
			throw new SkinImageException("Write a name first.");
		}
		if (name.length() > MAX_NAME_LENGTH) {
			name = name.substring(0, MAX_NAME_LENGTH);
		}

		// Validate first so nothing invalid is ever stored.
		NativeImage check = SkinImageLoader.load(source);
		check.close();

		String id = uniqueId(slug(name));
		String file = id + ".png";
		try {
			Files.createDirectories(headsDir);
			Files.copy(source, headsDir.resolve(file), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			throw new SkinImageException("Could not copy the file: " + e.getMessage(), e);
		}

		HeadEntry entry = new HeadEntry(id, name, file);
		config.heads.add(entry);
		save();
		return entry;
	}

	public static synchronized void deleteHead(String id) {
		HeadEntry entry = find(id);
		if (entry == null) return;
		config.heads.remove(entry);
		if (id.equals(config.selectedHeadId)) {
			config.selectedHeadId = null;
		}
		HeadTextureManager.release(id);
		try {
			Files.deleteIfExists(pathOf(entry));
		} catch (IOException e) {
			HeadChanger.LOGGER.warn("Could not delete {}: {}", entry.file, e.getMessage());
		}
		save();
	}

	// ---- helpers --------------------------------------------------------------------------

	private static String slug(String name) {
		String s = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_\\-]+", "_").replaceAll("^_+|_+$", "");
		if (s.isEmpty()) s = "head";
		return s.length() > 40 ? s.substring(0, 40) : s;
	}

	private static String uniqueId(String base) {
		String id = base;
		int n = 2;
		while (find(id) != null || Files.exists(headsDir.resolve(id + ".png"))) {
			id = base + "_" + n++;
		}
		return id;
	}
}
