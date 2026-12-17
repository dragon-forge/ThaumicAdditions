package dev.zeith.thaumadds.content.aspect.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.aspect.effect.*;
import dev.zeith.thaumadds.init.AspectEffectTypesTA;
import dev.zeith.thaumadds.util.molang.MoExpression;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public record AspectEffectHurt(Holder<DamageType> damageType, MoExpression damageFunction)
		implements IAspectEffect
{
	public static final MapCodec<AspectEffectHurt> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance
			.group(
					DamageType.CODEC.fieldOf("damage").forGetter(AspectEffectHurt::damageType),
					EXPRESSION_CODEC.fieldOf("amount").forGetter(AspectEffectHurt::damageFunction)
			).apply(instance, AspectEffectHurt::new)
	);
	
	@Override
	public boolean apply(LivingEntity entity, @NotNull AspectEffectContext context)
	{
		var q = context.createQuery(entity);
		DamageSource src = new DamageSource(damageType, context.source(), context.indirectSource());
		float damage = Math.max(0, context.compute(damageFunction, q, 1.0F));
		if(damage <= 0 || !Float.isFinite(damage)) return false;
		return entity.hurt(src, damage);
	}
	
	@Override
	public AspectEffectType getType()
	{
		return AspectEffectTypesTA.HURT;
	}
}