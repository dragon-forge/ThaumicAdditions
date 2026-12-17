package dev.zeith.thaumadds.content.data;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.mojang.serialization.Codec;
import dev.zeith.lzvm.op.LzVarOp;
import dev.zeith.thaumadds.util.molang.MoExpression;
import net.minecraft.core.Holder;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.util.ExtraCodecs;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammeranims.api.animation.interp.Query;

import java.util.Map;

public record ScalableAspectList(Map<Holder<IAspect>, MoExpression> aspects)
{
	public static Codec<ScalableAspectList> CODEC = ExtraCodecs
			.strictUnboundedMap(
					RegistryFixedCodec.create(IAspect.REGISTRY_KEY),
					MoExpression.CODEC
			)
			.xmap(ScalableAspectList::new, ScalableAspectList::aspects);
	
	public AspectList create(@Nullable Query query, int level)
	{
		if(query == null) query = new Query();
		query.setVariable("query.level", LzVarOp.readOnly(() -> level));
		
		AspectList list = AspectList.EMPTY;
		for(Map.Entry<Holder<IAspect>, MoExpression> a : aspects.entrySet())
		{
			double dval = a.getValue().instantiate(query).get();
			if(!Double.isFinite(dval) || dval < 0) continue;
			int val = Math.round((float) dval);
			if(val > 0) list = list.add(a.getKey(), val);
		}
		return list;
	}
}