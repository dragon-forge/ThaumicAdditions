package dev.zeith.thaumadds.api.utils;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.*;
import dev.zeith.thaumadds.util.molang.*;
import net.minecraft.util.ExtraCodecs;

import java.util.*;
import java.util.function.Function;

public class ThaumicCodecs
{
	public static final Codec<Integer> INTERVAL_RANGE = Codec.intRange(1, 72000);
	public static final MapCodec<Integer> COOLDOWN = Codec.intRange(0, 72000).optionalFieldOf("cooldown", 20);
	public static final MapCodec<Integer> INTERVAL = Codec.intRange(1, 72000).optionalFieldOf("interval", 20);
	public static final MapCodec<MoExpression> ON_WORK = MoExpression.LIST_SUPPORTING_CODEC.optionalFieldOf("on_work", MoExpression.ONE);
	public static final MapCodec<MoExpression> CONDITION = MoExpression.LIST_SUPPORTING_CODEC.optionalFieldOf("condition", MoExpression.ONE);
	public static final MapCodec<Map<MoVariable, MoExpression>> VARIABLES = Codec.unboundedMap(MoVariable.CODEC.validate(MoVariable.VARS_ONLY), MoExpression.CODEC).fieldOf("variables");
	public static final MapCodec<Map<MoVariable, MoExpression>> VARIABLES_OPT = Codec.unboundedMap(MoVariable.CODEC.validate(MoVariable.VARS_ONLY), MoExpression.CODEC)
	                                                                                 .optionalFieldOf("variables", Map.of());
	
	public static <T> Codec<List<T>> oneOrMultiple(Codec<T> base, boolean allowEmpty)
	{
		var c = Codec.either(base, Codec.list(base)).xmap((either) -> either.map(List::of, Function.identity()), (list) -> list.size() == 1 ? Either.left(list.getFirst()) : Either.right(list));
		if(!allowEmpty) c = ExtraCodecs.nonEmptyList(c);
		return c;
	}
}