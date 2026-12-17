package dev.zeith.thaumadds.content.aspect.effect;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.aspect.effect.*;
import dev.zeith.thaumadds.init.AspectEffectTypesTA;
import dev.zeith.thaumadds.mixins.MobEffectInstanceAccessor;
import dev.zeith.thaumadds.util.molang.MoExpression;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public record AspectEffectPotion(MobEffectInstance effectInstance, EffectVariables values)
		implements IAspectEffect
{
	public static final MapCodec<AspectEffectPotion> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance
			.group(
					MobEffectInstance.CODEC.fieldOf("effect").forGetter(AspectEffectPotion::effectInstance),
					EffectVariables.CODEC.optionalFieldOf("variables", EffectVariables.NONE).forGetter(AspectEffectPotion::values)
			).apply(instance, AspectEffectPotion::new)
	);
	
	@Override
	public MobEffectInstance effectInstance()
	{
		return new MobEffectInstance(effectInstance);
	}
	
	@Override
	public boolean apply(LivingEntity entity, @NotNull AspectEffectContext context)
	{
		Holder<MobEffect> effect = effectInstance.getEffect();
		if(effect.value().isInstantenous())
		{
			effect.value().applyInstantenousEffect(context.source(), context.indirectSource(), entity, effectInstance.getAmplifier(), 1.0);
			return true;
		}
		
		var activeEffect = entity.getEffect(effect);
		
		ret:
		if(activeEffect != null)
		{
			if(activeEffect.is(MobEffects.NIGHT_VISION) && activeEffect.getDuration() < 300)
				break ret;
			if(activeEffect.getDuration() <= 40)
				break ret;
			return false;
		}
		
		var inst = new MobEffectInstance(effectInstance);
		MobEffectInstanceAccessor acc = (MobEffectInstanceAccessor) inst;
		
		var q = context.createQuery(entity);
		acc.setDuration(effectInstance.getDuration() + context.compute(values.durationFormula(), q, 0));
		acc.setAmplifier(context.compute(values.amplifierFormula(), q, 0));
		
		return entity.addEffect(inst);
	}
	
	@Override
	public AspectEffectType getType()
	{
		return AspectEffectTypesTA.POTION;
	}
	
	public record EffectVariables(MoExpression durationFormula, MoExpression amplifierFormula)
	{
		public static final EffectVariables NONE = new EffectVariables(MoExpression.ZERO, MoExpression.ZERO);
		
		public static final Codec<EffectVariables> CODEC = RecordCodecBuilder.create(instance -> instance
				.group(
						EXPRESSION_CODEC.optionalFieldOf("duration", MoExpression.ZERO).forGetter(EffectVariables::durationFormula),
						EXPRESSION_CODEC.optionalFieldOf("amplifier", MoExpression.ZERO).forGetter(EffectVariables::amplifierFormula)
				).apply(instance, EffectVariables::new)
		);
	}
}