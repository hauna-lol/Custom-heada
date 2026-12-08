package com.headchanger.config;

/** One saved head in the library (serialised into headchanger.json). */
public final class HeadEntry {
	/** Stable id, also the file name stem and texture path: [a-z0-9_-]+ */
	public String id;
	/** Display name chosen by the user. */
	public String name;
	/** File name inside config/headchanger/heads/ (e.g. "obama.png"). */
	public String file;

	public HeadEntry() {
	}

	public HeadEntry(String id, String name, String file) {
		this.id = id;
		this.name = name;
		this.file = file;
	}
}
