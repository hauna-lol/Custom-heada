package com.headchanger.gui.entries;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/** A centered row of buttons whose labels / enabled state are re-evaluated every frame. */
public final class ButtonRowEntry extends HeadChangerEntry {
	public record Spec(Supplier<Text> label, Runnable action, BooleanSupplier enabled) {
		public Spec(Supplier<Text> label, Runnable action) {
			this(label, action, () -> true);
		}
	}

	private static final int BUTTON_WIDTH = 104;
	private static final int GAP = 6;

	private final List<Spec> specs;
	private final List<ButtonWidget> buttons = new ArrayList<>();

	public ButtonRowEntry(List<Spec> specs) {
		this.specs = specs;
		for (Spec spec : specs) {
			buttons.add(track(ButtonWidget.builder(spec.label().get(), b -> spec.action().run())
					.dimensions(0, 0, BUTTON_WIDTH, 20).build()));
		}
	}

	@Override
	public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight,
					   int mouseX, int mouseY, boolean isHovered, float delta) {
		super.render(context, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isHovered, delta);
		int total = buttons.size() * BUTTON_WIDTH + (buttons.size() - 1) * GAP;
		int startX = x + Math.max(0, (entryWidth - total) / 2);
		for (int i = 0; i < buttons.size(); i++) {
			ButtonWidget b = buttons.get(i);
			Spec spec = specs.get(i);
			b.setX(startX + i * (BUTTON_WIDTH + GAP));
			b.setY(y + 2);
			b.setMessage(spec.label().get());
			b.active = spec.enabled().getAsBoolean();
			b.render(context, mouseX, mouseY, delta);
		}
	}

	@Override
	public int getItemHeight() {
		return 28;
	}
}
