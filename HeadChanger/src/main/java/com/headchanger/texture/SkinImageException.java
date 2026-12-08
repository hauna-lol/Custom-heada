package com.headchanger.texture;

/** A user-facing problem with an imported image (shown in the GUI instead of crashing). */
public final class SkinImageException extends Exception {
	public SkinImageException(String message) {
		super(message);
	}

	public SkinImageException(String message, Throwable cause) {
		super(message, cause);
	}
}
