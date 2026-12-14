package dev.zeith.thaumadds.content.recipe.crafting;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import dev.zeith.thaumadds.init.ItemsTA;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import org.jetbrains.annotations.Nullable;

public record SaltInputs(AspectList aspects, int saltCount, NonNullList<ItemStack> nonSalts)
{
	@Nullable
	public static SaltInputs of(CraftingInput inv, int maxNonSaltItems)
	{
		NonNullList<ItemStack> nonSalts = NonNullList.create();
		AspectList aspects = AspectList.EMPTY;
		int salts = 0;
		int l = inv.size();
		for(int i = 0; i < l; ++i)
		{
			ItemStack stack = inv.getItem(i);
			if(stack.isEmpty()) continue;
			if(!stack.is(ItemsTA.VIS_SALT))
			{
				if(maxNonSaltItems-- <= 0) return null;
				nonSalts.add(stack);
			}
			++salts;
			var al = stack.get(TTDataComponents.ESSENTIA_CONTENTS);
			if(al != null) aspects = aspects.add(al.contents());
		}
		return new SaltInputs(aspects, salts, nonSalts);
	}
}