package dev.zeith.thaumadds.mixins.thaumaturge.client;

import com.leclowndu93150.thaumaturge.client.item.ThaumometerHandRenderer;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.zeith.thaumadds.api.utils.ThaumometerPatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThaumometerHandRenderer.class)
public class ThaumometerHandRendererMixin
{
	@WrapOperation(
			method = {"isScanning", "onRenderHand"},
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z")
	)
	private static boolean TA_patchTickScanning(ItemStack instance, Item pItem, Operation<Boolean> original)
	{
		return ThaumometerPatcher.isThaumometer(instance, pItem, original);
	}
	
	@Inject(
			method = "renderLens",
			at = @At("HEAD")
	)
	private static void TA_preRenderLens(Minecraft mc, LocalPlayer player, ItemStack stack, PoseStack poseStack, MultiBufferSource buffers, int light, CallbackInfo ci)
	{
		ThaumometerPatcher.RENDERED_THAUMOMETER.set(stack);
	}
	
	@Inject(
			method = "renderLens",
			at = @At("TAIL")
	)
	private static void TA_postRenderLens(Minecraft mc, LocalPlayer player, ItemStack stack, PoseStack poseStack, MultiBufferSource buffers, int light, CallbackInfo ci)
	{
		ThaumometerPatcher.RENDERED_THAUMOMETER.remove();
	}
}
