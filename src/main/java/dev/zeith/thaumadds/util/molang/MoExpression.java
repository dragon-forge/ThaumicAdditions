package dev.zeith.thaumadds.util.molang;

import com.google.common.base.Suppliers;
import com.mojang.serialization.*;
import dev.zeith.lzvm.LzVariableStore;
import dev.zeith.lzvm.jvm.*;
import org.zeith.hammeranims.core.molang.MolangExpressionParser;

import java.util.Objects;
import java.util.function.Supplier;

public record MoExpression(String expression, Supplier<LzFactory> factory)
		implements LzFactory
{
	public static final MoExpression ZERO = constant(0);
	public static final MoExpression ONE = constant(1);
	
	public static final Codec<MoExpression> CODEC = Codec.STRING
			.xmap(MoExpression::new, MoExpression::expression)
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
	
	public MoExpression(String expression)
	{
		this(expression, Suppliers.memoize(() -> MolangExpressionParser.parse(expression)));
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
		return new MoExpression(Double.toString(value), () -> store -> new ConstantExpression(value));
	}
}