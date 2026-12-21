package dev.zeith.thaumadds.client.screen.tome;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import dev.zeith.thaumadds.api.seal.SealCombination;
import dev.zeith.thaumadds.api.utils.TagOrEntryOrWildcard;
import net.minecraft.core.*;

import java.util.*;

public record ExpandedSealCombination(List<List<Holder<IAspect>>> symbols, Holder<SealCombination> holder)
{
	public SealCombination combo()
	{
		return holder.value();
	}
	
	public static ExpandedSealCombination expand(RegistryAccess registries, Holder<SealCombination> holder)
	{
		var combo = holder.value();
		List<List<Holder<IAspect>>> symbols = new ArrayList<>();
		for(TagOrEntryOrWildcard<IAspect> symbol : combo.symbols())
		{
			List<Holder<IAspect>> alts = new ArrayList<>();
			for(Holder<IAspect> h : symbol.getAll(registries)) alts.add(h);
			symbols.add(alts);
		}
		return new ExpandedSealCombination(Collections.unmodifiableList(symbols), holder);
	}
}