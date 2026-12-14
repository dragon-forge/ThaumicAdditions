package dev.zeith.thaumadds.content.item.tool;

import com.leclowndu93150.thaumaturge.content.equipment.ElementalHoeItem;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.zeith.hammerlib.core.adapter.TagAdapter;

public class ItemVoidElementalHoe
		extends ElementalHoeItem
{
	public static final int REPAIR_TICKS = 10;
	
	public ItemVoidElementalHoe(Properties properties)
	{
		super(properties);
		TagAdapter.bind(ItemTags.HOES, this);
	}
	
	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected)
	{
		if(entity == null || level.isClientSide || !stack.isDamaged() || level.getGameTime() % REPAIR_TICKS != 0 || !level.random.nextBoolean())
			return;
		VoidElementalTools.repair(level, entity.blockPosition(), stack);
	}
}