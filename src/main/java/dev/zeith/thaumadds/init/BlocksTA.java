package dev.zeith.thaumadds.init;

import com.leclowndu93150.thaumaturge.registry.TTSoundTypes;
import dev.zeith.thaumadds.ThaumicAdditions;
import dev.zeith.thaumadds.api.utils.IOcasionalPositionedEvent;
import dev.zeith.thaumadds.content.block.*;
import dev.zeith.thaumadds.init.block.HiddenBlocksTA;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.MapColor;
import org.zeith.hammerlib.annotations.*;
import org.zeith.hammerlib.core.adapter.*;

import java.util.function.UnaryOperator;

import static java.util.function.UnaryOperator.identity;

@SuppressWarnings("SpellCheckingInspection")
@SimplyRegister(creativeTabs = @Ref(value = ThaumicAdditions.class, field = "MOD_TAB"))
public interface BlocksTA
		extends HiddenBlocksTA
{
	BlockBehaviour.Properties JAR = BlockBehaviour.Properties
			.of().mapColor(MapColor.NONE).strength(0.3F).sound(TTSoundTypes.JAR).noOcclusion();
	BlockBehaviour.Properties TOTEM = BlockBehaviour.Properties
			.of().mapColor(MapColor.WOOD).strength(1.5F, 3.0F).sound(SoundType.WOOD).randomTicks();
	
	@RegistryName("taintwood_planks")
	Block TAINTWOOD_PLANKS = plank(b -> b.itemTag(ItemTags.PLANKS).blockTag(BlockTags.PLANKS));
	
	@RegistryName("iron_framed_greatwood")
	Block IRON_FRAMED_GREATWOOD = plank(identity());
	
	@RegistryName("brass_plated_silverwood")
	Block BRASS_PLATED_SILVERWOOD = plank(identity());
	
	@RegistryName("chiseled_greatwood")
	Block CHISELED_GREATWOOD = plank(identity());
	
	@RegistryName("void_stone")
	Block VOID_STONE = rocky(identity());
	
	@RegistryName("mithrillium_block")
	BlockMaterial MITHRILLIUM_BLOCK = metalBlock(TagsTA.Blocks.STORAGE_BLOCKS_MITHRILLIUM, TagsTA.Items.STORAGE_BLOCKS_MITHRILLIUM);
	
	@RegistryName("adaminite_block")
	BlockMaterial ADAMINITE_BLOCK = metalBlock(TagsTA.Blocks.STORAGE_BLOCKS_ADAMINITE, TagsTA.Items.STORAGE_BLOCKS_ADAMINITE);
	
	@RegistryName("mithminite_block")
	BlockMaterial MITHMINITE_BLOCK = metalBlock(TagsTA.Blocks.STORAGE_BLOCKS_MITHMINITE, TagsTA.Items.STORAGE_BLOCKS_MITHMINITE);
	
	@RegistryName("crystal_block")
	BlockCrystalBlock CRYSTAL_BLOCK = new BlockCrystalBlock(BlockBehaviour.Properties
			.of().requiresCorrectToolForDrops().strength(2.0F, 3.0F).sound(TTSoundTypes.CRYSTAL).noOcclusion().isSuffocating(BlocksTA::never).isViewBlocking(BlocksTA::never)
	);
	
	@RegistryName("dawn_totem")
	BlockTotem DAWN_TOTEM = new BlockTotem(TOTEM, IOcasionalPositionedEvent.DAWN);
	
	@RegistryName("twilight_totem")
	BlockTotem TWILIGHT_TOTEM = new BlockTotem(TOTEM, IOcasionalPositionedEvent.TWILIGHT);
	
	@RegistryName("brass_jar")
	BlockJarTA BRASS_JAR = jar(275, false);
	
	@RegistryName("thaumium_jar")
	BlockJarTA THAUMIUM_JAR = jar(350, false);
	
	@RegistryName("eldritch_jar")
	BlockJarTA ELDRITCH_JAR = jar(500, false);
	
	@RegistryName("mithrillium_jar")
	BlockJarTA MITHRILLIUM_JAR = jar(1000, false);
	
	@RegistryName("adaminite_jar")
	BlockJarTA ADAMINITE_JAR = new BlockJarTA(JAR, 2000, false, BlockJarTA.ADAMINITE_JAR_GO_BOOM);
	
	@RegistryName("mithminite_jar")
	BlockJarTA MITHMINITE_JAR = jar(4000, true);
	
	@RegistryName("flux_concentrator")
	BlockFluxConcentrator FLUX_CONCENTRATOR = new BlockFluxConcentrator(device().noOcclusion());
	
	@RegistryName("void_anvil")
	Block VOID_ANVIL = new BlockVoidAnvil(BlockBehaviour.Properties.ofFullCopy(Blocks.ANVIL));
	
	@RegistryName("growth_chamber")
	BlockGrowthChamber GROWTH_CHAMBER = new BlockGrowthChamber(device());
	
	@RegistryName("shadow_enchanter")
	BlockShadowEnchanter SHADOW_ENCHANTER = new BlockShadowEnchanter(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(1.5F).noOcclusion().requiresCorrectToolForDrops());
	
	@RegistryName("mithrillium_smelter")
	Block MITHRILLIUM_SMELTER = smeltery(b -> b.efficiency(1.0F).vitiumRetentionFactor(0.75F).capacity(1000).handOverIntervalMultiplier(0.75F));
	
	@RegistryName("adaminite_smelter")
	Block ADAMINITE_SMELTER = smeltery(b -> b.efficiency(1.2F).vitiumRetentionFactor(0.85F).capacity(2000).handOverIntervalMultiplier(0.5F));
	
	@RegistryName("mithminite_smelter")
	Block MITHMINITE_SMELTER = smeltery(b -> b.efficiency(1.5F).vitiumRetentionFactor(1.0F).capacity(4000).handOverIntervalMultiplier(0.25F));
	
	@RegistryName("void_crop")
	BlockVoidCrop VOID_CROP = new BlockVoidCrop(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.CROP));
	
	@RegistryName("puriflower")
	Block PURIFLOWER = new BlockPuriflower(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS).lightLevel(s -> 8));
	
	@RegistryName("arcane_cake")
	BlockArcaneCake ARCANE_CAKE = new BlockArcaneCake(BlockBehaviour.Properties.ofFullCopy(Blocks.CAKE));
	
	@RegistryName("taintkin")
	Block TAINTKIN = new BlockTaintkin(taintedPumpkin());
	
	@RegistryName("taintkin_carved")
	Block TAINTKIN_CARVED = new BlockTaintkinCarved(taintedPumpkin());
	
	@RegistryName("taintkin_lit")
	Block TAINTKIN_LIT = new BlockTaintkinLit(taintedPumpkin().lightLevel(s -> 9));
	
	@RegistryName("crystal_lamp")
	BlockCrystalLamp CRYSTAL_LAMP = new BlockCrystalLamp(BlockBehaviour.Properties
			.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.WOOD));
	
	@RegistryName("essentia_combiner")
	BlockEssentiaCombiner ESSENTIA_COMBINER = new BlockEssentiaCombiner(BlockBehaviour.Properties.ofFullCopy(GROWTH_CHAMBER));
	
	@RegistryName("essentia_sink")
	BlockEssentiaSink ESSENTIA_SINK = new BlockEssentiaSink(device());
	
	@RegistryName("aura_charger")
	BlockAuraCharger AURA_CHARGER = new BlockAuraCharger(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(2.0F, 3.0F));
	
	@RegistryName("aura_disperser")
	BlockAuraDisperser AURA_DISPERSER = new BlockAuraDisperser(device());
	
	@RegistryName("crystal_crusher")
	BlockCrystalCrusher CRYSTAL_CRUSHER = new BlockCrystalCrusher(device());
	
	@RegistryName("crystal_bore")
	BlockCrystalBore CRYSTAL_BORE = new BlockCrystalBore(device());
	
	@RegistryName("arcane_seal")
	BlockArcaneSeal ARCANE_SEAL = new BlockArcaneSeal(device());
	
	@RegistryName("entity_summoner")
	BlockEntitySummoner ENTITY_SUMMONER = new BlockEntitySummoner(device());
	
	@RegistryName("darkness_generator")
	BlockDarknessGenerator DARKNESS_GENERATOR = new BlockDarknessGenerator(device().noOcclusion().dynamicShape());
	
	@RegistryName("thaumic_lectern")
	BlockThaumicLectern THAUMIC_LECTERN = new BlockThaumicLectern(BlockBehaviour.Properties.ofFullCopy(TAINTWOOD_PLANKS));
	
	@Setup
	static void bindTags()
	{
		TagAdapter.bind(BlockTags.PLANKS, TAINTWOOD_PLANKS);
		TagAdapter.bind(ItemTags.PLANKS, TAINTWOOD_PLANKS.asItem());
	}
	
	static Block plank(UnaryOperator<BlockMaterial.BlockMaterialBuilder> builder)
	{
		var b = builder.apply(BlockMaterial.builder(BlockBehaviour.Properties
				.of().mapColor(MapColor.WOOD).instrument(NoteBlockInstrument.BASS).strength(2.0F, 3.0F).sound(SoundType.WOOD))).build();
		BlockHarvestAdapter.bindToolType(BlockHarvestAdapter.MineableType.AXE, b);
		return b;
	}
	
	static Block rocky(UnaryOperator<BlockMaterial.BlockMaterialBuilder> builder)
	{
		var b = builder.apply(BlockMaterial.builder(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE))).build();
		BlockHarvestAdapter.bindToolType(BlockHarvestAdapter.MineableType.PICKAXE, b);
		return b;
	}
	
	static BlockMaterial metalBlock(TagKey<Block> blockTag, TagKey<Item> itemTag)
	{
		var b = BlockMaterial.builder(BlockBehaviour.Properties
									 .of().mapColor(MapColor.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).requiresCorrectToolForDrops().strength(5.0F, 6.0F).sound(SoundType.METAL)).itemTag(itemTag)
		                     .blockTag(blockTag).build();
		BlockHarvestAdapter.bindTool(BlockHarvestAdapter.MineableType.PICKAXE, Tiers.IRON, b);
		return b;
	}
	
	static BlockJarTA jar(int capacity, boolean voiding)
	{
		return new BlockJarTA(JAR, capacity, voiding);
	}
	
	static boolean never(BlockState state, BlockGetter world, BlockPos pos)
	{
		return false;
	}
	
	static BlockBehaviour.Properties taintedPumpkin()
	{
		return BlockBehaviour.Properties
				.of().mapColor(MapColor.COLOR_PURPLE).instrument(NoteBlockInstrument.DIDGERIDOO)
				.strength(1.0F).sound(SoundType.WOOD);
	}
	
	static BlockBehaviour.Properties device()
	{
		return BlockBehaviour.Properties
				.of().mapColor(MapColor.METAL).strength(3.0F, 25.0F).sound(SoundType.METAL);
	}
	
	static BlockSmelterTA smeltery(UnaryOperator<BlockSmelterTA.SmelterPropertiesTA.SmelterPropertiesTABuilder> builder)
	{
		return new BlockSmelterTA(device()
				.requiresCorrectToolForDrops()
				.lightLevel(s -> s.getValue(BlockStateProperties.LIT) ? 13 : 0), builder.apply(BlockSmelterTA.SmelterPropertiesTA.builder()).build()
		);
	}
}
