package com.headchanger.gui.entries;

import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Base class for the custom rows we add to the Cloth Config screen. These rows hold buttons / text
 * fields that act immediately (select, delete, hide...), so they carry no value to "save".
 */
public abstract class HeadChangerEntry extends AbstractConfigListEntry<Object> {
	protected final List<ClickableWidget> widgets = new ArrayList<>();

	protected HeadChangerEntry() {
		super(Text.empty(), false);
	}

	protected <W extends ClickableWidget> W track(W widget) {
		widgets.add(widget);
		return widget;
	}

	@Override
	public Object getValue() {
		return null;
	}

	@Override
	public Optional<Object> getDefaultValue() {
		return Optional.empty();
	}

	@Override
	public boolean isEdited() {
		return false;
	}

	@Override
	public List<? extends Element> children() {
		return widgets;
	}

	@Override
	public List<? extends Selectable> narratables() {
		return widgets;
	}
}
