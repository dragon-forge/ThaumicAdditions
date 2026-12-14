package dev.zeith.thaumadds.mixins.thaumaturge.client.iris;

import dev.zeith.thaumadds.api.utils.ThaumometerPatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.pathways.HandRenderer", remap = false)
public abstract class HandRendererMixin
{
	@Inject(
			method = "isHandTranslucent(Lnet/minecraft/world/InteractionHand;)Z",
			at = @At("HEAD"),
			cancellable = true,
			remap = false,
			require = 0)
	private void thaumaturge$translucentLens(InteractionHand hand, CallbackInfoReturnable<Boolean> cir)
	{
		Minecraft minecraft = Minecraft.getInstance();
		if(minecraft.player != null && ThaumometerPatcher.isThaumometer(minecraft.player.getItemInHand(hand)))
		{
			cir.setReturnValue(true);
		}
	}
	
	@Inject(
			method = "isHandTranslucent(Lnet/minecraft/world/item/ItemStack;)Z",
			at = @At("HEAD"),
			cancellable = true,
			remap = false,
			require = 0
	)
	private void thaumaturge$translucentLensLegacy(ItemStack stack, CallbackInfoReturnable<Boolean> cir)
	{
		if(ThaumometerPatcher.isThaumometer(stack))
		{
			cir.setReturnValue(true);
		}
	}
}