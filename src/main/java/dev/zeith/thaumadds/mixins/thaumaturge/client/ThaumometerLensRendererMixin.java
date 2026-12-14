package dev.zeith.thaumadds.mixins.thaumaturge.client;

import com.leclowndu93150.thaumaturge.api.research.scan.ScanTarget;
import com.leclowndu93150.thaumaturge.client.item.ThaumometerLensRenderer;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.zeith.thaumadds.api.item.IThaumometerDisplay;
import dev.zeith.thaumadds.api.utils.ThaumometerPatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThaumometerLensRenderer.class)
public class ThaumometerLensRendererMixin
{
	@Shadow
	private static void submitNodeLine(Font font, PoseStack poseStack, MultiBufferSource buffers, Component line) {throw new UnsupportedOperationException("Implemented via mixin");}
	
	@Inject(
			method = "submitReadout",
			at = @At(value = "INVOKE", target = "Lcom/leclowndu93150/thaumaturge/client/item/ThaumometerLensRenderer;readoutOf(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/leclowndu93150/thaumaturge/api/research/scan/ScanTarget;)Lcom/leclowndu93150/thaumaturge/client/item/ThaumometerLensRenderer$Readout;")
	)
	private static void TA_submitReadout(Minecraft minecraft, AbstractClientPlayer player, PoseStack poseStack, MultiBufferSource buffers, CallbackInfo ci, @Local ScanTarget target)
	{
		Font font = minecraft.font;
		var thaum = ThaumometerPatcher.RENDERED_THAUMOMETER.get();
		if(!thaum.isEmpty() && thaum.getItem() instanceof IThaumometerDisplay display)
		{
			var text = display.getTextDisplay(player, thaum, target);
			if(text != null) submitNodeLine(font, poseStack, buffers, text);
		}
	}
}