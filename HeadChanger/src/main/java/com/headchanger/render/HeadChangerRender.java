package com.headchanger.render;

import com.headchanger.HeadChanger;
import com.headchanger.config.HeadChangerConfig;
import com.headchanger.config.HeadEntry;
import com.headchanger.manager.HeadManager;
import com.headchanger.texture.HeadTextureManager;
import net.minecraft.block.SkullBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;

/**
 * Pure render-time decisions used by the mixin. Nothing here reads or writes the ItemStack,
 * its components, the inventory or any packet: it only answers
 * "should this head be hidden?" and "which texture should be drawn instead?".
 */
public final class HeadChangerRender {
	private static boolean hookLogged = false;

	private HeadChangerRender() {
	}

	/** Logs once so you can confirm in latest.log that the mixin really attached. */
	public static void noteHookActive() {
		if (!hookLogged) {
			hookLogged = true;
			HeadChanger.LOGGER.info("Head render hook is active.");
		}
	}

	/** True when the worn player head must not be drawn at all. */
	public static boolean shouldHide(LivingEntity entity) {
		HeadChangerConfig cfg = HeadManager.config();
		return cfg.enabled && cfg.hidden && isTarget(entity, cfg);
	}

	/**
	 * The render layer that replaces the vanilla one, or null to keep vanilla behaviour
	 * (mod off, no head selected, not our entity, texture failed to load...).
	 */
	public static RenderLayer replacementLayer(LivingEntity entity, SkullBlock.SkullType type) {
		if (entity == null || type != SkullBlock.Type.PLAYER) {
			return null;
		}
		HeadChangerConfig cfg = HeadManager.config();
		if (!cfg.enabled || !cfg.replacementEnabled || !isTarget(entity, cfg)) {
			return null;
		}
		HeadEntry selected = HeadManager.selected();
		if (selected == null) {
			return null;
		}
		HeadTextureManager.Loaded texture = HeadTextureManager.getOrLoad(selected);
		if (texture == null) {
			return null;
		}
		// Same layer vanilla uses for skinned player heads.
		return RenderLayer.getEntityTranslucent(texture.id());
	}

	/** Own player always; other players only if the optional setting is on. Only player heads. */
	private static boolean isTarget(LivingEntity entity, HeadChangerConfig cfg) {
		if (!(entity instanceof AbstractClientPlayerEntity)) {
			return false;
		}
		if (!entity.getEquippedStack(EquipmentSlot.HEAD).isOf(Items.PLAYER_HEAD)) {
			return false;
		}
		return entity == MinecraftClient.getInstance().player || cfg.applyToOtherPlayers;
	}
}
