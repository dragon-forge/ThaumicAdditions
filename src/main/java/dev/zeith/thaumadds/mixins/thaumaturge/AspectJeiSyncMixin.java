package dev.zeith.thaumadds.mixins.thaumaturge;

import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.compat.jei.AspectJeiSync;
import com.leclowndu93150.thaumaturge.content.research.pool.AspectPools;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import dev.zeith.thaumadds.content.item.base.IAspectTypedItem;
import dev.zeith.thaumadds.init.ItemsTA;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AspectJeiSync.class)
public class AspectJeiSyncMixin
{
	@Inject(
			method = "gatedAspectOf",
			at = @At("HEAD"),
			cancellable = true
	)
	private static void TA_gatedAspectOf(ItemStack stack, CallbackInfoReturnable<ResourceLocation> cir)
	{
		if(stack.getItem() instanceof IAspectTypedItem ast)
		{
			AspectInstance ai = ast.getAspect(stack);
			if(ai != null) cir.setReturnValue(AspectPools.idOf(ai.aspect()));
		} else if(stack.is(ItemsTA.VIS_SALT))
		{
			var aspects = stack.get(TTDataComponents.ESSENTIA_CONTENTS);
			if(aspects == null || aspects.isEmpty()) return;
			cir.setReturnValue(AspectPools.idOf(aspects.contents().entries().getFirst().aspect()));
		}
	}
}