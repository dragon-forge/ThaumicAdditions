package dev.zeith.thaumadds.content.item;

import com.leclowndu93150.thaumaturge.api.aspect.AspectComponents;
import dev.zeith.thaumadds.content.item.base.IAspectTypedItem;
import dev.zeith.thaumadds.init.BlocksTA;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;

public class ItemVisSeeds
		extends BlockItem
		implements IAspectTypedItem
{
	public ItemVisSeeds(Properties pProperties)
	{
		super(Blocks.AIR, pProperties);
	}
	
	@Override
	public Block getBlock()
	{
		return BlocksTA.VIS_CROP;
	}
	
	@Override
	public Component getName(ItemStack pStack)
	{
		var asp = AspectUtil.getCrystalAspect(pStack);
		if(asp == null) return super.getName(pStack);
		return Component.translatable(this.getOrCreateDescriptionId(), AspectComponents.name(asp.aspect()));
	}
}