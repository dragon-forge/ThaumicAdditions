package dev.zeith.thaumadds.mixins.thaumaturge.client;

import com.leclowndu93150.thaumaturge.client.hud.ThaumometerAspectOverlay;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.zeith.thaumadds.api.utils.ThaumometerPatcher;
import net.minecraft.world.item.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ThaumometerAspectOverlay.class)
public class ThaumometerAspectOverlayMixin
{
	@WrapOperation(
			method = {"holdsThaumometer"},
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z")
	)
	private static boolean TA_patchTickScanning(ItemStack instance, Item pItem, Operation<Boolean> original)
	{
		return ThaumometerPatcher.isThaumometer(instance, pItem, original);
	}
}
