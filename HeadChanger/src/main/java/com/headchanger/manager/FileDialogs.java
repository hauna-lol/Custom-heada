package com.headchanger.manager;

import net.minecraft.client.MinecraftClient;

import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Opens the operating-system file picker (native Windows dialog on Windows) on a background
 * thread so the game never freezes. Results are delivered back on the client thread.
 */
public final class FileDialogs {
	private static final AtomicBoolean OPEN = new AtomicBoolean(false);

	private FileDialogs() {
	}

	public static boolean isOpen() {
		return OPEN.get();
	}

	public static void pickPng(Consumer<Path> onPicked, Consumer<String> onError) {
		if (!OPEN.compareAndSet(false, true)) {
			return; // a dialog is already open
		}
		MinecraftClient client = MinecraftClient.getInstance();
		Thread thread = new Thread(() -> {
			try {
				if (GraphicsEnvironment.isHeadless()) {
					client.execute(() -> onError.accept("The file dialog is not available on this system."));
					return;
				}
				FileDialog dialog = new FileDialog((Frame) null, "Select a PNG (Minecraft skin / head texture)", FileDialog.LOAD);
				dialog.setFilenameFilter((dir, name) -> name.toLowerCase(Locale.ROOT).endsWith(".png"));
				dialog.setFile("*.png");
				dialog.setMultipleMode(false);
				dialog.setVisible(true); // blocks this helper thread only
				String file = dialog.getFile();
				String dir = dialog.getDirectory();
				dialog.dispose();
				if (file != null && dir != null) {
					Path path = Paths.get(dir, file);
					client.execute(() -> onPicked.accept(path));
				}
			} catch (Throwable t) {
				String msg = "Could not open the file dialog: " + t.getMessage();
				client.execute(() -> onError.accept(msg));
			} finally {
				OPEN.set(false);
			}
		}, "HeadChanger-FileDialog");
		thread.setDaemon(true);
		thread.start();
	}
}
