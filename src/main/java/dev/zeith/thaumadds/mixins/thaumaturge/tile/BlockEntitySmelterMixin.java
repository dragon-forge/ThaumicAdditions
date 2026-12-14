package dev.zeith.thaumadds.mixins.thaumaturge.tile;

import com.leclowndu93150.thaumaturge.content.essentia.smeltery.BlockEntitySmelter;
import dev.zeith.thaumadds.api.tile.ICustomSmelterHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(BlockEntitySmelter.class)
public class BlockEntitySmelterMixin
{
	@Inject(
			method = "smeltOne",
			at = @At("HEAD"),
			cancellable = true
	)
	protected void TA_smeltOne(ServerLevel server, BlockPos pos, BlockState state, CallbackInfo ci)
	{
		if(this instanceof ICustomSmelterHandler sm)
		{
			sm.ta$smeltOne(server, pos, state);
			ci.cancel();
		}
	}
	@Inject(
			method = "handOverInterval",
			at = @At("RETURN"),
			cancellable = true
	)
	protected void TA_handOverInterval(CallbackInfoReturnable<Integer> cir)
	{
		if(this instanceof ICustomSmelterHandler sm)
		{
			cir.setReturnValue(sm.ta$handOverInterval(cir.getReturnValue()));
		}
	}
	
	@Inject(
			method = "smeltablePoints",
			at = @At("HEAD"),
			cancellable = true
	)
	protected void TA_smeltablePoints(CallbackInfoReturnable<Integer> cir)
	{
		if(this instanceof ICustomSmelterHandler sm)
		{
			cir.setReturnValue(sm.ta$smeltablePoints());
		}
	}
}
