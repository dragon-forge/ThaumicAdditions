package dev.zeith.thaumadds.init;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.api.essentia.*;
import com.leclowndu93150.thaumaturge.content.essentia.item.ComponentEssentia;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import dev.zeith.thaumadds.content.item.ItemShadowBeamStaff;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.*;

import static dev.zeith.thaumadds.util.InventoryHelper.hybrid;

@EventBusSubscriber
public class CapabilitiesTA
{
	@SubscribeEvent
	public static void onRegisterCapabilities(RegisterCapabilitiesEvent e)
	{
		devices(e);
	}
	
	private static void devices(RegisterCapabilitiesEvent e)
	{
		EssentiaCapabilities.registerConduit(e, TilesTA.FLUX_CONCENTRATOR, (be, side) -> be.intake);
		EssentiaCapabilities.registerConduit(e, TilesTA.GROWTH_CHAMBER, (be, side) -> be);
		EssentiaCapabilities.registerConduit(e, TilesTA.ESSENTIA_COMBINER, (be, side) -> be);
		EssentiaCapabilities.registerConduit(e, TilesTA.ESSENTIA_SINK, (be, side) -> be);
		EssentiaCapabilities.registerConduit(e, TilesTA.AURA_CHARGER, (be, side) -> be);
		
		e.registerBlockEntity(AspectCapabilities.CONTAINER, TilesTA.GROWTH_CHAMBER, (be, side) -> be);
		e.registerBlockEntity(AspectCapabilities.CONTAINER, TilesTA.ESSENTIA_COMBINER, (be, side) -> be);
		e.registerBlockEntity(AspectCapabilities.CONTAINER, TilesTA.ESSENTIA_SINK, (be, side) -> be);
		e.registerBlockEntity(AspectCapabilities.CONTAINER, TilesTA.AURA_CHARGER, (be, side) -> be);
		e.registerBlockEntity(AspectCapabilities.CONTAINER, TilesTA.SHADOW_ENCHANTER, (be, side) -> be);
		e.registerBlockEntity(AspectCapabilities.CONTAINER, TilesTA.ENTITY_SUMMONER, (be, side) -> be);
		
		e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TilesTA.AURA_DISPERSER, (be, side) -> be.inventory);
		e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TilesTA.DARKNESS_GENERATOR, (be, side) -> hybrid(be.inventory, new int[] {0}, new int[] {1}));
		e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TilesTA.GROWTH_CHAMBER, (be, side) -> hybrid(be.inventory, new int[] {0}, new int[] {1}));
		e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TilesTA.CRYSTAL_CRUSHER, (be, side) -> hybrid(be.inventory, new int[] {0}, new int[] {1}));
		
		e.registerItem(EssentiaCapabilities.CONTAINER, fixedCrystalAspect(9), BlocksTA.CRYSTAL_BLOCK.asItem());
		e.registerItem(EssentiaCapabilities.CONTAINER, fixedCrystalAspect(5), ItemsTA.VIS_POD.asItem());
		e.registerItem(EssentiaCapabilities.CONTAINER, fixedCrystalAspect(2), ItemsTA.SEAL_SYMBOL.asItem());
		e.registerItem(EssentiaCapabilities.CONTAINER, (stack, ctx) -> visSalt(stack), ItemsTA.VIS_SALT);
		e.registerItem(EssentiaCapabilities.CONTAINER, ItemShadowBeamStaff::essentiaContainer, ItemsTA.SHADOW_BEAM_STAFF);
	}
	
	public static ICapabilityProvider<ItemStack, Void, IItemEssentia> fixedCrystalAspect(int count)
	{
		return (stack, ctx) -> fixedAspect(stack, count);
	}
	
	public static ComponentEssentia<AspectInstance> fixedAspect(ItemStack stack, int count)
	{
		return new ComponentEssentia<>(
				stack,
				TTDataComponents.CRYSTAL_ASPECT,
				entries -> AspectList.of(entries.withAmount(count)),
				aspects -> aspects.entries().getFirst().withAmount(1)
		);
	}
	
	public static ComponentEssentia<EssentiaList> visSalt(ItemStack stack)
	{
		return new ComponentEssentia<>(
				stack,
				TTDataComponents.ESSENTIA_CONTENTS,
				EssentiaList::contents,
				EssentiaList::new
		);
	}
}
