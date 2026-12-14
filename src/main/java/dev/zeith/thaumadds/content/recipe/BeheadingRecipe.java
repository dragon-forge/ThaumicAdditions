package dev.zeith.thaumadds.content.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.content.recipe.input.EntityRecipeInput;
import dev.zeith.thaumadds.init.*;
import net.minecraft.advancements.critereon.EntityTypePredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.*;
import net.minecraft.world.level.storage.loot.functions.*;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.neoforge.common.conditions.ConditionalOps;

import java.util.*;

public record BeheadingRecipe(EntityTypePredicate entityType, ItemStack output, List<LootItemFunction> outputFunctions)
		implements ISpecialRecipe<EntityRecipeInput>
{
	public static final MapCodec<BeheadingRecipe> CODEC = RecordCodecBuilder.mapCodec(inst ->
			inst.group(
					EntityTypePredicate.CODEC.fieldOf("entity").forGetter(BeheadingRecipe::entityType),
					ItemStack.OPTIONAL_CODEC.fieldOf("result").forGetter(BeheadingRecipe::output),
					ConditionalOps.decodeListWithElementConditions(LootItemFunctions.ROOT_CODEC).optionalFieldOf("functions", List.of()).forGetter(BeheadingRecipe::outputFunctions)
			).apply(inst, BeheadingRecipe::new)
	);
	
	public static final StreamCodec<RegistryFriendlyByteBuf, BeheadingRecipe> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.fromCodecWithRegistries(EntityTypePredicate.CODEC), BeheadingRecipe::entityType,
			ItemStack.OPTIONAL_STREAM_CODEC, BeheadingRecipe::output,
			ByteBufCodecs.fromCodecWithRegistries(ConditionalOps.decodeListWithElementConditions(LootItemFunctions.ROOT_CODEC)), BeheadingRecipe::outputFunctions,
			BeheadingRecipe::new
	);
	
	@Override
	public boolean matches(EntityRecipeInput pInput, Level pLevel)
	{
		return entityType.matches(pInput.entity().getType());
	}
	
	@Override
	public ItemStack assemble(EntityRecipeInput pInput, HolderLookup.Provider pRegistries)
	{
		var out = output.copyWithCount(1);
		
		LootParams pars = pInput
				.lootParams()
				.withParameter(LootContextParams.THIS_ENTITY, Objects.requireNonNull(pInput.entity(), "pInput.entity()"))
				.withParameter(LootContextParams.TOOL, Objects.requireNonNull(pInput.tool(), "pInput.tool()"))
				.create(LootContextParamSetsTA.BEHEADING);
		
		LootContext ctx = new LootContext.Builder(pars)
				.create(Optional.of(InfoTA.id("beheading_recipes")));
		
		for(LootItemFunction func : outputFunctions) out = func.apply(out, ctx);
		
		return out;
	}
	
	@Override
	public ItemStack getResultItem(HolderLookup.Provider pRegistries)
	{
		return output.copyWithCount(1);
	}
	
	@Override
	public RecipeSerializer<?> getSerializer()
	{
		return RecipeTypesTA.BEHEADING;
	}
	
	@Override
	public RecipeType<?> getType()
	{
		return RecipeTypesTA.BEHEADING;
	}
}
