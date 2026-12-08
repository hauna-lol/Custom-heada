package com.headchanger.gui;

import com.headchanger.config.HeadChangerConfig;
import com.headchanger.config.HeadEntry;
import com.headchanger.gui.entries.ActiveHeadEntry;
import com.headchanger.gui.entries.ButtonRowEntry;
import com.headchanger.gui.entries.HeadLibraryEntry;
import com.headchanger.gui.entries.ImportEntry;
import com.headchanger.gui.entries.StatusEntry;
import com.headchanger.manager.HeadManager;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

/**
 * Builds the HeadChanger screen with Cloth Config: General / Head Library / Import Media / Active Head.
 * Opened from Mod Menu (Mods -> HeadChanger -> Configure). No commands anywhere.
 */
public final class HeadChangerConfigScreen {
	public enum Tab {GENERAL, LIBRARY, IMPORT, ACTIVE}

	private HeadChangerConfigScreen() {
	}

	public static Screen create(Screen parent) {
		return create(parent, Tab.GENERAL);
	}

	public static Screen create(Screen parent, Tab startTab) {
		HeadChangerConfig cfg = HeadManager.config();

		ConfigBuilder builder = ConfigBuilder.create()
				.setParentScreen(parent)
				.setTitle(Text.translatable("headchanger.title"))
				.setSavingRunnable(HeadManager::save);
		ConfigEntryBuilder eb = builder.entryBuilder();

		// Rebuilds the screen (used after deleting / saving a head) and returns to the given tab.
		java.util.function.Consumer<Tab> reopen =
				tab -> MinecraftClient.getInstance().setScreen(create(parent, tab));

		// ---- A. GENERAL ------------------------------------------------------------------
		ConfigCategory general = builder.getOrCreateCategory(Text.translatable("headchanger.category.general"));
		general.addEntry(eb.startBooleanToggle(Text.translatable("headchanger.general.enable"), cfg.enabled)
				.setDefaultValue(true)
				.setTooltip(Text.translatable("headchanger.general.enable.tooltip"))
				.setSaveConsumer(v -> cfg.enabled = v)
				.build());
		general.addEntry(eb.startBooleanToggle(Text.translatable("headchanger.general.replacement"), cfg.replacementEnabled)
				.setDefaultValue(true)
				.setTooltip(Text.translatable("headchanger.general.replacement.tooltip"))
				.setSaveConsumer(v -> cfg.replacementEnabled = v)
				.build());
		general.addEntry(eb.startBooleanToggle(Text.translatable("headchanger.general.others"), cfg.applyToOtherPlayers)
				.setDefaultValue(false)
				.setTooltip(Text.translatable("headchanger.general.others.tooltip"))
				.setSaveConsumer(v -> cfg.applyToOtherPlayers = v)
				.build());
		general.addEntry(new StatusEntry(() -> {
			HeadEntry selected = HeadManager.selected();
			Text name = selected == null
					? Text.translatable("headchanger.general.current.none")
					: Text.literal(selected.name);
			return Text.translatable("headchanger.general.current", name);
		}));
		general.addEntry(new StatusEntry(() -> Text.translatable(HeadManager.config().hidden
				? "headchanger.general.state.hidden" : "headchanger.general.state.visible")));
		general.addEntry(new ButtonRowEntry(List.of(
				new ButtonRowEntry.Spec(() -> Text.translatable("headchanger.button.hide"),
						() -> HeadManager.setHidden(true), () -> !HeadManager.config().hidden),
				new ButtonRowEntry.Spec(() -> Text.translatable("headchanger.button.unhide"),
						() -> HeadManager.setHidden(false), () -> HeadManager.config().hidden),
				new ButtonRowEntry.Spec(() -> Text.translatable("headchanger.button.reset"),
						HeadManager::resetOriginal)
		)));

		// ---- B. HEAD LIBRARY -------------------------------------------------------------
		ConfigCategory library = builder.getOrCreateCategory(Text.translatable("headchanger.category.library"));
		if (HeadManager.heads().isEmpty()) {
			library.addEntry(eb.startTextDescription(Text.translatable("headchanger.library.empty")).build());
		} else {
			for (HeadEntry head : List.copyOf(HeadManager.heads())) {
				library.addEntry(new HeadLibraryEntry(head, () -> reopen.accept(Tab.LIBRARY)));
			}
		}

		// ---- C. IMPORT MEDIA -------------------------------------------------------------
		ConfigCategory importCat = builder.getOrCreateCategory(Text.translatable("headchanger.category.import"));
		importCat.addEntry(new ImportEntry(() -> reopen.accept(Tab.LIBRARY)));

		// ---- D. ACTIVE HEAD --------------------------------------------------------------
		ConfigCategory active = builder.getOrCreateCategory(Text.translatable("headchanger.category.active"));
		active.addEntry(new ActiveHeadEntry(() -> reopen.accept(Tab.LIBRARY)));

		builder.setFallbackCategory(switch (startTab) {
			case GENERAL -> general;
			case LIBRARY -> library;
			case IMPORT -> importCat;
			case ACTIVE -> active;
		});
		return builder.build();
	}
}
