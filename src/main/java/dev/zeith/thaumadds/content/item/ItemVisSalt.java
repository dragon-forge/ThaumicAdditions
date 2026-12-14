package dev.zeith.thaumadds.content.item;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaList;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import dev.zeith.thaumadds.ThaumicAdditions;
import dev.zeith.thaumadds.api.aspect.effect.IAspectEffect;
import dev.zeith.thaumadds.init.*;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.core.Holder;
import net.minecraft.world.item.*;
import org.zeith.hammerlib.api.items.ITabItem;
import org.zeith.hammerlib.core.adapter.CreativeTabAdapter;

import java.util.Set;

public class ItemVisSalt
		extends Item
		implements ITabItem
{
	public static final int MAX_VIS = 32;
	
	public ItemVisSalt(Properties pProperties)
	{
		super(pProperties);
	}
	
	@Override
	public CreativeModeTab getItemCategory()
	{
		return ThaumicAdditions.MOD_TAB.tab();
	}
	
	public static int getItemColor(ItemStack stack, int layer)
	{
		if(layer == 0)
		{
			var ec = stack.get(TTDataComponents.ESSENTIA_CONTENTS);
			if(ec != null && !ec.isEmpty()) return AspectUtil.getColor(ec.contents());
		}
		
		return 0xFFFFFFFF;
	}
	
	@Override
	public void fillItemCategory(CreativeModeTab tab, Set<ItemStack> items)
	{
		if(!allowedIn(tab)) return;
		
		var registries = CreativeTabAdapter.contextRegistryAccess();
		var aspectRegistry = registries.lookupOrThrow(IAspect.REGISTRY_KEY);
		var aspects = aspectRegistry.listElements().toList();
		
		for(Holder<IAspect> aspect : aspects)
		{
			IAspectEffect effectMap = aspectRegistry.getData(DataMapsTA.ASPECT_EFFECTS, aspect.unwrapKey().orElseThrow());
			if(effectMap == null) continue;
			items.add(salt(aspect));
		}
	}
	
	public ItemStack salt(Holder<IAspect> aspect)
	{
		return salt(AspectList.of(new AspectInstance(aspect, 1)));
	}
	
	public ItemStack salt(AspectList aspects)
	{
		var it = new ItemStack(this);
		it.set(TTDataComponents.ESSENTIA_CONTENTS, new EssentiaList(aspects));
		return it;
	}
}