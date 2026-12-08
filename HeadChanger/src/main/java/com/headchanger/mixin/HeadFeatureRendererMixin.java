package com.headchanger.mixin;

import com.headchanger.render.HeadChangerRender;
import net.minecraft.block.SkullBlock;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.SkullBlockEntityRenderer;
import net.minecraft.client.render.entity.feature.HeadFeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Render-only hook on the layer that draws the helmet-slot item of living entities.
 * - HEAD:     Hide  -> cancel drawing a worn player head.
 * - REDIRECT: Swap  -> use another texture for the skull's render layer.
 * Every injector uses require = 0 so a mismatch with another mod can never crash the game.
 */
@Mixin(HeadFeatureRenderer.class)
public abstract class HeadFeatureRendererMixin {

	@Unique
	private LivingEntity headchanger$current;

	@Inject(
			method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/entity/LivingEntity;FFFFFF)V",
			at = @At("HEAD"),
			cancellable = true,
			require = 0
	)
	private void headchanger$beforeRender(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
										  LivingEntity entity, float limbAngle, float limbDistance, float tickDelta,
										  float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
		HeadChangerRender.noteHookActive();
		if (HeadChangerRender.shouldHide(entity)) {
			this.headchanger$current = null;
			ci.cancel();
			return;
		}
		this.headchanger$current = entity;
	}

	@Inject(
			method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/entity/LivingEntity;FFFFFF)V",
			at = @At("RETURN"),
			require = 0
	)
	private void headchanger$afterRender(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
										 LivingEntity entity, float limbAngle, float limbDistance, float tickDelta,
										 float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
		this.headchanger$current = null;
	}

	@Redirect(
			method = "render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/entity/LivingEntity;FFFFFF)V",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/client/render/block/entity/SkullBlockEntityRenderer;getRenderLayer(Lnet/minecraft/block/SkullBlock$SkullType;Lnet/minecraft/component/type/ProfileComponent;)Lnet/minecraft/client/render/RenderLayer;"
			),
			require = 0
	)
	private RenderLayer headchanger$replaceSkullLayer(SkullBlock.SkullType type, ProfileComponent profile) {
		RenderLayer replacement = HeadChangerRender.replacementLayer(this.headchanger$current, type);
		return replacement != null ? replacement : SkullBlockEntityRenderer.getRenderLayer(type, profile);
	}
}
