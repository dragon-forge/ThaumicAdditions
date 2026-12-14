package dev.zeith.thaumadds.content.data;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.util.AspectUtil;

public record ScalableAspectList(
		AspectList fixed,
		AspectList multiplicative,
		AspectList expontential
)
{
	public static Codec<ScalableAspectList> CODEC = RecordCodecBuilder.<ScalableAspectList>create(inst -> inst
			.group(
					AspectUtil.ASPECT_AS_MAP_CODEC.optionalFieldOf("fixed", AspectList.EMPTY).forGetter(ScalableAspectList::fixed),
					AspectUtil.ASPECT_AS_MAP_CODEC.optionalFieldOf("multiplicative", AspectList.EMPTY).forGetter(ScalableAspectList::multiplicative),
					AspectUtil.ASPECT_AS_MAP_CODEC.optionalFieldOf("expontential", AspectList.EMPTY).forGetter(ScalableAspectList::expontential)
			).apply(inst, ScalableAspectList::new)
	).validate(l ->
	{
		if(l.multiplicative.isEmpty()
				&& l.fixed.isEmpty()
				&& l.expontential.isEmpty()
		) return DataResult.error(() -> "The ScalableAspectList parsed has no fixed, multiplicative or exponential cost.", l);
		return DataResult.success(l);
	});
	
	public AspectList create(int level)
	{
		AspectList list = fixed;
		list = list.add(AspectUtil.transformCounts(multiplicative, i -> i * level));
		list = list.add(AspectUtil.transformCounts(expontential, i -> (int) Math.pow(i, level)));
		return list;
	}
}