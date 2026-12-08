package com.headchanger.config;

import java.util.ArrayList;
import java.util.List;

/** Persisted settings + library index (config/headchanger/headchanger.json). */
public final class HeadChangerConfig {
	/** Master switch. Off = vanilla rendering everywhere. */
	public boolean enabled = true;
	/** When false the selected head is kept but not drawn. */
	public boolean replacementEnabled = true;
	/** Hide the worn player head completely (render only). */
	public boolean hidden = false;
	/** Optional: also apply to player heads worn by other players (only on this screen). */
	public boolean applyToOtherPlayers = false;
	/** Id of the selected head, or null = original server texture. */
	public String selectedHeadId = null;
	public List<HeadEntry> heads = new ArrayList<>();
}
