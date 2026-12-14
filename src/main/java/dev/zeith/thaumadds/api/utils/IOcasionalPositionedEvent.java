package dev.zeith.thaumadds.api.utils;

import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public interface IOcasionalPositionedEvent
{
	IOcasionalPositionedEvent DAWN = (world, pos, state, random) ->
	{
		float flux = AuraHelper.getFlux(world, pos);
		if(flux <= 0.001F) return;
		
		var day = world.isDay();
		float drainFlux = Math.min(flux, random.nextFloat() * (day ? 0.15F : 0.1F));
		if(drainFlux > 0.0F)
		{
			AuraHelper.drainFlux(world, pos, drainFlux, false);
			if(random.nextInt(day ? 96 : 64) == 0)
				AuraHelper.polluteAura(world, pos, 2 * random.nextFloat(), true);
		}
	};

	IOcasionalPositionedEvent TWILIGHT = (world, pos, state, random) ->
	{
		float targetFlux = AuraHelper.getAuraBase(world, pos) * 1.25F;
		float charge = Math.clamp(targetFlux - AuraHelper.getFlux(world, pos), 0, 0.1F);
		if(charge > 0.0F)
		{
			AuraHelper.polluteAura(world, pos, charge, true);
			if(random.nextInt(8) == 0)
				AuraHelper.polluteAura(world, pos, 4 * random.nextFloat(), true);
		}
	};

	void updateTick(Level world, BlockPos pos, BlockState state, RandomSource random);
}