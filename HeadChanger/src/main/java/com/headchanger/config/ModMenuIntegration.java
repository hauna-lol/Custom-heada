package com.headchanger.config;

import com.headchanger.gui.HeadChangerConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Registers the "Configure" button in Mod Menu. */
public final class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return parent -> HeadChangerConfigScreen.create(parent);
	}
}
