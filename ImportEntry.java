package com.headchanger.gui.entries;

import com.headchanger.HeadChanger;
import com.headchanger.manager.FileDialogs;
import com.headchanger.manager.HeadManager;
import com.headchanger.texture.HeadTextureManager;
import com.headchanger.texture.SkinImageException;
import com.headchanger.texture.SkinImageLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.text.Text;

import java.nio.file.Path;
import java.util.Locale;

/**
 * Import Media: [Import PNG] -> OS file dialog -> preview -> name -> [Save] / [Cancel].
 * Invalid images produce an error line, never a crash.
 */
public final class ImportEntry extends HeadChangerEntry {
	private static final int PREVIEW = 64;

	private final Runnable onSaved;
	private final ButtonWidget importButton;
	private final ButtonWidget saveButton;
	private final ButtonWidget cancelButton;
	private final TextFieldWidget nameField;

	private Path pendingPath;
	private String error;

	/** @param onSaved called after a successful save (the screen jumps to the library). */
	public ImportEntry(Runnable onSaved) {
		this.onSaved = onSaved;
		HeadTextureManager.clearPreview(); // fresh state every time the screen is built

		TextRenderer font = MinecraftClient.getInstance().textRenderer;
		importButton = track(ButtonWidget.builder(Text.translatable("headchanger.button.import"), b -> startPicking())
				.dimensions(0, 0, 110, 20).build());
		nameField = track(new TextFieldWidget(font, 0, 0, 150, 20, Text.translatable("headchanger.import.name")));
		nameField.setMaxLength(32);
		nameField.setPlaceholder(Text.translatable("headchanger.import.name.placeholder"));
		saveButton = track(ButtonWidget.builder(Text.translatable("headchanger.button.save"), b -> saveImport())
				.dimensions(0, 0, 80, 20).build());
		cancelButton = track(ButtonWidget.builder(Text.translatable("headchanger.button.cancel"), b -> cancel())
				.dimensions(0, 0, 80, 20).build());
	}

	private void startPicking() {
		error = null;
		FileDialogs.pickPng(this::onFilePicked, msg -> error = msg);
	}

	private void onFilePicked(Path path) {
		NativeImage image = null;
		try {
			image = SkinImageLoader.load(path);
			HeadTextureManager.setPreview(image); // takes ownership
			image = null;
			pendingPath = path;
			error = null;
			String file = path.getFileName().toString();
			int dot = file.toLowerCase(Locale.ROOT).lastIndexOf(".png");
			nameField.setText(dot > 0 ? file.substring(0, dot) : file);
		} catch (SkinImageException e) {
			clearPending();
			error = e.getMessage();
		} catch (RuntimeException e) {
			if (image != null) image.close();
			clearPending();
			error = "Could not load the image.";
			HeadChanger.LOGGER.warn("Import failed", e);
		}
	}

	private void saveImport() {
		if (pendingPath == null) return;
		if (nameField.getText().isBlank()) {
			error = Text.translatable("headchanger.import.error.name").getString();
			return;
		}
		try {
			HeadManager.addHead(nameField.getText(), pendingPath);
			clearPending();
			onSaved.run();
		} catch (SkinImageException e) {
			error = e.getMessage();
		}
	}

	private void cancel() {
		clearPending();
		error = null;
	}

	private void clearPending() {
		pendingPath = null;
		HeadTextureManager.clearPreview();
		nameField.setText("");
	}

	@Override
	public void render(DrawContext context, int index, int y, int x, int entryWidth, int entryHeight,
					   int mouseX, int mouseY, boolean isHovered, float delta) {
		super.render(context, index, y, x, entryWidth, entryHeight, mouseX, mouseY, isHovered, delta);
		TextRenderer font = MinecraftClient.getInstance().textRenderer;
		boolean hasFile = pendingPath != null && HeadTextureManager.preview() != null;
		int leftW = Math.max(120, entryWidth - PREVIEW - 12);

		// Row 1: Import button + file name
		importButton.setX(x);
		importButton.setY(y + 4);
		importButton.active = !FileDialogs.isOpen();
		importButton.render(context, mouseX, mouseY, delta);
		String fileLabel = FileDialogs.isOpen()
				? Text.translatable("headchanger.import.picking").getString()
				: hasFile ? pendingPath.getFileName().toString()
				: Text.translatable("headchanger.import.no_file").getString();
		context.drawTextWithShadow(font, font.trimToWidth(fileLabel, Math.max(10, leftW - 116)), x + 116, y + 10, 0xAAAAAA);

		// Row 2: name
		nameField.setX(x);
		nameField.setY(y + 32);
		nameField.setWidth(Math.min(leftW, 220));
		nameField.setEditable(hasFile);
		nameField.render(context, mouseX, mouseY, delta);

		// Row 3: Save / Cancel
		saveButton.setX(x);
		saveButton.setY(y + 58);
		saveButton.active = hasFile && !nameField.getText().isBlank();
		saveButton.render(context, mouseX, mouseY, delta);
		cancelButton.setX(x + 86);
		cancelButton.setY(y + 58);
		cancelButton.active = hasFile;
		cancelButton.render(context, mouseX, mouseY, delta);

		// Preview (right)
		HeadPreview.draw(context, HeadTextureManager.preview(), x + entryWidth - PREVIEW - 2, y + 6, PREVIEW);

		// Error line
		if (error != null) {
			context.drawTextWithShadow(font, font.trimToWidth(error, entryWidth), x, y + 84, 0xFF5555);
		}
	}

	@Override
	public int getItemHeight() {
		return 100;
	}
}
