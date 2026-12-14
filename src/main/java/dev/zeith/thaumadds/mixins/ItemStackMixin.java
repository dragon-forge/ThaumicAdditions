package dev.zeith.thaumadds.mixins;

import com.leclowndu93150.thaumaturge.api.items.RechargeAccess;
import dev.zeith.thaumadds.content.item.tool.ItemVisScribingTools;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;
import org.apache.logging.log4j.util.Cast;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin
		implements IItemStackExtension
{
	@Shadow
	public abstract Item getItem();
	
	@Inject(
			method = "isDamageableItem",
			at = @At("HEAD"),
			cancellable = true
	)
	public void TA_isDamageableItem(CallbackInfoReturnable<Boolean> cir)
	{
		if(getItem() instanceof ItemVisScribingTools)
			cir.setReturnValue(RechargeAccess.storedVis(Cast.cast(this)) > ItemVisScribingTools.RATIO);
	}
}