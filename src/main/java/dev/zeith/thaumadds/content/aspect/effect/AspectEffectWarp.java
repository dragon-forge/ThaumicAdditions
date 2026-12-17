package dev.zeith.thaumadds.content.aspect.effect;

import com.leclowndu93150.thaumaturge.api.warp.*;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.aspect.effect.*;
import dev.zeith.thaumadds.init.AspectEffectTypesTA;
import dev.zeith.thaumadds.util.molang.MoExpression;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public record AspectEffectWarp(MoExpression normal, MoExpression temporary, MoExpression permanent)
		implements IAspectEffect
{
	public static final MapCodec<AspectEffectWarp> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance
			.group(
					EXPRESSION_CODEC.optionalFieldOf("normal", MoExpression.ZERO).forGetter(AspectEffectWarp::normal),
					EXPRESSION_CODEC.optionalFieldOf("temporary", MoExpression.ZERO).forGetter(AspectEffectWarp::temporary),
					EXPRESSION_CODEC.optionalFieldOf("permanent", MoExpression.ZERO).forGetter(AspectEffectWarp::permanent)
			).apply(instance, AspectEffectWarp::new)
	);
	
	@Override
	public boolean apply(LivingEntity entity, @NotNull AspectEffectContext context)
	{
		if(!(entity instanceof ServerPlayer sp)) return false;
		var q = context.createQuery(entity);
		boolean given = false;
		
		int warp = context.compute(normal, q, 0);
		if(warp != 0)
		{
			WarpHelper.addWarp(sp, warp, WarpType.NORMAL);
			given = true;
		}
		
		warp = context.compute(temporary, q, 0);
		if(warp != 0)
		{
			WarpHelper.addWarp(sp, warp, WarpType.TEMPORARY);
			given = true;
		}
		
		warp = context.compute(permanent, q, 0);
		if(warp != 0)
		{
			WarpHelper.addWarp(sp, warp, WarpType.PERMANENT);
			given = true;
		}
		
		return given;
	}
	
	@Override
	public AspectEffectType getType()
	{
		return AspectEffectTypesTA.WARP;
	}
}