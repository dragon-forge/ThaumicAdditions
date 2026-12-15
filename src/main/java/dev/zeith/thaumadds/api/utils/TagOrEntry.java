package dev.zeith.thaumadds.api.utils;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;

import java.util.List;

public record TagOrEntry<T>(Either<TagKey<T>, ResourceKey<T>> either)
{
	public static <T> Codec<TagOrEntry<T>> codec(ResourceKey<? extends Registry<T>> registry)
	{
		Codec<Either<TagKey<T>, ResourceKey<T>>> tagOrValue = ExtraCodecs.TAG_OR_ELEMENT_ID.xmap(
				l -> l.tag() ? Either.left(TagKey.create(registry, l.id())) : Either.right(ResourceKey.create(registry, l.id())),
				e -> e.map(t -> new ExtraCodecs.TagOrElementLocation(t.location(), true), r -> new ExtraCodecs.TagOrElementLocation(r.location(), false))
		);
		return tagOrValue.xmap(TagOrEntry::new, TagOrEntry::either);
	}
	
	public boolean test(Holder<T> holder)
	{
		return either.map(holder::is, holder::is);
	}
	
	public Iterable<? extends Holder<T>> getAll(RegistryAccess lookup)
	{
		return either.map(
				tag -> lookup
						.registry(tag.registry())
						.map(reg -> reg.getTagOrEmpty(tag))
						.orElse(List.of()),
				key -> lookup
						.holder(key)
						.map(List::of)
						.orElse(List.of())
		);
	}
}