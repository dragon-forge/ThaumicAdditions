package dev.zeith.thaumadds.mixins.thaumaturge.client;

import com.leclowndu93150.thaumaturge.client.hud.SanityHudOverlay;
import dev.zeith.thaumadds.content.item.armor.effect.base.ArmorEffectManager;
import dev.zeith.thaumadds.init.ArmorEffectsTA;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SanityHudOverlay.class)
public class SanityHudOverlayMixin
{
	@Inject(
			method = "visible",
			at = @At("HEAD"),
			cancellable = true
	)
	protected void TA_visible(Minecraft mc, LocalPlayer player, CallbackInfoReturnable<Boolean> cir)
	{
		if(ArmorEffectManager.isWearingAny(player, ArmorEffectsTA.SANITY_CHECKER))
			cir.setReturnValue(true);
	}
}