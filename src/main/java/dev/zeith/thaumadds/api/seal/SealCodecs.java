package dev.zeith.thaumadds.api.seal;

import com.mojang.serialization.*;
import dev.zeith.thaumadds.util.molang.*;

import java.util.Map;

public class SealCodecs
{
	public static final MapCodec<Integer> COOLDOWN = Codec.intRange(0, 72000).optionalFieldOf("cooldown", 20);
	public static final MapCodec<Integer> INTERVAL = Codec.intRange(1, 72000).optionalFieldOf("interval", 20);
	public static final MapCodec<MoExpression> ON_WORK = MoExpression.CODEC.optionalFieldOf("on_work", MoExpression.ZERO);
	public static final MapCodec<Map<MoVariable, MoExpression>> VARIABLES = Codec.unboundedMap(MoVariable.CODEC.validate(MoVariable.VARS_ONLY), MoExpression.CODEC).fieldOf("variables");
}