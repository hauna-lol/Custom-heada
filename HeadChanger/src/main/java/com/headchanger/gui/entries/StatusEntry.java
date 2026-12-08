package com.headchanger.gui.entries;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.function.Supplier;

/** A single line of live text (re-evaluated every frame), e.g. "Current head: Obama". */
public final class StatusEntry extends HeadChangerEntry {
	private final Supplier<Text> text;

	public StatusEntry(Supplier<Text> text) {
		this.text = text;
	}

	@Override
	public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight,
					   int mouseX, int mouseY, boolean isHovered, float delta) {
		super.render(context, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isHovered, delta);
		var font = MinecraftClient.getInstance().textRenderer;
		context.drawTextWithShadow(font, text.get(), x, y + 6, 0xFFFFFF);
	}

	@Override
	public int getItemHeight() {
		return 22;
	}
}
