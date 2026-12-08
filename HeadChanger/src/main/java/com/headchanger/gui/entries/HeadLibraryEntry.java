package com.headchanger.gui.entries;

import com.headchanger.config.HeadEntry;
import com.headchanger.manager.HeadManager;
import com.headchanger.texture.HeadTextureManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** One row of the Head Library: thumbnail, name, [Select] and [Delete] (two-click confirm). */
public final class HeadLibraryEntry extends HeadChangerEntry {
	private static final int THUMB = 28;
	private static final int BTN_W = 62;
	private static final long CONFIRM_MS = 3000L;

	private final HeadEntry head;
	private final ButtonWidget selectButton;
	private final ButtonWidget deleteButton;
	private long confirmUntil = 0L;

	/** @param onDeleted called after the head was removed so the screen can rebuild its list. */
	public HeadLibraryEntry(HeadEntry head, Runnable onDeleted) {
		this.head = head;
		this.selectButton = track(ButtonWidget.builder(Text.translatable("headchanger.button.select"), b -> {
			HeadManager.select(head.id); // applied immediately (render-only)
		}).dimensions(0, 0, BTN_W, 20).build());
		this.deleteButton = track(ButtonWidget.builder(Text.translatable("headchanger.button.delete"), b -> {
			long now = System.currentTimeMillis();
			if (now < confirmUntil) {
				HeadManager.deleteHead(head.id);
				onDeleted.run();
			} else {
				confirmUntil = now + CONFIRM_MS;
			}
		}).dimensions(0, 0, BTN_W, 20).build());
	}

	private boolean isSelected() {
		return head.id.equals(HeadManager.config().selectedHeadId);
	}

	@Override
	public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight,
					   int mouseX, int mouseY, boolean isHovered, float delta) {
		super.render(context, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isHovered, delta);
		TextRenderer font = MinecraftClient.getInstance().textRenderer;
		boolean selected = isSelected();

		HeadTextureManager.Loaded tex = HeadTextureManager.getOrLoad(head);
		HeadPreview.draw(context, tex, x + 2, y + 3, THUMB);

		int textX = x + THUMB + 10;
		int textMaxW = Math.max(20, entryWidth - THUMB - 10 - (BTN_W * 2 + 10));
		context.drawTextWithShadow(font, font.trimToWidth(head.name, textMaxW), textX, y + 5, 0xFFFFFF);
		if (tex == null) {
			context.drawTextWithShadow(font, font.trimToWidth(Text.translatable("headchanger.library.broken").getString(), textMaxW),
					textX, y + 18, 0xFF5555);
		} else if (selected) {
			context.drawTextWithShadow(font, Text.translatable("headchanger.library.active_mark"), textX, y + 18, 0x55FF55);
		} else {
			context.drawTextWithShadow(font, font.trimToWidth(head.file, textMaxW), textX, y + 18, 0x888888);
		}

		int rightX = x + entryWidth - (BTN_W * 2 + 6);
		selectButton.setX(rightX);
		selectButton.setY(y + 7);
		selectButton.active = !selected && tex != null;
		selectButton.setMessage(Text.translatable(selected ? "headchanger.button.selected" : "headchanger.button.select"));
		selectButton.render(context, mouseX, mouseY, delta);

		deleteButton.setX(rightX + BTN_W + 6);
		deleteButton.setY(y + 7);
		deleteButton.setMessage(System.currentTimeMillis() < confirmUntil
				? Text.translatable("headchanger.button.confirm")
				: Text.translatable("headchanger.button.delete"));
		deleteButton.render(context, mouseX, mouseY, delta);
	}

	@Override
	public int getItemHeight() {
		return 40;
	}
}
