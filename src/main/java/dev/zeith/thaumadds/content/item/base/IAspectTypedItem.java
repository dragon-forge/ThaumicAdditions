package dev.zeith.thaumadds.content.item.base;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import dev.zeith.thaumadds.ThaumicAdditions;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.core.*;
import net.minecraft.world.item.*;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.items.ITabItem;
import org.zeith.hammerlib.event.listeners.TagsUpdateListener;

import java.util.*;

public interface IAspectTypedItem
		extends ITabItem
{
	@Override
	default CreativeModeTab getItemCategory()
	{
		return ThaumicAdditions.MOD_TAB.tab();
	}
	
	@Override
	default void fillItemCategory(CreativeModeTab tab, Set<ItemStack> items)
	{
		if(!allowedIn(tab)) return;
		Registry<IAspect> aspectRegistry = TagsUpdateListener.getRegistryAccess().registry(IAspect.REGISTRY_KEY).orElse(null);
		if(aspectRegistry == null) return;
		var idmap = aspectRegistry.asHolderIdMap();
		List<Holder<IAspect>> aspects = new ArrayList<>(idmap.size());
		for(Holder<IAspect> holder : idmap) aspects.add(holder);
		aspects.sort(AspectUtil.ASPECT_COMPARATOR);
		for(var holder : aspects) items.add(forAspect(holder));
	}
	
	default ItemStack forAspect(Holder<IAspect> holder)
	{
		return forAspect(holder, 1);
	}
	
	default ItemStack forAspect(Holder<IAspect> holder, int count)
	{
		var it = new ItemStack((Item) this);
		it.set(TTDataComponents.CRYSTAL_ASPECT, new AspectInstance(holder, count));
		return it;
	}
	
	default @Nullable AspectInstance getAspect(ItemStack stack)
	{
		return AspectUtil.getCrystalAspect(stack, false);
	}
	
	default @Nullable AspectInstance getAspect(ItemStack stack, boolean cycleIfMissing)
	{
		return AspectUtil.getCrystalAspect(stack, cycleIfMissing);
	}
}