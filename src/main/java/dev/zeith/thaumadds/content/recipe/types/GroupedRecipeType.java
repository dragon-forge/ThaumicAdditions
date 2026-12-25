package dev.zeith.thaumadds.content.recipe.types;

import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.content.recipe.GroupedRecipe;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.registrars.SerializableRecipeType;

import java.util.*;

public class GroupedRecipeType
		extends SerializableRecipeType<GroupedRecipe>
{
	@Override
	public void toNetwork(RegistryFriendlyByteBuf buf, GroupedRecipe recipe)
	{
		buf.writeBoolean(recipe.scrolling());
		buf.writeInt(recipe.scrollIntervalMs());
		var r = recipe.recipes();
		buf.writeVarInt(r.size());
		for(ResourceLocation rl : r) buf.writeResourceLocation(rl);
	}
	
	@Override
	public @Nullable GroupedRecipe fromNetwork(RegistryFriendlyByteBuf buf)
	{
		var scrolling = buf.readBoolean();
		int scrollInterval = buf.readInt();
		var r = buf.readVarInt();
		List<ResourceLocation> recipes = new ArrayList<>(r);
		for(int i = 0; i < r; i++) recipes.add(buf.readResourceLocation());
		return new GroupedRecipe(recipes, scrolling, scrollInterval);
	}
	
	@Override
	public MapCodec<GroupedRecipe> codec()
	{
		return GroupedRecipe.MAP_CODEC;
	}
}
