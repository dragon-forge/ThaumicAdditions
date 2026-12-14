package dev.zeith.thaumadds.init;

import dev.zeith.thaumadds.InfoTA;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.parameters.*;

import java.util.function.BiConsumer;

public interface LootContextParamSetsTA
{
	LootContextParamSet BEHEADING = new LootContextParamSet.Builder()
			.required(LootContextParams.THIS_ENTITY)
			.required(LootContextParams.TOOL)
			.optional(LootContextParams.DAMAGE_SOURCE)
			.optional(LootContextParams.ATTACKING_ENTITY)
			.optional(LootContextParams.DIRECT_ATTACKING_ENTITY)
			.optional(LootContextParams.LAST_DAMAGE_PLAYER)
			.build();
	
	static void register(BiConsumer<ResourceLocation, LootContextParamSet> register)
	{
		register.accept(InfoTA.id("beheading"), BEHEADING);
	}
}