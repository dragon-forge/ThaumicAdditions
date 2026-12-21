package dev.zeith.thaumadds.mixins;

import dev.zeith.thaumadds.api.event.VibrationEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.vibrations.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.zeith.hammerlib.HammerLib;

@Mixin(VibrationSystem.Ticker.class)
public interface VibrationSystemTickerMixin
{
	@Inject(
			method = "receiveVibration",
			at = @At("HEAD"),
			cancellable = true
	)
	private static void TA_receiveVibration(ServerLevel pLevel, VibrationSystem.Data pData, VibrationSystem.User pUser, VibrationInfo pVibrationInfo, CallbackInfoReturnable<Boolean> cir)
	{
		if(HammerLib.postNeoEvent(new VibrationEvent(pLevel, pData, pUser, pVibrationInfo)).isCanceled())
			cir.setReturnValue(false);
	}
}