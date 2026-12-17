package dev.zeith.thaumadds.init;

import com.leclowndu93150.thaumaturge.registry.TTBlockEntities;
import dev.zeith.thaumadds.client.render.tile.*;
import dev.zeith.thaumadds.content.tile.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent;
import org.zeith.hammerlib.annotations.*;
import org.zeith.hammerlib.annotations.client.TileRenderer;
import org.zeith.hammerlib.api.forge.BlockAPI;
import org.zeith.hammerlib.core.adapter.BlockEntityAdapter;

@SimplyRegister
public interface TilesTA
{
	@RegistryName("vis_holder")
	BlockEntityType<TileVisHolder> VIS_HOLDER = BlockAPI.createBlockEntityType(TileVisHolder::new, BlocksTA.CRYSTAL_BLOCK, BlocksTA.VIS_CROP, BlocksTA.CRYSTAL_LAMP);
	
	@RegistryName("flux_concentrator")
	BlockEntityType<TileFluxConcentrator> FLUX_CONCENTRATOR = BlockAPI.createBlockEntityType(TileFluxConcentrator::new, BlocksTA.FLUX_CONCENTRATOR);
	
	@RegistryName("growth_chamber")
	BlockEntityType<TileGrowthChamber> GROWTH_CHAMBER = BlockAPI.createBlockEntityType(TileGrowthChamber::new, BlocksTA.GROWTH_CHAMBER);
	
	@RegistryName("shadow_enchanter")
	@TileRenderer(TESRShadowEnchanter.class)
	BlockEntityType<TileShadowEnchanter> SHADOW_ENCHANTER = BlockAPI.createBlockEntityType(TileShadowEnchanter::new, BlocksTA.SHADOW_ENCHANTER);
	
	@RegistryName("arcane_cake")
	BlockEntityType<TileArcaneCake> ARCANE_CAKE = BlockAPI.createBlockEntityType(TileArcaneCake::new, BlocksTA.ARCANE_CAKE);
	
	@RegistryName("smelter")
	BlockEntityType<TileSmelterTA> SMELTER = BlockAPI.createBlockEntityType(TileSmelterTA::new, BlocksTA.MITHRILLIUM_SMELTER, BlocksTA.ADAMINITE_SMELTER, BlocksTA.MITHMINITE_SMELTER);
	
	@RegistryName("essentia_combiner")
	@TileRenderer(TESREssentiaCombiner.class)
	BlockEntityType<TileEssentiaCombiner> ESSENTIA_COMBINER = BlockAPI.createBlockEntityType(TileEssentiaCombiner::new, BlocksTA.ESSENTIA_COMBINER);
	
	@RegistryName("essentia_sink")
	BlockEntityType<TileEssentiaSink> ESSENTIA_SINK = BlockAPI.createBlockEntityType(TileEssentiaSink::new, BlocksTA.ESSENTIA_SINK);
	
	@RegistryName("aura_charger")
	@TileRenderer(TESRAuraCharger.class)
	BlockEntityType<TileAuraCharger> AURA_CHARGER = BlockAPI.createBlockEntityType(TileAuraCharger::new, BlocksTA.AURA_CHARGER);
	
	@RegistryName("aura_disperser")
	BlockEntityType<TileAuraDisperser> AURA_DISPERSER = BlockAPI.createBlockEntityType(TileAuraDisperser::new, BlocksTA.AURA_DISPERSER);
	
	@RegistryName("crystal_crusher")
	@TileRenderer(TESRCrystalCrusher.class)
	BlockEntityType<TileCrystalCrusher> CRYSTAL_CRUSHER = BlockAPI.createBlockEntityType(TileCrystalCrusher::new, BlocksTA.CRYSTAL_CRUSHER);
	
	@RegistryName("crystal_bore")
	@TileRenderer(TESRCrystalBore.class)
	BlockEntityType<TileCrystalBore> CRYSTAL_BORE = BlockAPI.createBlockEntityType(TileCrystalBore::new, BlocksTA.CRYSTAL_BORE);
	
	@RegistryName("arcane_seal")
	@TileRenderer(TESRArcaneSeal.class)
	BlockEntityType<TileArcaneSeal> ARCANE_SEAL = BlockAPI.createBlockEntityType(TileArcaneSeal::new, BlocksTA.ARCANE_SEAL);
	
	@RegistryName("entity_summoner")
	@TileRenderer(TESREntitySummoner.class)
	BlockEntityType<TileEntitySummoner> ENTITY_SUMMONER = BlockAPI.createBlockEntityType(TileEntitySummoner::new, BlocksTA.ENTITY_SUMMONER);
	
	@RegistryName("darkness_generator")
	BlockEntityType<TileDarknessGenerator> DARKNESS_GENERATOR = BlockAPI.createBlockEntityType(TileDarknessGenerator::new, BlocksTA.DARKNESS_GENERATOR);
	
	static void bindExtras(BlockEntityTypeAddBlocksEvent e)
	{
		BlockEntityAdapter.addBlocksToEntityType(TTBlockEntities.JAR_VOID.value(), BlocksTA.MITHMINITE_JAR);
	}
}
