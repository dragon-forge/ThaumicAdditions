package dev.zeith.thaumadds.api.utils;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.*;
import net.minecraft.core.*;
import net.minecraft.resources.*;
import net.minecraft.tags.TagKey;
import org.jetbrains.annotations.*;

import java.util.List;

public record TagOrEntryOrWildcard<T>(
		@NotNull ResourceKey<? extends Registry<T>> registry,
		@Nullable Either<TagKey<T>, ResourceKey<T>> either,
		boolean wildcard,
		boolean allowEmpty
)
{
	public static <T> Codec<TagOrEntryOrWildcard<T>> codec(final @NotNull ResourceKey<? extends Registry<T>> registry)
	{
		return Codec.STRING.comapFlatMap(str ->
				{
					if(str.equals("?")) return DataResult.success(new TagOrEntryOrWildcard<>(registry, null, true, true));
					if(str.equals("*")) return DataResult.success(new TagOrEntryOrWildcard<>(registry, null, true, false));
					if(str.startsWith("#"))
						return ResourceLocation
								.read(str.substring(1))
								.map(rl -> TagKey.create(registry, rl))
								.map(e -> new TagOrEntryOrWildcard<>(registry, Either.left(e), false, false));
					return ResourceLocation
							.read(str)
							.map(rl -> ResourceKey.create(registry, rl))
							.map(k -> new TagOrEntryOrWildcard<>(registry, Either.right(k), false, false));
				}, TagOrEntryOrWildcard::decoratedString
		);
	}
	
	public String decoratedString()
	{
		return wildcard || either == null ? (allowEmpty ? "?" : "*") : either.map(t -> "#" + t.location(), k -> k.location().toString());
	}
	
	public boolean test(Holder<T> holder)
	{
		if(wildcard || either == null)
			return allowEmpty || (holder != null && holder.isBound());
		return holder != null && either.map(holder::is, holder::is);
	}
	
	public Iterable<? extends Holder<T>> getAll(RegistryAccess lookup)
	{
		if(wildcard)
			return lookup.registryOrThrow(registry).asHolderIdMap();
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