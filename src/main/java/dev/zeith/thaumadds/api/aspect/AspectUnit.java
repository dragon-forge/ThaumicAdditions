package dev.zeith.thaumadds.api.aspect;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.resources.RegistryFixedCodec;
import org.jetbrains.annotations.*;

import java.util.Objects;

public final class AspectUnit
{
	public static final Codec<AspectUnit> CODEC = RecordCodecBuilder
			.create(builder -> builder
					.group(RegistryFixedCodec
							.create(IAspect.REGISTRY_KEY)
							.fieldOf("aspect")
							.forGetter(AspectUnit::aspect)
					)
					.apply(builder, AspectUnit::new));
	
	public static final StreamCodec<RegistryFriendlyByteBuf, AspectUnit> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.holderRegistry(IAspect.REGISTRY_KEY),
			AspectUnit::aspect,
			AspectUnit::new
	);
	
	private final Holder<@Nullable IAspect> aspect;
	
	public AspectUnit(Holder<@Nullable IAspect> aspect) {this.aspect = aspect;}
	
	public AspectInstance instance()
	{
		return new AspectInstance(aspect, 1);
	}
	
	@NotNull
	public static AspectUnit of(Holder<IAspect> aspect)
	{
		return new AspectUnit(aspect);
	}
	
	@Contract("_ -> _")
	public static AspectUnit of(@Nullable AspectInstance instance)
	{
		return instance != null ? new AspectUnit(instance.aspect()) : null;
	}
	
	public Holder<@Nullable IAspect> aspect()
	{
		return aspect;
	}
	
	@Override
	public boolean equals(Object obj)
	{
		if(obj == this) return true;
		if(obj == null || obj.getClass() != this.getClass()) return false;
		var that = (AspectUnit) obj;
		return Objects.equals(this.aspect, that.aspect);
	}
	
	@Override
	public int hashCode()
	{
		return Objects.hash(aspect);
	}
	
	@Override
	public String toString()
	{
		return "AspectUnit[" +
				"aspect=" + (aspect != null && aspect.isBound() ? aspect.getKey() : "unbound")
				+ ']';
	}
	
	public int color()
	{
		return aspect != null && aspect.isBound() ? aspect.value().color() : 0xFFFFFF;
	}
	
	public boolean is(Holder<IAspect> aspect)
	{
		return AspectUtil.same(this.aspect, aspect);
	}
}