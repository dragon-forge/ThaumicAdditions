package dev.zeith.thaumadds.content.aspect.effect;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.api.research.pool.AspectPoolAccess;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.api.aspect.effect.*;
import dev.zeith.thaumadds.init.AspectEffectTypesTA;
import dev.zeith.thaumadds.util.molang.MoExpression;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public record AspectEffectGiveAspects(TagKey<IAspect> filter, MoExpression aspects, MoExpression amount)
		implements IAspectEffect
{
	private static final TagKey<IAspect> ANY_ASPECT = TagKey.create(IAspect.REGISTRY_KEY, InfoTA.id("any_aspect"));
	public static final MapCodec<AspectEffectGiveAspects> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance
			.group(
					TagKey.codec(IAspect.REGISTRY_KEY).optionalFieldOf("filter", ANY_ASPECT).forGetter(AspectEffectGiveAspects::filter),
					EXPRESSION_CODEC.optionalFieldOf("aspects", MoExpression.ONE).forGetter(AspectEffectGiveAspects::aspects),
					EXPRESSION_CODEC.optionalFieldOf("amount", MoExpression.ONE).forGetter(AspectEffectGiveAspects::amount)
			).apply(instance, AspectEffectGiveAspects::new)
	);
	
	@Override
	public boolean apply(LivingEntity entity, @NotNull AspectEffectContext context)
	{
		if(!(entity instanceof ServerPlayer player)) return false;
		var registry = entity.registryAccess().registry(IAspect.REGISTRY_KEY).orElse(null);
		if(registry == null) return false;
		List<Holder<IAspect>> aspectList = new LinkedList<>();
		boolean wildcard = filter.equals(ANY_ASPECT);
		for(var loc : registry.asHolderIdMap())
			if(AspectPoolAccess.isDiscovered(player, loc) && (wildcard || loc.is(filter)))
				aspectList.add(loc);
		if(aspectList.isEmpty()) return false;
		
		final var q = context.createQuery(entity);
		final int distinctTypes = context.compute(aspects, q, 1);
		
		var aspects = AspectList.EMPTY;
		
		var rng = player.getRandom();
		for(int i = 0; i < distinctTypes && !aspectList.isEmpty(); i++)
		{
			Holder<IAspect> aspectToGive = aspectList.remove(rng.nextInt(aspectList.size()));
			int count = context.compute(amount, q, distinctTypes);
			aspects = aspects.add(aspectToGive, count);
		}
		
		if(!aspects.isEmpty()) AspectPoolAccess.grantAll(player, aspects);
		return !aspects.isEmpty();
	}
	
	@Override
	public AspectEffectType getType()
	{
		return AspectEffectTypesTA.ASPECTS;
	}
}