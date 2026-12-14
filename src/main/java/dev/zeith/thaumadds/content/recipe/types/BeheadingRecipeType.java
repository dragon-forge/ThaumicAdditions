package dev.zeith.thaumadds.content.recipe.types;

import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.content.recipe.BeheadingRecipe;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.registrars.SerializableRecipeType;

public class BeheadingRecipeType
		extends SerializableRecipeType<BeheadingRecipe>
{
	@Override
	public void toNetwork(RegistryFriendlyByteBuf buf, BeheadingRecipe recipe)
	{
		BeheadingRecipe.STREAM_CODEC.encode(buf, recipe);
	}
	
	@Override
	public @Nullable BeheadingRecipe fromNetwork(RegistryFriendlyByteBuf buf)
	{
		return BeheadingRecipe.STREAM_CODEC.decode(buf);
	}
	
	@Override
	public StreamCodec<RegistryFriendlyByteBuf, BeheadingRecipe> streamCodec()
	{
		return BeheadingRecipe.STREAM_CODEC;
	}
	
	@Override
	public MapCodec<BeheadingRecipe> codec()
	{
		return BeheadingRecipe.CODEC;
	}
}