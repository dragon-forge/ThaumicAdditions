package dev.zeith.thaumadds.content.data;

import com.leclowndu93150.thaumaturge.api.research.IResearchEntry;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.resources.*;

public record AddendumUnlockEntry(Holder<IResearchEntry> target, ResourceLocation providedResearch, boolean silent)
{
	public static final Codec<AddendumUnlockEntry> CODEC = RecordCodecBuilder.create(instance -> instance
			.group(
					RegistryFixedCodec.create(IResearchEntry.REGISTRY_KEY).fieldOf("target").forGetter(AddendumUnlockEntry::target),
					ResourceLocation.CODEC.fieldOf("provides").forGetter(AddendumUnlockEntry::providedResearch),
					Codec.BOOL.optionalFieldOf("silent", false).forGetter(AddendumUnlockEntry::silent)
			).apply(instance, AddendumUnlockEntry::new)
	);
}