package dev.zeith.thaumadds.mixins.thaumaturge.client;

import com.leclowndu93150.thaumaturge.client.render.research.RecipeDisplayCache;
import dev.zeith.thaumadds.content.recipe.GroupedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(RecipeDisplayCache.class)
public class RecipeDisplayCacheMixin
{
	@Inject(
			method = "lambda$get$1",
			at = @At("HEAD"),
			cancellable = true
	)
	private static void TA_patchRecipeGroups(ResourceLocation id, RecipeManager recipes, RecipeHolder<?> holder, CallbackInfoReturnable<List<RecipeHolder<?>>> cir)
	{
		if(holder.value() instanceof GroupedRecipe g)
			cir.setReturnValue(g.pickRecipes(recipes));
	}
}