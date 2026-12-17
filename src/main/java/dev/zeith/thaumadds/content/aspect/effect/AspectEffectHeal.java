package dev.zeith.thaumadds.content.aspect.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.aspect.effect.*;
import dev.zeith.thaumadds.init.AspectEffectTypesTA;
import dev.zeith.thaumadds.util.molang.MoExpression;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public record AspectEffectHeal(MoExpression amountFunction)
		implements IAspectEffect
{
	public static final MapCodec<AspectEffectHeal> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance
			.group(
					EXPRESSION_CODEC.fieldOf("amount").forGetter(AspectEffectHeal::amountFunction)
			).apply(instance, AspectEffectHeal::new)
	);
	
	@Override
	public boolean apply(LivingEntity entity, @NotNull AspectEffectContext context)
	{
		var q = context.createQuery(entity);
		float recover = Math.max(0, context.compute(amountFunction, q, 1.0F));
		if(recover <= 0 || !Float.isFinite(recover)) return false;
		if(entity.getMaxHealth() - entity.getHealth() > 0.5F)
		{
			entity.heal(recover);
			return true;
		}
		return false;
	}
	
	@Override
	public AspectEffectType getType()
	{
		return AspectEffectTypesTA.HEAL;
	}
}