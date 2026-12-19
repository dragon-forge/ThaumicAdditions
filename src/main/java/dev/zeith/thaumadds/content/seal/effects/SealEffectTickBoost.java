package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.*;
import dev.zeith.thaumadds.util.molang.MoExpression;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;

public record SealEffectTickBoost(
		TagOrEntryOrWildcard<Block> selector,
		int radius,
		int interval,
		int searchInterval,
		int maxBoost,
		int boostedTicks,
		boolean effects,
		MoExpression onWork,
		MoExpression condition
)
		implements ISealEffect, ISealEffectInterval
{
	public static final MapCodec<SealEffectTickBoost> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					TagOrEntryOrWildcard.codec(Registries.BLOCK).fieldOf("selector").forGetter(SealEffectTickBoost::selector),
					Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectTickBoost::radius),
					ThaumicCodecs.INTERVAL.forGetter(SealEffectTickBoost::interval),
					ThaumicCodecs.INTERVAL_RANGE.optionalFieldOf("search_interval", 10).forGetter(SealEffectTickBoost::searchInterval),
					Codec.intRange(1, 32).fieldOf("max_boosts").forGetter(SealEffectTickBoost::maxBoost),
					Codec.intRange(1, 1000).optionalFieldOf("boosted_ticks", 1).forGetter(SealEffectTickBoost::boostedTicks),
					Codec.BOOL.optionalFieldOf("effects", true).forGetter(SealEffectTickBoost::effects),
					ThaumicCodecs.ON_WORK.forGetter(SealEffectTickBoost::onWork),
					ThaumicCodecs.CONDITION.forGetter(SealEffectTickBoost::condition)
			).apply(inst, SealEffectTickBoost::new)
	);
	
	public boolean isBoostable(ServerLevel level, BlockPos pos)
	{
		if(!level.isLoaded(pos)) return false;
		var state = level.getBlockState(pos);
		return !state.isAir() && selector.test(state.getBlockHolder());
	}
}