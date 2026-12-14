package dev.zeith.thaumadds.content.item.tool;

import com.leclowndu93150.thaumaturge.api.items.InfusionEnchantment;
import com.leclowndu93150.thaumaturge.content.equipment.*;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import dev.zeith.thaumadds.api.item.IComponentPatcherItem;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.zeith.hammerlib.core.adapter.TagAdapter;

public class ItemVoidElementalAxe
		extends ElementalAxeItem
		implements IComponentPatcherItem
{
	public static final int REPAIR_TICKS = 10;
	
	public ItemVoidElementalAxe(Properties properties)
	{
		super(properties);
		TagAdapter.bind(ItemTags.AXES, this);
	}
	
	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected)
	{
		if(entity == null || level.isClientSide || !stack.isDamaged() || level.getGameTime() % REPAIR_TICKS != 0 || !level.random.nextBoolean())
			return;
		VoidElementalTools.repair(level, entity.blockPosition(), stack);
	}
	
	@Override
	public void patchComponents(DataComponentPatch.Builder builder)
	{
		builder.set(TTDataComponents.INFUSION_ENCHANTMENTS.get(), InfusionEnchantments.EMPTY.with(InfusionEnchantment.BURROWING, 1).with(InfusionEnchantment.COLLECTOR, 1));
	}
}