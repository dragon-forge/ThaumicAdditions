package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.ThaumicCodecs;
import dev.zeith.thaumadds.util.molang.MoExpression;
import org.zeith.hammerlib.api.forge.CodecsHL;

public record SealEffectWisp(int color, int interval, MoExpression condition, MoExpression count, MoExpression x, MoExpression y, MoExpression z)
		implements ISealEffectCondition, ISealEffectInterval
{
	public static final MapCodec<SealEffectWisp> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					CodecsHL.HEX_INT_CODEC.fieldOf("color").forGetter(SealEffectWisp::color),
					ThaumicCodecs.INTERVAL_RANGE.optionalFieldOf("interval", 1).forGetter(SealEffectWisp::interval),
					ThaumicCodecs.CONDITION.forGetter(SealEffectWisp::condition),
					MoExpression.CODEC.fieldOf("count").forGetter(SealEffectWisp::count),
					MoExpression.CODEC.fieldOf("x").forGetter(SealEffectWisp::x),
					MoExpression.CODEC.fieldOf("y").forGetter(SealEffectWisp::y),
					MoExpression.CODEC.fieldOf("z").forGetter(SealEffectWisp::z)
			).apply(inst, SealEffectWisp::new)
	);
}