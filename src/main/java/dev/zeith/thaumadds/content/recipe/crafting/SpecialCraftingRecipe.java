package dev.zeith.thaumadds.content.recipe.crafting;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.crafting.*;
import net.neoforged.neoforge.network.codec.NeoForgeStreamCodecs;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.function.*;

public enum SpecialCraftingRecipe
		implements StringRepresentable
{
	APPLY_PHANTOM_INK("phantom_ink/apply", RecipeApplyPhantomInk::new),
	REMOVE_PHANTOM("phantom_ink/remove", RecipeRemovePhantom::new),
	DISENCHANTING("disenchanting_fabric", RecipeDisenchant::new),
	MIX_VIS_SALT("vis_salt/mix", RecipeSaltMix::new),
	APPLY_VIS_SALT("vis_salt/apply", RecipeSaltApply::new),
	;
	
	//<editor-fold desc="Scary codec stuff">
	public static final Codec<SpecialCraftingRecipe> CODEC = StringRepresentable.fromEnum(SpecialCraftingRecipe::values);
	
	static final MapCodec<SpecialCustomRecipeTA> MAP_CODEC = CODEC.dispatchMap("type", SpecialCustomRecipeTA::specialType, e -> e.mapCodec);
	static final StreamCodec<RegistryFriendlyByteBuf, SpecialCustomRecipeTA> STREAM_CODEC = StreamCodec.composite(
			NeoForgeStreamCodecs.enumCodec(SpecialCraftingRecipe.class), SpecialCustomRecipeTA::specialType,
			CraftingBookCategory.STREAM_CODEC, CustomRecipe::category,
			SpecialCraftingRecipe::create
	);
	
	public final String defaultId;
	final Function<CraftingBookCategory, SpecialCustomRecipeTA> factory;
	final MapCodec<SpecialCustomRecipeTA> mapCodec;
	
	SpecialCraftingRecipe(String defaultId, BiFunction<CraftingBookCategory, SpecialCraftingRecipe, SpecialCustomRecipeTA> factory)
	{
		this.defaultId = defaultId;
		this.factory = (cat) -> factory.apply(cat, this);
		this.mapCodec = RecordCodecBuilder.mapCodec(i -> i.group(CraftingBookCategory.CODEC.fieldOf("category").forGetter(SpecialCustomRecipeTA::category)).apply(i, this::create));
	}
	
	SpecialCustomRecipeTA create(CraftingBookCategory cat)
	{
		return factory.apply(cat);
	}
	
	public CustomRecipe createRecipe(CraftingBookCategory cat)
	{
		return factory.apply(cat);
	}
	
	static final RecipeSerializer<SpecialCustomRecipeTA> SERIALIZER = new RecipeSerializer<>()
	{
		@Override
		public MapCodec<SpecialCustomRecipeTA> codec()
		{
			return MAP_CODEC;
		}
		
		@Override
		public StreamCodec<RegistryFriendlyByteBuf, SpecialCustomRecipeTA> streamCodec()
		{
			return STREAM_CODEC;
		}
	};
	
	public static RecipeSerializer<?> getSerializer()
	{
		return SERIALIZER;
	}
	
	@Override
	public @NotNull String getSerializedName()
	{
		return name().toLowerCase(Locale.ROOT);
	}
	//</editor-fold>
}