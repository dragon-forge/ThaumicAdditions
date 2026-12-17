package dev.zeith.thaumadds.util;

import com.mojang.serialization.*;

public class CodecsTA
{
	public static final MapCodec<Integer> COOLDOWN = Codec.intRange(0, 72000).optionalFieldOf("cooldown", 20);
	public static final MapCodec<Integer> INTERVAL = Codec.intRange(1, 72000).optionalFieldOf("interval", 20);
	public static final MapCodec<MoExpression> ON_WORK = MoExpression.CODEC.optionalFieldOf("on_work", MoExpression.ZERO);
}
