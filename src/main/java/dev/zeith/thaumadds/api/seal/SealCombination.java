package dev.zeith.thaumadds.api.seal;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.utils.TagOrEntry;

import java.util.Optional;

public record SealCombination(TagOrEntry<IAspect> first, Optional<TagOrEntry<IAspect>> second, Optional<TagOrEntry<IAspect>> third)
{
	public static final Codec<SealCombination> CODEC = RecordCodecBuilder.create(inst -> inst
			.group(
					TagOrEntry.codec(IAspect.REGISTRY_KEY).fieldOf("first").forGetter(SealCombination::first),
					TagOrEntry.codec(IAspect.REGISTRY_KEY).optionalFieldOf("second").forGetter(SealCombination::second),
					TagOrEntry.codec(IAspect.REGISTRY_KEY).optionalFieldOf("third").forGetter(SealCombination::third)
			).apply(inst, SealCombination::new)
	);
}