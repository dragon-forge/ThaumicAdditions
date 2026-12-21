package dev.zeith.thaumadds.content.data;

import com.mojang.serialization.Codec;
import dev.zeith.thaumadds.api.utils.ThaumicCodecs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.List;
import java.util.function.Predicate;

public record ItemFilter(List<Ingredient> options)
		implements Predicate<ItemStack>
{
	public static final Codec<ItemFilter> CODEC = ThaumicCodecs
			.oneOrMultiple(Ingredient.CODEC_NONEMPTY, false)
			.xmap(ItemFilter::new, ItemFilter::options);
	
	@Override
	public boolean test(ItemStack stack)
	{
		for(var option : options)
			if(option.test(stack))
				return true;
		return false;
	}
}