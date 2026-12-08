package com.headchanger.manager;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.tinyfd.TinyFileDialogs;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Opens the operating-system file picker through LWJGL's tinyfd (bundled with Minecraft).
 * Minecraft runs with java.awt.headless=true, so AWT's FileDialog is not usable.
 * Runs on a background thread so the game never freezes; results return on the client thread.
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
				String result;
				try (MemoryStack stack = MemoryStack.stackPush()) {
					PointerBuffer filters = stack.mallocPointer(1);
					filters.put(stack.UTF8("*.png")).flip();
					result = TinyFileDialogs.tinyfd_openFileDialog(
							"Select a PNG (Minecraft skin / head texture)",
							"", filters, "PNG images", false);
				}
				if (result != null && !result.isBlank()) {
					Path path = Paths.get(result);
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
