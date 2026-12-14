package dev.zeith.thaumadds.mixins.thaumaturge.client;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.client.equipment.ArmorTrimColors;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.armortrim.TrimMaterial;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.zeith.hammerlib.event.listeners.TagsUpdateListener;
import org.zeith.hammerlib.util.mcf.Resources;

@Mixin(ArmorTrimColors.class)
public class ArmorTrimColorsMixin
{
	@Inject(
			method = "of(Lnet/minecraft/core/Holder;)I",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/item/armortrim/TrimMaterial;description()Lnet/minecraft/network/chat/Component;"
			),
			cancellable = true
	)
	private static void TA_addCaeles(Holder<TrimMaterial> material, CallbackInfoReturnable<Integer> cir, @Local TrimMaterial value)
	{
		if(value.description().getContents() instanceof TranslatableContents tc)
		{
			Object[] args = tc.getArgs();
			if(args.length == 1 && args[0] instanceof String s && s.startsWith("aspect="))
			{
				var loc = Resources.locationOrNull(s.substring(7));
				if(loc == null) return;
				
				var asp = TagsUpdateListener.getRegistryAccess().holder(ResourceKey.create(IAspect.REGISTRY_KEY, loc)).orElse(null);
				if(asp != null && asp.isBound())
					cir.setReturnValue(FastColor.ARGB32.opaque(asp.value().color()));
			}
		}
	}
}