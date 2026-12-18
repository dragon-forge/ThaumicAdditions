package dev.zeith.thaumadds.util.molang;

import com.google.common.base.Suppliers;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.*;
import dev.zeith.lzvm.LzVariableStore;
import dev.zeith.lzvm.jvm.*;
import org.zeith.hammeranims.core.molang.MolangExpressionParser;

import java.util.*;
import java.util.function.*;
import java.util.stream.Collectors;

public record MoExpression(String expression, Supplier<LzFactory> factory, OptionalDouble constantValue)
		implements LzFactory
{
	public static final MoExpression ZERO = constant(0);
	public static final MoExpression ONE = constant(1);
	
	public static final Codec<MoExpression> CODEC = Codec
			.either(Codec.DOUBLE, Codec.STRING)
			.xmap(
					e -> e.map(MoExpression::new, MoExpression::new),
					e -> e.constantValue().isPresent() ? Either.left(e.constantValue().getAsDouble()) : Either.right(e.expression)
			)
			.validate(expr ->
			{
				try
				{
					expr.factory().get();
					return DataResult.success(expr);
				} catch(Throwable e)
				{
					return DataResult.error(() -> "Failed to parse expression " + expr.expression() + " -> " + e.getMessage());
				}
			});
	
	public static final Codec<List<MoExpression>> ONE_OR_LIST_CODEC = Codec
			.either(CODEC, CODEC.listOf())
			.xmap(
					e -> e.map(List::of, UnaryOperator.identity()),
					Either::right
			);
	
	public static final Codec<MoExpression> LIST_SUPPORTING_CODEC = ONE_OR_LIST_CODEC.xmap(MoExpression::collapse, List::of);
	
	public MoExpression(String expression)
	{
		this(expression, Suppliers.memoize(() -> MolangExpressionParser.parse(expression)), OptionalDouble.empty());
	}
	
	public MoExpression(double value)
	{
		this(Double.toString(value), Suppliers.memoize(() -> new ConstantExpression(value)), OptionalDouble.of(value));
	}
	
	@Override
	public LzExpression instantiate(LzVariableStore store)
	{
		return factory.get().instantiate(store);
	}
	
	@Override
	public boolean equals(Object o)
	{
		if(!(o instanceof MoExpression that)) return false;
		return Objects.equals(expression, that.expression);
	}
	
	@Override
	public int hashCode()
	{
		return Objects.hashCode(expression);
	}
	
	public static MoExpression constant(double value)
	{
		return new MoExpression(value);
	}
	
	public static MoExpression collapse(List<MoExpression> expressions)
	{
		if(expressions.isEmpty()) return ZERO;
		if(expressions.size() == 1) return expressions.getFirst();
		return new MoExpression(expressions.stream().map(MoExpression::expression).collect(Collectors.joining(";\n")));
	}
}