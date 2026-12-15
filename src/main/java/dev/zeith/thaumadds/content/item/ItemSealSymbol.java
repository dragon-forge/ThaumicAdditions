package dev.zeith.thaumadds.content.item;

import com.leclowndu93150.thaumaturge.api.aspect.AspectComponents;
import dev.zeith.thaumadds.content.item.base.IAspectTypedItem;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

public class ItemSealSymbol
		extends Item
		implements IAspectTypedItem
{
	public ItemSealSymbol(Properties pProperties)
	{
		super(pProperties);
	}
	
	@Override
	public Component getName(ItemStack pStack)
	{
		var asp = AspectUtil.getCrystalAspect(pStack);
		if(asp == null) return super.getName(pStack);
		return Component.translatable(this.getDescriptionId(pStack), AspectComponents.name(asp.aspect()));
	}
}