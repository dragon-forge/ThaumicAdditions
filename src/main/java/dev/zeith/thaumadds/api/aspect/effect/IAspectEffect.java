package dev.zeith.thaumadds.api.aspect.effect;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.mojang.serialization.Codec;
import dev.zeith.thaumadds.init.*;
import dev.zeith.thaumadds.util.molang.MoExpression;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public interface IAspectEffect
{
	Codec<MoExpression> EXPRESSION_CODEC = MoExpression.CODEC;
	Codec<IAspectEffect> CODEC = Codec.lazyInitialized(() -> RegistriesTA.ASPECT_EFFECT_TYPES.byNameCodec().dispatch("type", IAspectEffect::getType, AspectEffectType::codec));
	
	static Optional<IAspectEffect> forAspect(Holder<IAspect> aspectHolder)
	{
		return Optional.ofNullable(aspectHolder.getData(DataMapsTA.ASPECT_EFFECTS));
	}
	
	boolean apply(LivingEntity entity, @NotNull AspectEffectContext context);
	
	AspectEffectType getType();
}