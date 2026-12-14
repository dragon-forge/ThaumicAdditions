package dev.zeith.thaumadds.mixins.thaumaturge;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.content.aspect.*;
import dev.zeith.thaumadds.api.aspect.IAspectReplacer;
import dev.zeith.thaumadds.content.aspect.AspectReplacersTA;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;

@Mixin(AspectIndexBuilder.class)
public class AspectIndexBuilderMixin
{
	@Inject(
			method = "build",
			at = @At("HEAD")
	)
	private static void TA_preBuild(RecipeManager recipes, HolderLookup.Provider registries, CallbackInfoReturnable<AspectIndex> cir)
	{
		for(IAspectReplacer replacer : AspectReplacersTA.all())
			replacer.prepareReplacer(recipes, registries);
	}
	
	@Inject(
			method = "collectBase",
			at = @At("RETURN")
	)
	private static void TA_collectBaseAux(HolderLookup.Provider registries, CallbackInfoReturnable<Map<Item, AspectList>> cir)
	{
		for(IAspectReplacer replacer : AspectReplacersTA.all())
			replacer.modifyBaseAspects(registries, cir.getReturnValue());
	}
}