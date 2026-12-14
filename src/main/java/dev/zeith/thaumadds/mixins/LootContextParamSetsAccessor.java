package dev.zeith.thaumadds.mixins;

import com.google.common.collect.BiMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.parameters.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(LootContextParamSets.class)
public interface LootContextParamSetsAccessor
{
	@Accessor("REGISTRY")
	static BiMap<ResourceLocation, LootContextParamSet> getRegistry()
	{
		throw new UnsupportedOperationException();
	}
}