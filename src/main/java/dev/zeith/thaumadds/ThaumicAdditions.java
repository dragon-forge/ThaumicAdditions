package dev.zeith.thaumadds;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.misc.nitor.BlockNitor;
import com.leclowndu93150.thaumaturge.content.world.crystal.BlockCrystal;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import dev.zeith.thaumadds.api.event.DetermineLightColorEvent;
import dev.zeith.thaumadds.client.ClientProxyTA;
import dev.zeith.thaumadds.compat.base.TACompat;
import dev.zeith.thaumadds.content.item.tool.VoidElementalTools;
import dev.zeith.thaumadds.init.*;
import lombok.AccessLevel;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.CropBlock;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammerlib.api.items.CreativeTab;
import org.zeith.hammerlib.api.proxy.IProxy;
import org.zeith.hammerlib.compat.base.*;
import org.zeith.hammerlib.core.adapter.*;
import org.zeith.hammerlib.proxy.HLConstants;
import org.zeith.hammerlib.util.colors.ColorHelper;

@Slf4j(topic = "ThaumicAdditions", access = AccessLevel.PUBLIC)
@Mod(InfoTA.MOD_ID)
public class ThaumicAdditions
{
	public static final CommonProxyTA PROXY = IProxy.create(() -> ClientProxyTA::new, () -> CommonProxyTA::new);
	private static CompatList<TACompat> compats;
	
	@CreativeTab.RegisterTab
	public static final CreativeTab MOD_TAB = new CreativeTab(InfoTA.id("root"),
			builder -> builder
					.icon(() -> new ItemStack(ItemsTA.SEAL_GLOBE))
					.withTabsBefore(HLConstants.HL_TAB.id())
	);
	
	public ThaumicAdditions(IEventBus modBus)
	{
		GradleBuild.construct(getClass());
		modBus.addListener(GradleBuild::fingerprint);
		modBus.addListener(TilesTA::bindExtras);
		modBus.addListener(ItemsTA::modifyComponents);
		modBus.addListener(VoidElementalTools::modifyComponents);
		modBus.addListener(EntitiesTA::registerAttributes);
		modBus.addListener(this::registerPlantables);
		LanguageAdapter.registerMod(InfoTA.MOD_ID);
		PROXY.setup(modBus);
		
		modBus.addListener(this::addLights);
		
		compats = CompatList.gather(TACompat.class, CompatContext.builder(modBus).build());
	}
	
	private void addLights(DetermineLightColorEvent e)
	{
		var state = e.getBlockState();
		
		boolean set = false;
		float r = 0.0F, g = 0.0F, b = 0.0F, radBase = 0.0F, radFlicker = 0.0F;
		
		if(state.getBlock() instanceof BlockCrystal crb)
		{
			Holder.Reference<IAspect> holder = e.getRegistries().holder(crb.aspect()).orElse(null);
			IAspect aspect;
			if(holder != null && holder.isBound() && (aspect = holder.value()) != null)
			{
				set = true;
				
				int color = aspect.color();
				r = ColorHelper.getRed(color);
				g = ColorHelper.getGreen(color);
				b = ColorHelper.getBlue(color);
				
				int size = crb.growth(state);
				radBase = (size + 1) * 1.5F;
				radFlicker = size / 2.0F;
			}
		} else if(state.is(TTBlocks.PLANT_SHIMMERLEAF))
		{
			set = true;
			r = 0.1F;
			g = 0.3F;
			b = 0.3F;
			radBase = 3.0F;
			radFlicker = 2.0F;
		} else if(state.is(TTBlocks.PLANT_CINDERPEARL))
		{
			set = true;
			r = 0.5F;
			g = 0.3F;
			b = 0.0F;
			radBase = 5.0F;
			radFlicker = 2.0F;
		} else if(state.is(TTBlocks.PLANT_VISHROOM))
		{
			set = true;
			r = 0.4F;
			g = 0.0F;
			b = 0.4F;
			radBase = 3.0F;
			radFlicker = 2.0F;
		} else if(state.is(BlocksTA.PURIFLOWER))
		{
			set = true;
			int color = 0x00CCFF;
			r = ColorHelper.getRed(color);
			g = ColorHelper.getGreen(color);
			b = ColorHelper.getBlue(color);
			radBase = 4.0F;
			radFlicker = 1.0F;
		} else if(state.is(BlocksTA.TAINTKIN_LIT))
		{
			set = true;
			int color = 0xC47AFF;
			r = ColorHelper.getRed(color);
			g = ColorHelper.getGreen(color);
			b = ColorHelper.getBlue(color);
			radBase = 8.0F;
			radFlicker = 4.0F;
		} else if(state.getBlock() instanceof BlockNitor nitor)
		{
			int color = nitor.dyeColor();
			r = ColorHelper.getRed(color);
			g = ColorHelper.getGreen(color);
			b = ColorHelper.getBlue(color);
			
			set = true;
			radBase = 12.0F;
			radFlicker = 1.0F;
		}
		
		if(set)
		{
			e.setRed(r);
			e.setGreen(g);
			e.setBlue(b);
			e.setRadiusBase(radBase);
			e.setRadiusFlicker(radFlicker);
		}
	}
	
	public void registerPlantables(FMLLoadCompleteEvent e)
	{
		for(Item it : BuiltInRegistries.ITEM)
			if(it instanceof BlockItem bi && bi.getBlock() instanceof CropBlock)
				TagAdapter.bind(TagsTA.Items.PLANTABLE, it);
	}
	
	public static @NotNull CompatList<TACompat> compats()
	{
		return compats;
	}
}