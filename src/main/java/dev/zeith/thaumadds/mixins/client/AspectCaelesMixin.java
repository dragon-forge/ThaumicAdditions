package dev.zeith.thaumadds.mixins.client;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.aspect.Aspect;
import dev.zeith.thaumadds.content.aspect.AspectColorHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Aspect.class)
public abstract class AspectCaelesMixin
		implements IAspect
{
	@Inject(
			method = "color",
			at = @At("RETURN"),
			cancellable = true
	)
	public void TAR_color(CallbackInfoReturnable<Integer> cir)
	{
		cir.setReturnValue(AspectColorHandler.transform(this, cir.getReturnValueI()));
	}
}