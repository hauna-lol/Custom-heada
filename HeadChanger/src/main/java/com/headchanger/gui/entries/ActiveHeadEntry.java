package com.headchanger.gui.entries;

import com.headchanger.config.HeadEntry;
import com.headchanger.manager.HeadManager;
import com.headchanger.texture.HeadTextureManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Active Head panel: preview, name, [Change] [Reset Original] [Hide/Unhide]. */
public final class ActiveHeadEntry extends HeadChangerEntry {
	private static final int PREVIEW = 56;
	private static final int BTN_W = 104;

	private final ButtonWidget changeButton;
	private final ButtonWidget resetButton;
	private final ButtonWidget hideButton;

	/** @param openLibrary opens the Head Library tab so another head can be chosen. */
	public ActiveHeadEntry(Runnable openLibrary) {
		changeButton = track(ButtonWidget.builder(Text.translatable("headchanger.button.change"), b -> openLibrary.run())
				.dimensions(0, 0, BTN_W, 20).build());
		resetButton = track(ButtonWidget.builder(Text.translatable("headchanger.button.reset"), b -> HeadManager.resetOriginal())
				.dimensions(0, 0, BTN_W, 20).build());
		hideButton = track(ButtonWidget.builder(Text.translatable("headchanger.button.hide"),
				b -> HeadManager.setHidden(!HeadManager.config().hidden)).dimensions(0, 0, BTN_W, 20).build());
	}

	@Override
	public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight,
					   int mouseX, int mouseY, boolean isHovered, float delta) {
		super.render(context, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isHovered, delta);
		TextRenderer font = MinecraftClient.getInstance().textRenderer;
		HeadEntry selected = HeadManager.selected();
		boolean hidden = HeadManager.config().hidden;

		HeadTextureManager.Loaded tex = selected == null ? null : HeadTextureManager.getOrLoad(selected);
		HeadPreview.draw(context, tex, x + 2, y + 6, PREVIEW);

		int textX = x + PREVIEW + 14;
		int textW = Math.max(20, entryWidth - PREVIEW - 16);
		Text name = selected == null
				? Text.translatable("headchanger.active.original")
				: Text.translatable("headchanger.active.name", selected.name);
		context.drawTextWithShadow(font, font.trimToWidth(name.getString(), textW), textX, y + 10, 0xFFFFFF);
		context.drawTextWithShadow(font, Text.translatable(hidden ? "headchanger.active.hidden" : "headchanger.active.visible"),
				textX, y + 24, hidden ? 0xFFAA00 : 0x55FF55);

		int by = y + 52;
		changeButton.setX(x);
		changeButton.setY(by);
		changeButton.active = !HeadManager.heads().isEmpty();
		changeButton.render(context, mouseX, mouseY, delta);

		resetButton.setX(x + BTN_W + 6);
		resetButton.setY(by);
		resetButton.active = selected != null || hidden;
		resetButton.render(context, mouseX, mouseY, delta);

		hideButton.setX(x + (BTN_W + 6) * 2);
		hideButton.setY(by);
		hideButton.setMessage(Text.translatable(hidden ? "headchanger.button.unhide" : "headchanger.button.hide"));
		hideButton.render(context, mouseX, mouseY, delta);
	}

	@Override
	public int getItemHeight() {
		return 80;
	}
}
