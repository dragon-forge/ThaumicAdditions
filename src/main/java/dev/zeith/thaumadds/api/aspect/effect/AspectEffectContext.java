package dev.zeith.thaumadds.api.aspect.effect;

import dev.zeith.lzvm.op.LzVarOp;
import dev.zeith.thaumadds.ThaumicAdditions;
import dev.zeith.thaumadds.util.molang.MoExpression;
import lombok.*;
import net.minecraft.world.entity.*;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammeranims.api.animation.interp.*;

@With
@Builder(toBuilder = true)
public record AspectEffectContext(
		int amount, int maxAmount,
		@Nullable Entity source,
		@Nullable Entity indirectSource
)
{
	public Query createQuery(LivingEntity entity)
	{
		Query q = new QueryEntity(entity);
		q.setVariable("query.aspect_count", LzVarOp.readOnly(this::amount));
		q.setVariable("query.max_aspect_count", LzVarOp.readOnly(this::maxAmount));
		q.setVariable("query.aspect_saturation", LzVarOp.readOnly(() -> amount / (float) maxAmount));
		return q;
	}
	
	public double compute(MoExpression expression, Query q, double fallback)
	{
		try
		{
			return expression.instantiate(q).get();
		} catch(Exception e)
		{
			ThaumicAdditions.log.error("Failed to parse expression: {}", expression, e);
			return fallback;
		}
	}
	
	public float compute(MoExpression expression, Query q, float fallback)
	{
		try
		{
			return (float) expression.instantiate(q).get();
		} catch(Exception e)
		{
			ThaumicAdditions.log.error("Failed to parse expression: {}", expression, e);
			return fallback;
		}
	}
	
	public int compute(MoExpression expression, Query q, int fallback)
	{
		try
		{
			return (int) expression.instantiate(q).get();
		} catch(Exception e)
		{
			ThaumicAdditions.log.error("Failed to parse expression: {}", expression, e);
			return fallback;
		}
	}
}