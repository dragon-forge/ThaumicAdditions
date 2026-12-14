package dev.zeith.thaumadds.mixins.thaumaturge;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.zeith.thaumadds.api.aspect.IAspectReplacer;
import dev.zeith.thaumadds.content.aspect.AspectReplacersTA;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(targets = "com.leclowndu93150.thaumaturge.content.aspect.AspectIndexBuilder$RecursiveIndex")
public abstract class AspectRecursiveIndexBuilderMixin
		implements IAspectIndex
{
	@Shadow
	@Final
	private HolderLookup.Provider registries;
	
	@Shadow
	@Final
	private RecipeManager recipes;
	
	@WrapOperation(
			method = "resolve",
			at = @At(
					value = "INVOKE",
					target = "Lcom/leclowndu93150/thaumaturge/api/aspect/AspectList;merge(Lcom/leclowndu93150/thaumaturge/api/aspect/AspectList;)Lcom/leclowndu93150/thaumaturge/api/aspect/AspectList;"
			),
			slice = @Slice(
					from = @At(value = "INVOKE", target = "Lcom/leclowndu93150/thaumaturge/content/aspect/EquipmentAspects;bonusFor(Lnet/minecraft/world/item/Item;Lnet/minecraft/core/HolderLookup$Provider;)Lcom/leclowndu93150/thaumaturge/api/aspect/AspectList;"),
					to = @At(value = "INVOKE", target = "Lcom/leclowndu93150/thaumaturge/content/aspect/AspectIndexBuilder;cap(Lcom/leclowndu93150/thaumaturge/api/aspect/AspectList;Lnet/minecraft/core/HolderLookup$Provider;)Lcom/leclowndu93150/thaumaturge/api/aspect/AspectList;")
			)
	)
	protected AspectList resolveRemoving(AspectList instance, AspectList other, Operation<AspectList> original, Item item)
	{
		var merged = original.call(instance, other);
		
		for(IAspectReplacer replacer : AspectReplacersTA.all())
			merged = replacer.replaceAspects(item, recipes, registries, this, merged);
		
		return merged;
	}
}