package dev.zeith.thaumadds.api.seal;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.api.seal.display.ISealDisplay;
import dev.zeith.thaumadds.api.seal.effect.ISealEffect;
import dev.zeith.thaumadds.api.utils.TagOrEntry;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

import java.util.*;

public record SealCombination(List<TagOrEntry<IAspect>> symbols, List<ISealEffect> effects, Optional<ISealDisplay> display)
{
	public static final ResourceKey<Registry<SealCombination>> REGISTRY_KEY = ResourceKey.createRegistryKey(InfoTA.id("seals"));
	
	public static final Codec<SealCombination> CODEC = RecordCodecBuilder.create(inst -> inst
			.group(
					TagOrEntry.codec(IAspect.REGISTRY_KEY).listOf().fieldOf("symbols").forGetter(SealCombination::symbols),
					ISealEffect.CODEC.listOf().fieldOf("effects").forGetter(SealCombination::effects),
					ISealDisplay.CODEC.optionalFieldOf("display").forGetter(SealCombination::display)
			).apply(inst, SealCombination::new)
	);
}