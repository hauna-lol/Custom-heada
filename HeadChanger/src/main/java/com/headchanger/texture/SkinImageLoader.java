package com.headchanger.texture;

import net.minecraft.client.texture.NativeImage;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Reads a PNG from disk and converts it into a square skin texture that the vanilla
 * player-head model can sample (head UVs live in the top 64x16 region of a 64x64 skin).
 *
 * Accepted: 64x64 skins, legacy 64x32 skins and HD multiples (128x128, 128x64, ... up to 1024).
 * Everything else is rejected with a readable message.
 */
public final class SkinImageLoader {
	public static final long MAX_FILE_BYTES = 4L * 1024 * 1024;
	public static final int MAX_SIZE = 1024;

	private SkinImageLoader() {
	}

	/** Loads and normalises the PNG. The caller owns (must close or hand over) the returned image. */
	public static NativeImage load(Path path) throws SkinImageException {
		if (path == null || !Files.isRegularFile(path)) {
			throw new SkinImageException("File not found.");
		}
		try {
			long size = Files.size(path);
			if (size <= 0) {
				throw new SkinImageException("The file is empty.");
			}
			if (size > MAX_FILE_BYTES) {
				throw new SkinImageException("The file is too large (max 4 MB).");
			}
		} catch (IOException e) {
			throw new SkinImageException("Could not read the file: " + e.getMessage(), e);
		}

		NativeImage raw;
		try (InputStream in = Files.newInputStream(path)) {
			raw = NativeImage.read(in);
		} catch (IOException | RuntimeException e) {
			throw new SkinImageException("Not a valid PNG image.", e);
		}

		try {
			return normalize(raw);
		} finally {
			raw.close();
		}
	}

	private static NativeImage normalize(NativeImage raw) throws SkinImageException {
		int w = raw.getWidth();
		int h = raw.getHeight();

		boolean squareOrLegacy = (w == h) || (w == 2 * h);
		if (!squareOrLegacy || w < 64 || w % 64 != 0 || w > MAX_SIZE) {
			throw new SkinImageException("Unsupported size " + w + "x" + h
					+ ". Use a Minecraft skin: 64x64 or 64x32 (or an HD multiple).");
		}

		// Square output; a 64x32 legacy skin keeps its rows at the top (head UVs are identical).
		NativeImage out = new NativeImage(w, w, true);
		try {
			for (int y = 0; y < h; y++) {
				for (int x = 0; x < w; x++) {
					out.setColor(x, y, raw.getColor(x, y));
				}
			}
			// Same as vanilla skin loading: the base head layer (0,0)-(32,16) is forced opaque.
			int s = w / 64;
			for (int y = 0; y < 16 * s; y++) {
				for (int x = 0; x < 32 * s; x++) {
					out.setColor(x, y, out.getColor(x, y) | 0xFF000000);
				}
			}
			return out;
		} catch (RuntimeException e) {
			out.close();
			throw new SkinImageException("Could not process the image.", e);
		}
	}
}
