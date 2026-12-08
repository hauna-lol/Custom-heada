package com.headchanger.gui.entries;

import com.headchanger.texture.HeadTextureManager;
import net.minecraft.client.gui.DrawContext;

/** Draws the face (+ hat layer) of a skin texture as a small square thumbnail. */
public final class HeadPreview {
	private HeadPreview() {
	}

	public static void draw(DrawContext context, HeadTextureManager.Loaded tex, int x, int y, int size) {
		// frame
		context.fill(x - 1, y - 1, x + size + 1, y + size + 1, 0xFF000000);
		if (tex == null) {
			context.fill(x, y, x + size, y + size, 0xFF3A3A3A);
			return;
		}
		int s = Math.max(1, tex.size() / 64);
		int texSize = tex.size();
		// face: (8,8) 8x8 ; hat layer: (40,8) 8x8  (scaled for HD skins)
		context.drawTexture(tex.id(), x, y, size, size, 8f * s, 8f * s, 8 * s, 8 * s, texSize, texSize);
		context.drawTexture(tex.id(), x, y, size, size, 40f * s, 8f * s, 8 * s, 8 * s, texSize, texSize);
	}
}
