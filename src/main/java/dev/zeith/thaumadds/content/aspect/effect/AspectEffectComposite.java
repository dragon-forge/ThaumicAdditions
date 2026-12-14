package dev.zeith.thaumadds.content.aspect.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.aspect.effect.*;
import dev.zeith.thaumadds.init.AspectEffectTypesTA;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record AspectEffectComposite(List<IAspectEffect> children)
		implements IAspectEffect
{
	public static final MapCodec<AspectEffectComposite> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance
			.group(
					IAspectEffect.CODEC.sizeLimitedListOf(32).fieldOf("children").forGetter(AspectEffectComposite::children)
			).apply(instance, AspectEffectComposite::new)
	);
	
	@Override
	public boolean apply(LivingEntity entity, @NotNull AspectEffectContext context)
	{
		return children.stream().anyMatch(c -> c.apply(entity, context));
	}
	
	@Override
	public AspectEffectType getType()
	{
		return AspectEffectTypesTA.COMPOSITE;
	}
}