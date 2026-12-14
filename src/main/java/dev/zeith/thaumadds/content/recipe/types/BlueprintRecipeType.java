package dev.zeith.thaumadds.content.recipe.types;

import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.content.recipe.BlueprintRecipe;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.registrars.SerializableRecipeType;

public class BlueprintRecipeType
		extends SerializableRecipeType<BlueprintRecipe>
{
	@Override
	public void toNetwork(RegistryFriendlyByteBuf buf, BlueprintRecipe recipe)
	{
		buf.writeResourceLocation(recipe.blueprintId());
		ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, recipe.result());
	}
	
	@Override
	public @Nullable BlueprintRecipe fromNetwork(RegistryFriendlyByteBuf buf)
	{
		var loc = buf.readResourceLocation();
		var stack = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
		return new BlueprintRecipe(loc, stack);
	}
	
	@Override
	public MapCodec<BlueprintRecipe> codec()
	{
		return BlueprintRecipe.CODEC;
	}
}