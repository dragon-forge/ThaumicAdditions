package dev.zeith.thaumadds.api.seal;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.TagOrEntryOrWildcard;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceKey;

import java.util.*;

public record SealCombination(
		List<TagOrEntryOrWildcard<IAspect>> symbols,
		Map<SealEffectType<?>, SealEffectHolder<?>> effects,
		String description
)
{
	public static final ResourceKey<Registry<SealCombination>> REGISTRY_KEY = ResourceKey.createRegistryKey(InfoTA.id("seals"));
	
	public static final Codec<SealCombination> CODEC = RecordCodecBuilder.create(inst -> inst
			.group(
					TagOrEntryOrWildcard.codec(IAspect.REGISTRY_KEY).listOf().fieldOf("symbols").forGetter(SealCombination::symbols),
					SealEffectHolder.EFFECT_MAP_CODEC.fieldOf("effects").forGetter(SealCombination::effects),
					Codec.STRING.optionalFieldOf("description", InfoTA.id("undefined").toLanguageKey("seal_combination")).forGetter(SealCombination::description)
			).apply(inst, SealCombination::new)
	);
	
	public boolean matches(List<Holder<IAspect>> symbols)
	{
		final int len = symbols.size();
		final var expect = symbols();
		if(len != expect.size()) return false;
		for(int i = 0; i < len; i++)
			if(!expect.get(i).test(symbols.get(i)))
				return false;
		return true;
	}
	
	public static Optional<Holder<SealCombination>> find(List<Holder<IAspect>> symbols, RegistryAccess registries)
	{
		symbols = boundOnly(symbols);
		for(Holder<SealCombination> combo : registries.registryOrThrow(REGISTRY_KEY).asHolderIdMap())
			if(combo.value().matches(symbols))
				return Optional.of(combo);
		return Optional.empty();
	}
	
	public static List<Holder<IAspect>> boundOnly(List<Holder<IAspect>> symbols)
	{
		int maxFound = 0;
		for(int i = 0, l = symbols.size(); i < l; i++)
		{
			if(symbols.get(i) != null) maxFound = i;
			else break;
		}
		return symbols.subList(0, maxFound + 1);
	}
}