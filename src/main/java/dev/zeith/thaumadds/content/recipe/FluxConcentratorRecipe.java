package dev.zeith.thaumadds.content.recipe;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.content.recipe.input.FluxConcentratorRecipeInput;
import dev.zeith.thaumadds.init.*;
import dev.zeith.thaumadds.util.BlockHelper;
import lombok.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;

@RequiredArgsConstructor
public class FluxConcentratorRecipe
		implements ISpecialRecipe<FluxConcentratorRecipeInput>
{
	public static final StreamCodec<RegistryFriendlyByteBuf, BlockPredicate> BLOCK_PREDICATE_STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(BlockPredicate.CODEC);
	
	public static final MapCodec<FluxConcentratorRecipe> CODEC = RecordCodecBuilder.mapCodec(inst ->
			inst.group(
					BlockPredicate.CODEC.fieldOf("input").forGetter(o -> o.inputState),
					BlockState.CODEC.fieldOf("output").forGetter(o -> o.outputState),
					Ingredient.CODEC.fieldOf("ingredient").forGetter(o -> o.inputIngredient),
					ItemStack.OPTIONAL_CODEC.fieldOf("result").forGetter(o -> o.outputItem),
					Codec.BOOL.fieldOf("copy_props").forGetter(o -> o.copyProperties)
			).apply(inst, FluxConcentratorRecipe::new)
	);
	
	protected final BlockPredicate inputState;
	protected final BlockState outputState;
	
	@Getter
	protected final Ingredient inputIngredient;
	protected final ItemStack outputItem;
	protected final boolean copyProperties;
	
	public FluxConcentratorRecipe(RegistryFriendlyByteBuf buf)
	{
		inputState = BLOCK_PREDICATE_STREAM_CODEC.decode(buf);
		outputState = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), buf.readNbt());
		inputIngredient = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
		outputItem = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
		copyProperties = buf.readBoolean();
	}
	
	public void toNetwork(RegistryFriendlyByteBuf buf)
	{
		BLOCK_PREDICATE_STREAM_CODEC.encode(buf, inputState);
		buf.writeNbt(NbtUtils.writeBlockState(outputState));
		Ingredient.CONTENTS_STREAM_CODEC.encode(buf, inputIngredient);
		ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, outputItem);
		buf.writeBoolean(copyProperties);
	}
	
	@Override
	public boolean matches(FluxConcentratorRecipeInput pInput, Level pLevel)
	{
		return pLevel instanceof ServerLevel sl && inputState.test(sl, pInput.pos());
	}
	
	public BlockState getResultState(FluxConcentratorRecipeInput pInput, Level pLevel)
	{
		if(copyProperties)
			return BlockHelper.copyStateProperties(pLevel.getBlockState(pInput.pos()), this.outputState);
		return this.outputState;
	}
	
	public ItemStack getOutputItem()
	{
		return outputItem.copyWithCount(1);
	}
	
	@Override
	public RecipeSerializer<?> getSerializer()
	{
		return RecipeTypesTA.FLUX_CONCENTRATOR;
	}
	
	@Override
	public RecipeType<?> getType()
	{
		return RecipeTypesTA.FLUX_CONCENTRATOR;
	}
	
	@Override
	public NonNullList<Ingredient> getIngredients()
	{
		return NonNullList.of(Ingredient.EMPTY, this.inputIngredient);
	}
	
	@Override
	public ItemStack getResultItem(HolderLookup.Provider pRegistries)
	{
		return outputItem.copyWithCount(1);
	}
	
	@Override
	public ItemStack getToastSymbol()
	{
		return new ItemStack(BlocksTA.FLUX_CONCENTRATOR);
	}
}