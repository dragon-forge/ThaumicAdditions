package dev.zeith.thaumadds.init;

import com.leclowndu93150.thaumaturge.TTIds;
import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaList;
import com.leclowndu93150.thaumaturge.content.item.PhialItem;
import com.leclowndu93150.thaumaturge.registry.*;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.compat.hammerlib.ThaumaturgeRBExt;
import dev.zeith.thaumadds.content.recipe.BlueprintRecipe;
import dev.zeith.thaumadds.content.recipe.crafting.SpecialCraftingRecipe;
import net.minecraft.advancements.critereon.EntityTypePredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.FillPlayerHead;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import org.zeith.hammerlib.abstractions.recipes.RecipeVisualizationRegistry;
import org.zeith.hammerlib.annotations.ProvideRecipes;
import org.zeith.hammerlib.api.IRecipeProvider;
import org.zeith.hammerlib.event.recipe.RegisterRecipesEvent;
import org.zeith.hammerlib.util.mcf.Resources;

import java.util.List;

import static com.leclowndu93150.thaumaturge.api.aspect.TTAspects.*;
import static dev.zeith.thaumadds.init.AspectsTA.*;
import static dev.zeith.thaumadds.init.BlocksTA.*;
import static dev.zeith.thaumadds.init.ItemsTA.*;

@EventBusSubscriber
@ProvideRecipes
public class RecipesTA
		implements IRecipeProvider
{
	protected HolderLookup.Provider regs;
	
	@SubscribeEvent
	public static void addAnvilRepairs(RecipeVisualizationRegistry.RegisterRecipeVisualizationEvent e)
	{
		e.registerAnvilRepair(Ingredient.of(TTItems.FABRIC),
				new ItemStack(DISENCHANTING_FABRIC)
		);
		e.registerAnvilRepair(Ingredient.of(TagsTA.Items.INGOTS_MITHRILLIUM),
				new ItemStack(THE_BEHEADER)
		);
	}
	
	private void provideRecipesSafe(RegisterRecipesEvent e)
	{
		ThaumaturgeRBExt magic = e.extension(ThaumaturgeRBExt.class);
		assert magic != null;
		
		infusing(magic);
		arcaneCrafting(magic);
		crucible(magic);
		multiblock(magic);
		fluxConcentrator(magic);
		beheading(magic);
		
		var crystalBlockResearch = InfoTA.id("crystal_block");
		var visSeedsResearch = InfoTA.id("vis_seeds");
		var sealSymbolsResearch = InfoTA.id("seal_symbols");
		
		var aspectReg = regs.lookupOrThrow(IAspect.REGISTRY_KEY);
		var it = aspectReg.listElements().iterator();
		
		var crystalBlocks = magic.grouped().result(CRYSTAL_BLOCK).scrolling(true).scrollIntervalMs(1000);
		var visSeeds = magic.grouped().result(VIS_SEEDS).scrolling(true).scrollIntervalMs(1000);
		var sealSymbols = magic.grouped().result(SEAL_SYMBOL).scrolling(true).scrollIntervalMs(1000);
		
		while(it.hasNext())
		{
			var asp = it.next();
			var aspectKey = asp.key();
			var loc = aspectKey.location();
			
			var crystalItem = TTItems.ESSENTIA_CRYSTAL.get().getDefaultInstance();
			crystalItem.set(TTDataComponents.CRYSTAL_ASPECT.get(), new AspectInstance(asp, 1));
			
			var crystalBlock = CRYSTAL_BLOCK.asItem().getDefaultInstance();
			crystalBlock.set(TTDataComponents.CRYSTAL_ASPECT.get(), new AspectInstance(asp, 1));
			
			var rid = InfoTA.id("crystal_block/" + loc.getNamespace() + "/" + loc.getPath());
			crystalBlocks.recipe(rid);
			magic.shapedArcane()
			     .gated(crystalBlockResearch)
			     .id(rid)
			     .result(crystalBlock)
			     .vis(10)
			     .map('c', crystal(aspectKey))
			     .shape("ccc", "ccc", "ccc")
			     .register();
			
			rid = InfoTA.id("vis_seeds/" + loc.getNamespace() + "/" + loc.getPath());
			visSeeds.recipe(rid);
			magic.crucible()
			     .gated(visSeedsResearch)
			     .id(rid)
			     .result(VIS_SEEDS.forAspect(asp))
			     .catalyst(Items.WHEAT_SEEDS)
			     .aspect(HERBA, 10).aspect(aspectKey, 20)
			     .register();
			
			rid = InfoTA.id("seal_symbol/" + loc.getNamespace() + "/" + loc.getPath());
			sealSymbols.recipe(rid);
			magic.infusion()
			     .id(rid)
			     .instability(2)
			     .gated(sealSymbolsResearch)
			     .catalyst(crystal(aspectKey))
			     .aspect(aspectKey, 10)
			     .addAll(Tags.Items.NUGGETS_GOLD, Tags.Items.NUGGETS_GOLD, Tags.Items.NUGGETS_GOLD, Tags.Items.NUGGETS_GOLD, TTItemTags.NITORS)
			     .result(SEAL_SYMBOL.forAspect(asp, 2))
			     .register();
			
			// Add missing vis crystal recipe since they are not dynamic:
			if(loc.getNamespace().equals(InfoTA.MOD_ID))
			{
				magic.crucible().gated(Resources.location("thaumaturge", "base_alchemy"))
				     .id(InfoTA.id("crucible/vis_crystal/" + loc.getPath()))
				     .catalyst(TTItemTags.NUGGETS_QUARTZ)
				     .aspect(aspectKey, 2)
				     .result(crystalItem.copy())
				     .register();
			}
		}
		
		crystalBlocks.register();
		visSeeds.register();
		sealSymbols.register();
		
		registerStorageStack(e,
				TagsTA.Items.NUGGETS_MITHRILLIUM, TagsTA.Items.INGOTS_MITHRILLIUM, TagsTA.Items.STORAGE_BLOCKS_MITHRILLIUM,
				MITHRILLIUM_NUGGET, MITHRILLIUM_INGOT, MITHRILLIUM_BLOCK, MITHRILLIUM_PLATE
		);
		
		registerStorageStack(e,
				TagsTA.Items.NUGGETS_ADAMINITE, TagsTA.Items.INGOTS_ADAMINITE, TagsTA.Items.STORAGE_BLOCKS_ADAMINITE,
				ADAMINITE_NUGGET, ADAMINITE_INGOT, ADAMINITE_BLOCK, ADAMINITE_PLATE
		);
		
		registerStorageStack(e,
				TagsTA.Items.NUGGETS_MITHMINITE, TagsTA.Items.INGOTS_MITHMINITE, TagsTA.Items.STORAGE_BLOCKS_MITHMINITE,
				MITHMINITE_NUGGET, MITHMINITE_INGOT, MITHMINITE_BLOCK, MITHMINITE_PLATE
		);
		
		e.shapeless().result(TAINTWOOD_PLANKS, 4).add(TTBlocks.TAINT_LOG).register();
		
		e.shaped().result(TAINTKIN_LIT).shape("p", "t")
		 .map('p', TAINTKIN_CARVED).map('t', Items.TORCH)
		 .register();
		
		e.shaped().result(IRON_FRAMED_GREATWOOD, 5).shape("npn", "ppp", "npn")
		 .map('n', Tags.Items.NUGGETS_IRON).map('p', TTBlocks.PLANK_GREATWOOD)
		 .register();
		
		e.shaped().result(BRASS_PLATED_SILVERWOOD, 5).shape("npn", "ppp", "npn")
		 .map('n', TTItemTags.NUGGETS_BRASS).map('p', TTBlocks.PLANK_SILVERWOOD)
		 .register();
		
		e.shaped().result(CHISELED_GREATWOOD, 3).shape(" s ", "sps", " s ")
		 .map('s', TTBlocks.SLAB_GREATWOOD).map('p', TTBlocks.PLANK_GREATWOOD)
		 .register();
		
		e.shaped().result(ESSENTIA_SINK).shape("lvl", "igt", "isi")
		 .map('l', TTItems.JAR_BRACE).map('v', TTBlocks.TUBE_VALVE).map('i', TTItemTags.PLATES_IRON).map('g', TTBlocks.TABLE_WOOD).map('t', TTBlocks.TUBE).map('s', TTBlocks.SLAB_GREATWOOD)
		 .register();
		
		e.shapeless().result(VOID_STONE, 4)
		 .add(TTItems.VOID_SEED).add(Tags.Items.STONES).add(Tags.Items.STONES).add(Tags.Items.STONES).add(Tags.Items.STONES)
		 .register();
		
		for(SpecialCraftingRecipe value : SpecialCraftingRecipe.values())
			e.add(new RecipeHolder<>(InfoTA.id("dynamic/" + value.defaultId), value.createRecipe(CraftingBookCategory.MISC)));
		
		{
			var crystalItem = TTItems.ESSENTIA_CRYSTAL.get().getDefaultInstance();
			crystalItem.set(TTDataComponents.CRYSTAL_ASPECT.get(), new AspectInstance(aspectReg.getOrThrow(AQUA), 1));
			e.add(new RecipeHolder<>(InfoTA.id("crystal_water_demo"), new BlueprintRecipe(InfoTA.id("crystal_water"), crystalItem)));
		}
	}
	
	private void infusing(ThaumaturgeRBExt e)
	{
		e.infusion().instability(7)
		 .catalyst(ADAMINITE_JAR)
		 .addAll(TagsTA.Items.INGOTS_MITHMINITE, TTItems.AMBER, TTItems.ALUMENTUM, TTItems.JAR_VOID)
		 .aspect(CAELES, 16).aspect(ALKIMIA, 32).aspect(PERMUTATIO, 10).aspect(AQUA, 40).aspect(VACUOS, 30)
		 .result(MITHMINITE_JAR)
		 .gated(InfoTA.id("mithminite_jar"))
		 .register();
		
		e.infusion().instability(5)
		 .catalyst(TTItems.INGOT_VOID)
		 .addAll(TTItems.AMBER, TTItems.ALUMENTUM, TTItems.QUICKSILVER, TTItems.FABRIC, TTItems.SALIS_MUNDUS, TTItems.AMBER, TTItems.ALUMENTUM, TTItems.QUICKSILVER, TTItems.FABRIC, TTItems.SALIS_MUNDUS)
		 .aspect(VITREUS, 30).aspect(POTENTIA, 15).aspect(ALIENIS, 10).aspect(METALLUM, 30).aspect(PRAECANTATIO, 10)
		 .result(MITHRILLIUM_INGOT)
		 .gated(InfoTA.id("mithrillium"))
		 .register();
		
		e.infusion().instability(5)
		 .catalyst(TTItems.MORPHIC_RESONATOR)
		 .addAll(TagsTA.Items.PLATES_MITHRILLIUM, TTItems.MECHANISM_COMPLEX, TagsTA.Items.PLATES_MITHRILLIUM, TTItems.MECHANISM_COMPLEX)
		 .primals(10).aspect(IMPERIUM, 10)
		 .result(MITHRILLIUM_RESONATOR)
		 .gated(InfoTA.id("mithrillium"))
		 .register();
		
		e.infusion().instability(10)
		 .catalyst(TTItems.VIS_RESONATOR)
		 .addAll(TagsTA.Items.PLATES_MITHRILLIUM, TTItemTags.PLATES_IRON, TagsTA.Items.PLATES_MITHRILLIUM, TTItemTags.PLATES_IRON, TagsTA.Items.PLATES_MITHRILLIUM, TTItemTags.PLATES_IRON)
		 .primals(50).aspect(ALIENIS, 500).aspect(DRACO, 50)
		 .result(SHADOW_BEAM_STAFF)
		 .gated(InfoTA.id("shadow_beam_staff"))
		 .register();
		
		e.infusion().instability(10)
		 .catalyst(TagsTA.Items.INGOTS_MITHRILLIUM)
		 .addAll(Items.NETHER_STAR, TTItems.FABRIC, TTItems.PRIMORDIAL_PEARL, Items.NETHER_STAR)
		 .aspect(VICTUS, 100).aspect(ALKIMIA, 30).aspect(PERMUTATIO, 40)
		 .aspect(METALLUM, 40).aspect(SPIRITUS, 120).aspect(PRAECANTATIO, 100)
		 .aspect(DRACO, 20).aspect(INFERNUM, 100).aspect(VISUM, 20)
		 .result(ADAMINITE_INGOT)
		 .gated(InfoTA.id("adaminite"))
		 .register();
		
		e.infusion().instability(8)
		 .catalyst(TagsTA.Items.INGOTS_ADAMINITE)
		 .addAll(TagsTA.Items.INGOTS_MITHRILLIUM, TTItems.QUICKSILVER, TagsTA.Items.INGOTS_MITHRILLIUM, TTItems.QUICKSILVER)
		 .aspect(CAELES, 10).aspect(METALLUM, 60).aspect(VICTUS, 90).aspect(PRAECANTATIO, 120)
		 .result(MITHMINITE_INGOT)
		 .gated(InfoTA.id("mithminite"))
		 .register();
		
		e.infusion().instability(1)
		 .catalyst(ADAMINITE_SWORD)
		 .addAll(TagsTA.Items.PLATES_MITHMINITE, TagsTA.Items.PLATES_MITHMINITE, MITHRILLIUM_RESONATOR, TagsTA.Items.PLATES_MITHMINITE)
		 .aspect(AVERSIO, 250).aspect(INFERNUM, 150)
		 .result(MITHMINITE_BLADE)
		 .gated(InfoTA.id("mithminite_scythe"))
		 .register();
		
		e.infusion().instability(1)
		 .catalyst(TagsTA.Items.NUGGETS_MITHRILLIUM)
		 .addAll(TagsTA.Items.PLATES_MITHMINITE, TagsTA.Items.INGOTS_MITHMINITE, TagsTA.Items.INGOTS_MITHMINITE)
		 .aspect(INSTRUMENTUM, 100).aspect(SPIRITUS, 150)
		 .result(MITHMINITE_HANDLE)
		 .gated(InfoTA.id("mithminite_scythe"))
		 .register();
		
		e.infusion().instability(3)
		 .catalyst(MITHMINITE_BLADE)
		 .addAll(MITHMINITE_HANDLE, MITHMINITE_FABRIC, MITHMINITE_FABRIC, TagsTA.Items.INGOTS_MITHMINITE)
		 .aspect(INSTRUMENTUM, 100).aspect(AVERSIO, 150).aspect(PRAECANTATIO, 100)
		 .result(MITHMINITE_SCYTHE)
		 .gated(InfoTA.id("mithminite_scythe"))
		 .register();
		
		e.infusion().id(InfoTA.id("enchanted_golden_apple")).instability(6)
		 .catalyst(Items.GOLDEN_APPLE)
		 .addAll(Tags.Items.STORAGE_BLOCKS_GOLD, crystal(DESIDERIUM), Tags.Items.STORAGE_BLOCKS_GOLD, crystal(DESIDERIUM), Tags.Items.STORAGE_BLOCKS_GOLD, crystal(DESIDERIUM), Tags.Items.STORAGE_BLOCKS_GOLD, crystal(DESIDERIUM))
		 .aspect(DESIDERIUM, 10)
		 .aspect(VICTUS, 5)
		 .aspect(VISUM, 20)
		 .result(Items.ENCHANTED_GOLDEN_APPLE)
		 .gated(InfoTA.id("enchanted_golden_apple"))
		 .register();
		
		e.infusion().instability(6)
		 .catalyst(THE_BEHEADER)
		 .addAll(TagsTA.Items.PLATES_ADAMINITE, TagsTA.Items.PLATES_ADAMINITE, TTItems.PRIMORDIAL_PEARL, TagsTA.Items.PLATES_ADAMINITE)
		 .aspect(DRACO, 10)
		 .aspect(PRAECANTATIO, 70)
		 .aspect(AVERSIO, 150)
		 .aspect(INFERNUM, 90)
		 .aspect(METALLUM, 60)
		 .result(ADAMINITE_SWORD)
		 .gated(InfoTA.id("adaminite_sword"))
		 .register();
		
		e.infusion().instability(2)
		 .catalyst(TTItems.MECHANISM_COMPLEX)
		 .aspect(VITIUM, 100)
		 .aspect(PERMUTATIO, 50)
		 .addAll(TTItems.FILTER, TTItems.QUICKSILVER, TTItems.BELLOWS, TTItems.QUICKSILVER)
		 .result(FLUX_CONCENTRATOR)
		 .gated(InfoTA.id("flux_concentrator"))
		 .register();
		
		e.infusion().instability(3)
		 .catalyst(CRYSTAL_BLOCK)
		 .addAll(TTItems.AMBER, TTItems.PLATE_THAUMIUM, TTItems.MORPHIC_RESONATOR, TTItems.PLATE_THAUMIUM,
				 TTItems.VIS_RESONATOR, TTItems.PLATE_THAUMIUM, TTItems.MECHANISM_COMPLEX, TTItems.PLATE_THAUMIUM
		 )
		 .aspect(ORDO, 20).aspect(METALLUM, 15).aspect(IMPERIUM, 10)
		 .result(GROWTH_CHAMBER)
		 .gated(InfoTA.id("growth_chamber"))
		 .register();
		
		e.infusion().instability(5)
		 .catalyst(Items.WHEAT_SEEDS)
		 .addAll(TTItems.PRIMORDIAL_PEARL, TTItems.VOID_SEED, TTItems.SALIS_MUNDUS, TTItems.VOID_SEED, TTItems.METAL_VOID_BLOCK, TTItems.VOID_SEED)
		 .primals(20).aspect(TENEBRAE, 100).aspect(CAELES, 10)
		 .result(VOID_SEED)
		 .gated(InfoTA.id("void_crop"))
		 .register();
		
		e.infusion().instability(7)
		 .catalyst(Blocks.ANVIL)
		 .addAll(TTItemTags.PLATES_VOID_METAL, TTItemTags.PLATES_VOID_METAL, TTItems.METAL_VOID_BLOCK,
				 TTItemTags.PLATES_VOID_METAL, TTItemTags.PLATES_VOID_METAL, TTItems.METAL_VOID_BLOCK,
				 TTItemTags.PLATES_VOID_METAL, TTItemTags.PLATES_VOID_METAL, TTItems.METAL_VOID_BLOCK,
				 TTItemTags.PLATES_VOID_METAL, TTItemTags.PLATES_VOID_METAL, TTItems.METAL_VOID_BLOCK
		 )
		 .aspect(ALIENIS, 200).aspect(CAELES, 10)
		 .result(VOID_ANVIL)
		 .gated(InfoTA.id("void_anvil"))
		 .register();
		
		e.infusion().id(InfoTA.id("puriflower")).instability(2)
		 .catalyst(DAWN_TOTEM)
		 .addAll(TTItems.PLANT_SHIMMERLEAF, TTItems.PLANT_VISHROOM, crystal(HERBA), TTItems.PLANT_VISHROOM)
		 .aspect(AURAM, 10).aspect(IMPERIUM, 15).aspect(ORDO, 30).aspect(HERBA, 60)
		 .result(PURIFLOWER)
		 .gated(InfoTA.id("puriflower"))
		 .register();
		
		e.infusion().instability(8)
		 .catalyst(TTItems.THAUMIUM_AXE)
		 .aspect(EXANIMIS, 100)
		 .aspect(PERDITIO, 70)
		 .aspect(PRAECANTATIO, 80)
		 .aspect(AVERSIO, 120)
		 .aspect(MORTUUS, 70)
		 .addAll(TagsTA.Items.PLATES_MITHRILLIUM, Items.WITHER_SKELETON_SKULL, TagsTA.Items.PLATES_MITHRILLIUM, TTItems.PLATE_THAUMIUM, TagsTA.Items.PLATES_MITHRILLIUM, Items.WITHER_SKELETON_SKULL)
		 .result(THE_BEHEADER)
		 .gated(InfoTA.id("the_beheader"))
		 .register();
		
		e.infusion().id(InfoTA.id("crystal_bag")).instability(6)
		 .catalyst(TTItems.FOCUS_POUCH.get())
		 .addAll(crystal(AER), crystal(TERRA), crystal(PERDITIO), crystal(IGNIS), crystal(ORDO), crystal(VITIUM), crystal(AQUA))
		 .primals(10).aspect(VACUOS, 50)
		 .result(CRYSTAL_BAG)
		 .gated(InfoTA.id("crystal_bag"))
		 .register();
		
		e.infusion().instability(1)
		 .catalyst(TTItems.GIRDLE_MUNDANE)
		 .addAll(crystal(AER), crystal(AER), TTItems.FABRIC, TTItems.FABRIC, Items.FEATHER, Ingredient.of(Items.COD, Items.SALMON))
		 .aspect(MOTUS, 100).aspect(VOLATUS, 100)
		 .result(TRAVELLER_BELT)
		 .gated(InfoTA.id("traveller_belt"))
		 .register();
		
		e.infusion().instability(3)
		 .catalyst(TRAVELLER_BELT)
		 .addAll(TTItems.AMBER, Items.FEATHER, TTItems.AMBER, Items.FEATHER)
		 .aspect(MOTUS, 150).aspect(VOLATUS, 150).aspect(AER, 200).aspect(FLUCTUS, 50)
		 .result(STRIDING_BELT)
		 .gated(InfoTA.id("striding_belt"))
		 .register();
		
		e.infusion().instability(5)
		 .catalyst(STRIDING_BELT)
		 .addAll(crystal(IGNIS), Items.NETHER_BRICK, crystal(IGNIS), Items.NETHER_BRICK)
		 .aspect(MOTUS, 250).aspect(VOLATUS, 250).aspect(IGNIS, 200).aspect(FLUCTUS, 50)
		 .result(METEOR_BELT)
		 .gated(InfoTA.id("meteor_belt"))
		 .register();
		
		e.infusion().instability(4)
		 .catalyst(TTItems.THAUMOMETER)
		 .addAll(TTItemTags.INGOTS_VOID_METAL, TTItemTags.INGOTS_VOID_METAL, TTItemTags.INGOTS_VOID_METAL, TTItemTags.INGOTS_VOID_METAL)
		 .primals(10).aspect(ALIENIS, 40).aspect(COGNITIO, 20)
		 .result(VOID_THAUMOMETER)
		 .gated(InfoTA.id("void_thaumometer"))
		 .register();
		
		e.infusion().instability(6)
		 .catalyst(TTItems.HAND_MIRROR)
		 .addAll(VOID_THAUMOMETER, TTItemTags.PLATES_VOID_METAL, TTItemTags.PLATES_VOID_METAL)
		 .aspect(ALIENIS, 50).aspect(IMPERIUM, 100).aspect(VISUM, 80)
		 .result(WORMHOLE_MIRROR)
		 .gated(InfoTA.id("wormhole_mirror"))
		 .register();
		
		e.infusion().instability(10)
		 .catalyst(Items.ENCHANTING_TABLE)
		 .addAll(TagsTA.Items.PLATES_MITHRILLIUM, TTItemTags.INGOTS_THAUMIUM, MITHRILLIUM_RESONATOR, TTItems.MECHANISM_COMPLEX, TagsTA.Items.PLATES_MITHRILLIUM, TTItemTags.INGOTS_THAUMIUM, MITHRILLIUM_RESONATOR, TTItems.MECHANISM_COMPLEX, DISENCHANTING_FABRIC)
		 .primals(120).aspect(COGNITIO, 500)
		 .result(SHADOW_ENCHANTER)
		 .gated(InfoTA.id("shadow_enchanter"))
		 .register();
		
		e.infusion().instability(10)
		 .catalyst(ADAMINITE_HOOD)
		 .addAll(MITHMINITE_FABRIC, MITHMINITE_FABRIC, MITHMINITE_FABRIC, MITHMINITE_FABRIC, MITHMINITE_FABRIC, TTItems.JAR_BRAIN, MITHRILLIUM_RESONATOR, Items.SEA_LANTERN, FRAGNANT_PENDANT, SEAL_GLOBE, TTItems.LAMP_ARCANE, TTItems.SANITY_CHECKER)
		 .aspect(AQUA, 250).aspect(CAELES, 75).aspect(COGNITIO, 250).aspect(LUX, 200).aspect(PRAEMUNIO, 200).aspect(VISUM, 250).aspect(VITIUM, 150)
		 .result(MITHMINITE_HOOD)
		 .gated(InfoTA.id("mithminite_hood"))
		 .register();
		
		e.infusion().instability(10)
		 .catalyst(ADAMINITE_ROBE)
		 .addAll(MITHMINITE_FABRIC, MITHMINITE_FABRIC, MITHMINITE_FABRIC, MITHMINITE_FABRIC, MITHMINITE_FABRIC, MITHMINITE_FABRIC, MITHMINITE_FABRIC, MITHMINITE_FABRIC, MITHRILLIUM_RESONATOR, LEVITATION_DEVICE, Items.ENCHANTED_GOLDEN_APPLE, TTItems.MODULE_AGGRESSION)
		 .aspect(CAELES, 75).aspect(IGNIS, 250).aspect(PRAEMUNIO, 200).aspect(VENTUS, 200).aspect(VICTUS, 250).aspect(VITIUM, 150)
		 .result(MITHMINITE_ROBE)
		 .gated(InfoTA.id("mithminite_robe"))
		 .register();
		
		e.infusion().instability(10)
		 .catalyst(ADAMINITE_BELT)
		 .addAll(MITHMINITE_FABRIC, MITHMINITE_FABRIC, MITHMINITE_FABRIC, MITHMINITE_FABRIC, MITHRILLIUM_RESONATOR, LEVITATION_DEVICE, Blocks.SCULK_SHRIEKER)
		 .aspect(CAELES, 75).aspect(FLUCTUS, 250).aspect(PRAEMUNIO, 200).aspect(VENTUS, 200).aspect(VITIUM, 150)
		 .result(MITHMINITE_BELT)
		 .gated(InfoTA.id("mithminite_belt"))
		 .register();
		
		e.infusion().instability(10)
		 .catalyst(ADAMINITE_BOOTS)
		 .addAll(MITHMINITE_FABRIC, MITHMINITE_FABRIC, MITHMINITE_FABRIC, MITHMINITE_FABRIC, MITHMINITE_FABRIC, MITHRILLIUM_RESONATOR, TTItems.TRAVELLER_BOOTS)
		 .aspect(AER, 250).aspect(CAELES, 75).aspect(FLUCTUS, 200).aspect(PRAEMUNIO, 200).aspect(VITIUM, 150)
		 .result(MITHMINITE_BOOTS)
		 .gated(InfoTA.id("mithminite_boots"))
		 .register();
		
		e.infusion().instability(5)
		 .catalyst(Items.CAKE)
		 .addAll(TTItems.PRIMORDIAL_PEARL, TTItems.QUICKSILVER, TTItems.SALIS_MUNDUS, crystal(IMPERIUM))
		 .aspect(VICTUS, 20).aspect(DESIDERIUM, 30).aspect(PRAECANTATIO, 15).aspect(VENTUS, 10).aspect(GULA, 40)
		 .result(ARCANE_CAKE)
		 .gated(InfoTA.id("arcane_cake"))
		 .register();
		
		e.infusion().instability(2)
		 .catalyst(TTItems.HUNGRY_CHEST)
		 .addAll(TTItems.PLANK_GREATWOOD, TTItems.INGOT_THAUMIUM, TTItems.PLANK_GREATWOOD, TTItems.BRAIN, TTItems.PLANK_GREATWOOD, TTItems.MORPHIC_RESONATOR, TTItems.PLANK_GREATWOOD, TTItems.INGOT_THAUMIUM)
		 .aspect(IMPERIUM, 80).aspect(VICTUS, 40).aspect(VACUOS, 20).aspect(MACHINA, 10).aspect(SPIRITUS, 10).aspect(GULA, 20)
		 .result(CHESTER)
		 .gated(InfoTA.id("chester"))
		 .register();
		
		e.infusion().instability(6)
		 .catalyst(TTItems.CENTRIFUGE)
		 .addAll(TagsTA.Items.NUGGETS_MITHRILLIUM, TagsTA.Items.NUGGETS_MITHRILLIUM, TagsTA.Items.NUGGETS_MITHRILLIUM, TTItems.MECHANISM_COMPLEX, crystal(PERMUTATIO), TTItems.FILTER, TTItemTags.PLATES_BRASS, TTItems.ALUMENTUM)
		 .aspect(PERMUTATIO, 16).aspect(PERDITIO, 30).aspect(ALKIMIA, 20).aspect(MACHINA, 15)
		 .result(ESSENTIA_COMBINER)
		 .gated(InfoTA.id("essentia_combiner"))
		 .register();
		
		e.infusion().instability(8)
		 .catalyst(ESSENTIA_COMBINER)
		 .addAll(crystal(AURAM), TagsTA.Items.NUGGETS_ADAMINITE, TagsTA.Items.NUGGETS_ADAMINITE, TTItems.MECHANISM_COMPLEX, TagsTA.Items.NUGGETS_ADAMINITE, TagsTA.Items.NUGGETS_ADAMINITE)
		 .aspect(AURAM, 20).aspect(PRAECANTATIO, 20).aspect(POTENTIA, 40)
		 .result(AURA_CHARGER)
		 .gated(InfoTA.id("aura_charger"))
		 .register();
		
		e.infusion().instability(3)
		 .catalyst(TTItems.MECHANISM_COMPLEX)
		 .addAll(crystal(AER), crystal(TERRA), crystal(IGNIS), crystal(AQUA), crystal(ORDO), crystal(PERDITIO), TTItems.PLATE_THAUMIUM, TTItems.PLATE_THAUMIUM, TTItems.PLATE_THAUMIUM, TTBlocks.SLAB_ARCANE_STONE, TTBlocks.SLAB_ARCANE_STONE, TTBlocks.SLAB_ARCANE_STONE, VIS_SALT, VIS_SALT)
		 .aspect(EXITIUM, 20).aspect(FABRICO, 20).aspect(INSTRUMENTUM, 20)
		 .result(CRYSTAL_CRUSHER)
		 .gated(InfoTA.id("crystal_crusher"))
		 .register();
		
		e.infusion().instability(6)
		 .catalyst(TTItems.MORPHIC_RESONATOR)
		 .addAll(TTBlocks.SLAB_ARCANE_STONE, TTItemTags.PLATES_BRASS, TTBlocks.SLAB_ARCANE_STONE, TTItemTags.PLATES_BRASS, TTBlocks.SLAB_ARCANE_STONE, TTItems.MECHANISM_COMPLEX)
		 .aspect(EXITIUM, 20).aspect(TERRA, 10).aspect(PERDITIO, 30)
		 .result(CRYSTAL_BORE)
		 .gated(InfoTA.id("crystal_bore"))
		 .register();
		
		e.infusion().instability(4)
		 .catalyst(Blocks.DISPENSER)
		 .addAll(TTItems.MECHANISM_COMPLEX, salt(AURAM), salt(ALKIMIA), TTItems.PLANT_SHIMMERLEAF, TTItems.MORPHIC_RESONATOR, salt(FLUCTUS), salt(DRACO), TTItemTags.NITORS)
		 .aspect(FLUCTUS, 30).aspect(AURAM, 10).aspect(ALKIMIA, 20).aspect(VENTUS, 50)
		 .result(AURA_DISPERSER)
		 .gated(InfoTA.id("aura_disperser"))
		 .register();
		
		e.infusion().instability(6)
		 .catalyst(TTItems.ELEMENTAL_HOE)
		 .addAll(TTItems.PRIMORDIAL_PEARL, TTItemTags.PLATES_VOID_METAL, TTItemTags.PLATES_VOID_METAL)
		 .aspect(ALIENIS, 40).aspect(HERBA, 80).aspect(VICTUS, 100)
		 .result(VOID_ELEMENTAL_HOE)
		 .gated(InfoTA.id("void_elemental_hoe"))
		 .register();
		
		e.infusion().instability(6)
		 .catalyst(TTItems.ELEMENTAL_SHOVEL)
		 .addAll(TTItems.PRIMORDIAL_PEARL, TTItemTags.PLATES_VOID_METAL, TTItemTags.PLATES_VOID_METAL)
		 .aspect(ALIENIS, 40).aspect(FABRICO, 100).aspect(TERRA, 150)
		 .result(VOID_ELEMENTAL_SHOVEL)
		 .gated(InfoTA.id("void_elemental_shovel"))
		 .register();
		
		e.infusion().instability(6)
		 .catalyst(TTItems.ELEMENTAL_AXE)
		 .addAll(TTItems.PRIMORDIAL_PEARL, TTItemTags.PLATES_VOID_METAL, TTItemTags.PLATES_VOID_METAL)
		 .aspect(ALIENIS, 40).aspect(AQUA, 100).aspect(HERBA, 150)
		 .result(VOID_ELEMENTAL_AXE)
		 .gated(InfoTA.id("void_elemental_axe"))
		 .register();
		
		e.infusion().instability(6)
		 .catalyst(TTItems.ELEMENTAL_PICKAXE)
		 .addAll(TTItems.PRIMORDIAL_PEARL, TTItemTags.PLATES_VOID_METAL, TTItemTags.PLATES_VOID_METAL)
		 .aspect(ALIENIS, 40).aspect(IGNIS, 80).aspect(METALLUM, 300).aspect(SENSUS, 50)
		 .result(VOID_ELEMENTAL_PICKAXE)
		 .gated(InfoTA.id("void_elemental_pickaxe"))
		 .register();
		
		e.infusion().instability(6)
		 .catalyst(TTItems.ELEMENTAL_SWORD)
		 .addAll(TTItems.PRIMORDIAL_PEARL, TTItemTags.PLATES_VOID_METAL, TTItemTags.PLATES_VOID_METAL)
		 .aspect(ALIENIS, 40).aspect(AVERSIO, 80).aspect(METALLUM, 300).aspect(VENTUS, 50)
		 .result(VOID_ELEMENTAL_SWORD)
		 .gated(InfoTA.id("void_elemental_sword"))
		 .register();
		
		e.infusion().instability(5)
		 .catalyst(TTItemTags.STORAGE_BLOCKS_THAUMIUM)
		 .addAll(ENTITY_CELL, TTItems.MECHANISM_COMPLEX, TTItems.FILTER, TTItems.ALUMENTUM, TTItemTags.NITORS, TWILIGHT_TOTEM)
		 .aspect(DRACO, 30).aspect(IMPERIUM, 50).aspect(EXITIUM, 50).aspect(INFERNUM, 100).aspect(VICTUS, 50).aspect(SPIRITUS, 75).aspect(HUMANUS, 30).aspect(BESTIA, 50)
		 .result(ENTITY_SUMMONER)
		 .gated(InfoTA.id("entity_summoner"))
		 .register();
		
		e.infusion().instability(6)
		 .catalyst(ELDRITCH_MECHANISM)
		 .addAll(TTItems.VOID_SEED, TTItemTags.INGOTS_VOID_METAL, VOID_STONE, VOID_STONE, VOID_STONE, TTItemTags.INGOTS_VOID_METAL)
		 .aspect(ALIENIS, 100).aspect(HERBA, 50).aspect(VACUOS, 100)
		 .result(DARKNESS_GENERATOR)
		 .gated(InfoTA.id("darkness_generator"))
		 .register();
		
		e.infusion().instability(1)
		 .catalyst(Items.BONE)
		 .addAll(TagsTA.Items.NUGGETS_MITHRILLIUM, TTItems.SALIS_MUNDUS, TagsTA.Items.NUGGETS_MITHRILLIUM, TTItems.SALIS_MUNDUS)
		 .aspect(EXITIUM, 6).aspect(PERMUTATIO, 6).aspect(DRACO, 6)
		 .result(BLUE_BONE)
		 .gated(InfoTA.id("mithrillium"))
		 .register();
	}
	
	private void arcaneCrafting(ThaumaturgeRBExt e)
	{
		e.shapedArcane()
		 .gated(InfoTA.id("brass_jar"))
		 .result(BRASS_JAR)
		 .vis(7)
		 .shape("gpg", "gjg", "ggg")
		 .map('g', Tags.Items.GLASS_PANES)
		 .map('p', TTItemTags.PLATES_BRASS)
		 .map('j', TTBlocks.JAR_NORMAL)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("thaumium_jar"))
		 .result(THAUMIUM_JAR)
		 .vis(15)
		 .aspect(AQUA, 2)
		 .shape("gpg", "gjg", "ggg")
		 .map('g', Tags.Items.GLASS_PANES)
		 .map('p', TTItemTags.PLATES_THAUMIUM)
		 .map('j', BRASS_JAR)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("eldritch_jar"))
		 .result(ELDRITCH_JAR)
		 .vis(150)
		 .aspect(AQUA, 6)
		 .shape("gpg", "gjg", "ggg")
		 .map('g', Tags.Items.GLASS_PANES)
		 .map('p', TTItemTags.PLATES_VOID_METAL)
		 .map('j', THAUMIUM_JAR)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("mithrillium_jar"))
		 .result(MITHRILLIUM_JAR)
		 .vis(750)
		 .aspect(AQUA, 12)
		 .shape("gpg", "gjg", "ggg")
		 .map('g', Tags.Items.GLASS_PANES)
		 .map('p', TagsTA.Items.PLATES_MITHRILLIUM)
		 .map('j', ELDRITCH_JAR)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("adaminite_jar"), 1)
		 .result(ADAMINITE_JAR)
		 .vis(1000)
		 .aspect(AQUA, 24)
		 .shape("gpg", "gjg", "ggg")
		 .map('g', Tags.Items.GLASS_PANES)
		 .map('p', TagsTA.Items.PLATES_ADAMINITE)
		 .map('j', MITHRILLIUM_JAR)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("seal_globe"))
		 .result(SEAL_GLOBE)
		 .vis(100)
		 .primals(1)
		 .shape("ggg", "grg", "lcl")
		 .map('g', Tags.Items.GLASS_BLOCKS)
		 .map('r', TTItems.VIS_RESONATOR)
		 .map('l', Tags.Items.INGOTS_GOLD)
		 .map('c', crystal(IMPERIUM))
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("seal_globe"))
		 .result(SEAL_TOME)
		 .vis(50)
		 .primals(1)
		 .shape(" g ", "wtf", "oep")
		 .map('g', SEAL_GLOBE)
		 .map('t', TTItems.THAUMONOMICON)
		 .map('w', symbol(AQUA))
		 .map('e', symbol(TERRA))
		 .map('f', symbol(IGNIS))
		 .map('o', symbol(ORDO))
		 .map('p', symbol(PERDITIO))
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("adaminite_fabric"))
		 .result(ADAMINITE_FABRIC, 2)
		 .vis(200)
		 .primals(4)
		 .shape("fff", "faf", "fff")
		 .map('f', TTItems.FABRIC)
		 .map('a', TagsTA.Items.INGOTS_ADAMINITE)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("mithminite_fabric"))
		 .result(MITHMINITE_FABRIC, 2)
		 .vis(400)
		 .primals(8)
		 .shape(" a ", "ama", " a ")
		 .map('m', TagsTA.Items.INGOTS_MITHMINITE)
		 .map('a', ADAMINITE_FABRIC)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("levitation_device"))
		 .result(LEVITATION_DEVICE)
		 .vis(20)
		 .aspect(AER, 5).aspect(ORDO, 2)
		 .shape("ini", "cmc", "iai")
		 .map('i', TTItemTags.PLATES_IRON)
		 .map('n', TTItemTags.NITORS)
		 .map('c', TTItems.MECHANISM_COMPLEX)
		 .map('m', TTBlocks.LEVITATOR)
		 .map('a', TTItems.ALUMENTUM)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("chester"))
		 .result(BONE_EYE)
		 .vis(100)
		 .aspect(ORDO, 1).aspect(AER, 1)
		 .shape(" b ", " eb", "t  ")
		 .map('b', Tags.Items.GEMS_QUARTZ)
		 .map('e', Items.SPIDER_EYE)
		 .map('t', TTItemTags.INGOTS_THAUMIUM)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("totems"), 1)
		 .result(TWILIGHT_TOTEM)
		 .vis(50)
		 .aspect(PERDITIO, 1).aspect(AER, 1)
		 .shape("sws", "wcw", "sws")
		 .map('s', TAINTWOOD_PLANKS)
		 .map('w', TTItems.FABRIC)
		 .map('c', crystal(VITIUM))
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("fragnant_pendant"))
		 .result(FRAGNANT_PENDANT)
		 .vis(50)
		 .primals(1)
		 .shape(" f ", "saf", "mp ")
		 .map('f', TTItems.FILTER)
		 .map('s', TTItems.SALIS_MUNDUS)
		 .map('a', TTItems.AMULET_FANCY)
		 .map('m', TTItems.AMBER)
		 .map('p', ODOUR_POWDER)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("totems"))
		 .result(DAWN_TOTEM)
		 .vis(50)
		 .aspect(ORDO, 1).aspect(AER, 1)
		 .shape("sws", "wcw", "sws")
		 .map('s', TTItems.PLANK_SILVERWOOD)
		 .map('w', crystal(AURAM))
		 .map('c', TTItems.PLANT_SHIMMERLEAF)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("disenchant_fabric"))
		 .result(DISENCHANTING_FABRIC)
		 .vis(150)
		 .aspect(TERRA, 1)
		 .shape(" f ", "fsf", " f ")
		 .map('f', TTItems.FABRIC)
		 .map('s', TTItems.SALIS_MUNDUS)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("vis_scribing_tools"))
		 .result(VIS_SCRIBING_TOOLS)
		 .vis(200)
		 .primals(1)
		 .shape(" v ", "vtg", " ga")
		 .map('v', crystal(PRAECANTATIO))
		 .map('t', TTItems.SCRIBING_TOOLS)
		 .map('g', Tags.Items.GLASS_BLOCKS)
		 .map('a', phial(AURAM))
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("mithrillium_smelter"))
		 .result(MITHRILLIUM_SMELTER)
		 .vis(1000)
		 .aspect(IGNIS, 6).aspect(AQUA, 2)
		 .shape("bsb", "mcm", "mmm")
		 .map('b', TTItemTags.PLATES_BRASS)
		 .map('s', TTItems.SMELTER_VOID)
		 .map('m', TagsTA.Items.PLATES_MITHRILLIUM)
		 .map('c', TTItems.ADVANCED_ALCHEMICAL_CONSTRUCT)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("adaminite_smelter"))
		 .result(ADAMINITE_SMELTER)
		 .vis(1200)
		 .aspect(IGNIS, 12).aspect(AQUA, 6)
		 .shape("bsb", "mcm", "mmm")
		 .map('b', TTItemTags.PLATES_BRASS)
		 .map('s', MITHRILLIUM_SMELTER)
		 .map('m', TagsTA.Items.PLATES_ADAMINITE)
		 .map('c', TTItems.ADVANCED_ALCHEMICAL_CONSTRUCT)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("mithminite_smelter"))
		 .result(MITHMINITE_SMELTER)
		 .vis(1500)
		 .aspect(IGNIS, 24).aspect(AQUA, 12)
		 .shape("bsb", "mcm", "mmm")
		 .map('b', TTItemTags.PLATES_BRASS)
		 .map('s', ADAMINITE_SMELTER)
		 .map('m', TagsTA.Items.PLATES_MITHMINITE)
		 .map('c', TTItems.ADVANCED_ALCHEMICAL_CONSTRUCT)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("adaminite_fabric"))
		 .result(ADAMINITE_HOOD)
		 .vis(200)
		 .primals(4)
		 .shape("fff", "fmf", " g ")
		 .map('f', ADAMINITE_FABRIC)
		 .map('m', MITHRILLIUM_RESONATOR)
		 .map('g', TTItems.GOGGLES_REVEALING)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("adaminite_fabric"))
		 .result(ADAMINITE_ROBE)
		 .vis(200)
		 .primals(4)
		 .shape("fef", "fmf", "fff")
		 .map('f', ADAMINITE_FABRIC)
		 .map('e', Items.ELYTRA)
		 .map('m', MITHRILLIUM_RESONATOR)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("adaminite_fabric"))
		 .result(ADAMINITE_BELT)
		 .vis(200)
		 .primals(4)
		 .shape(" f ", "fmf")
		 .map('f', ADAMINITE_FABRIC)
		 .map('m', MITHRILLIUM_RESONATOR)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("adaminite_fabric"))
		 .result(ADAMINITE_BOOTS)
		 .vis(200)
		 .primals(4)
		 .shape("f f", "fmf")
		 .map('f', ADAMINITE_FABRIC)
		 .map('m', MITHRILLIUM_RESONATOR)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("crystal_lamp"))
		 .result(CRYSTAL_LAMP)
		 .vis(30)
		 .shape("g g", " a ", "g g")
		 .map('g', TTItems.PLANK_GREATWOOD)
		 .map('a', TTItemTags.NITORS)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("essentia_pistol"))
		 .result(ESSENTIA_PISTOL)
		 .vis(100)
		 .aspect(AER, 1)
		 .shape("stt", "gbd", "g  ")
		 .map('s', TTItems.MECHANISM_SIMPLE)
		 .map('t', TTItemTags.INGOTS_THAUMIUM)
		 .map('g', TTItems.PLANK_GREATWOOD)
		 .map('b', Items.STONE_BUTTON)
		 .map('d', AURA_DISPERSER)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("arcane_seal"))
		 .result(ARCANE_SEAL)
		 .vis(50)
		 .primals(1)
		 .shape(" g ", "gwg", " g ")
		 .map('g', Tags.Items.NUGGETS_GOLD)
		 .map('w', ItemTags.WOOL)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("entity_summoner"), 1)
		 .result(ENTITY_CELL)
		 .vis(100)
		 .primals(6)
		 .shape("tit", "rpr", "tmt")
		 .map('r', TTItems.MECHANISM_SIMPLE)
		 .map('t', TTItemTags.INGOTS_THAUMIUM)
		 .map('i', MITHRILLIUM_RESONATOR)
		 .map('m', TTItems.MORPHIC_RESONATOR)
		 .map('p', TTItemTags.PLATES_THAUMIUM)
		 .register();
		
		e.shapedArcane()
		 .gated(InfoTA.id("base_eldritch"))
		 .result(ELDRITCH_MECHANISM)
		 .vis(25)
		 .primals(2)
		 .shape(" v ", "vmv", " v ")
		 .map('v', TTItemTags.PLATES_VOID_METAL)
		 .map('m', TTItems.MECHANISM_COMPLEX)
		 .register();
		
		e.shapedArcane()
		 .gated(TTIds.rl("metallurgy"), 1)
		 .result(THAUMIC_LECTERN)
		 .vis(5)
		 .shape("mtm", "www", " w ")
		 .map('w', TTItems.SLAB_GREATWOOD)
		 .map('m', TTItemTags.INGOTS_THAUMIUM)
		 .map('t', TTItems.THAUMONOMICON)
		 .register();
	}
	
	private void crucible(ThaumaturgeRBExt e)
	{
		e.crucible().gated(InfoTA.id("fragnant_pendant"))
		 .catalyst(TTItems.BATH_SALTS)
		 .aspect(ORDO, 10)
		 .aspect(EXITIUM, 5)
		 .aspect(VENTUS, 5)
		 .result(ODOUR_POWDER, 4)
		 .register();
		
		e.crucible().gated(InfoTA.id("phantom_ink"))
		 .catalyst(TTItems.PHIAL)
		 .aspect(VISUM, 10)
		 .aspect(ALIENIS, 20)
		 .result(PHANTOM_INK_PHIAL)
		 .register();
		
		e.crucible().gated(InfoTA.id("crystal_water"))
		 .catalyst(Items.WATER_BUCKET)
		 .aspect(DESIDERIUM, 4)
		 .aspect(PERMUTATIO, 6)
		 .aspect(VITREUS, 10)
		 .result(FluidsTA.CRYSTAL_WATER)
		 .register();
	}
	
	private void multiblock(ThaumaturgeRBExt e)
	{
	}
	
	private void fluxConcentrator(ThaumaturgeRBExt e)
	{
		e.fluxConcentrator()
		 .input(BlockPredicate.matchesBlocks(Blocks.BROWN_MUSHROOM, Blocks.RED_MUSHROOM), Ingredient.of(Items.BROWN_MUSHROOM, Items.RED_MUSHROOM))
		 .output(TTBlocks.PLANT_VISHROOM.get().defaultBlockState()).result(TTItems.PLANT_VISHROOM.get())
		 .register();
		
		e.fluxConcentrator()
		 .input(BlockPredicate.allOf(BlockPredicate.matchesTag(BlockTags.LOGS), BlockPredicate.not(BlockPredicate.matchesBlocks(TTBlocks.TAINT_LOG.get()))), Ingredient.of(ItemTags.LOGS))
		 .output(TTBlocks.TAINT_LOG.get().defaultBlockState()).result(TTItems.TAINT_LOG.get())
		 .register();
		
		e.fluxConcentrator()
		 .input(BlockPredicate.matchesBlocks(Blocks.PUMPKIN), Ingredient.of(Items.PUMPKIN))
		 .output(TAINTKIN.defaultBlockState()).result(TAINTKIN.asItem())
		 .register();
		
		e.fluxConcentrator()
		 .input(BlockPredicate.matchesBlocks(Blocks.CARVED_PUMPKIN), Ingredient.of(Items.CARVED_PUMPKIN))
		 .output(TAINTKIN_CARVED.defaultBlockState()).result(TAINTKIN_CARVED.asItem())
		 .register();
		
		e.fluxConcentrator()
		 .input(BlockPredicate.matchesBlocks(Blocks.JACK_O_LANTERN), Ingredient.of(Items.JACK_O_LANTERN))
		 .output(TAINTKIN_LIT.defaultBlockState()).result(TAINTKIN_LIT.asItem())
		 .register();
	}
	
	private void beheading(ThaumaturgeRBExt e)
	{
		e.beheading()
		 .input(EntityTypePredicate.of(EntityType.SKELETON))
		 .result(Items.SKELETON_SKULL)
		 .register();
		
		e.beheading()
		 .input(EntityTypePredicate.of(EntityType.WITHER_SKELETON))
		 .result(Items.WITHER_SKELETON_SKULL)
		 .register();
		
		e.beheading()
		 .input(EntityTypePredicate.of(EntityType.PLAYER))
		 .result(Items.PLAYER_HEAD)
		 .resultFunctions(new FillPlayerHead(List.of(), LootContext.EntityTarget.THIS))
		 .register();
		
		e.beheading()
		 .input(EntityTypePredicate.of(EntityType.ZOMBIE))
		 .result(Items.ZOMBIE_HEAD)
		 .register();
		
		e.beheading()
		 .input(EntityTypePredicate.of(EntityType.CREEPER))
		 .result(Items.CREEPER_HEAD)
		 .register();
		
		e.beheading()
		 .input(EntityTypePredicate.of(TagsTA.EntityTypes.PIGLINS))
		 .result(Items.PIGLIN_HEAD)
		 .register();
	}
	
	private Ingredient crystal(ResourceKey<IAspect> aspect)
	{
		HolderLookup<IAspect> aspects = regs.lookupOrThrow(IAspect.REGISTRY_KEY);
		return DataComponentIngredient.of(
				false,
				TTDataComponents.CRYSTAL_ASPECT.get(),
				new AspectInstance(aspects.getOrThrow(aspect), 1),
				TTItems.ESSENTIA_CRYSTAL.get()
		);
	}
	
	private Ingredient symbol(ResourceKey<IAspect> aspect)
	{
		HolderLookup<IAspect> aspects = regs.lookupOrThrow(IAspect.REGISTRY_KEY);
		return DataComponentIngredient.of(
				false,
				TTDataComponents.CRYSTAL_ASPECT.get(),
				new AspectInstance(aspects.getOrThrow(aspect), 1),
				SEAL_SYMBOL
		);
	}
	
	private Ingredient phial(ResourceKey<IAspect> aspect)
	{
		HolderLookup<IAspect> aspects = regs.lookupOrThrow(IAspect.REGISTRY_KEY);
		return DataComponentIngredient.of(
				false,
				TTDataComponents.ASPECTS.get(),
				AspectList.of(new AspectInstance(aspects.getOrThrow(aspect), PhialItem.BASE_AMOUNT)),
				TTItems.PHIAL.get()
		);
	}
	
	private Ingredient salt(ResourceKey<IAspect> aspect)
	{
		HolderLookup<IAspect> aspects = regs.lookupOrThrow(IAspect.REGISTRY_KEY);
		return DataComponentIngredient.of(
				false,
				TTDataComponents.ESSENTIA_CONTENTS.get(),
				new EssentiaList(AspectList.of(new AspectInstance(aspects.getOrThrow(aspect), 1))),
				VIS_SALT
		);
	}
	
	public static void registerStorageStack(
			RegisterRecipesEvent e,
			TagKey<Item> nuggetKey, TagKey<Item> ingotKey, TagKey<Item> blockKey,
			ItemLike nugget, ItemLike ingot, ItemLike block, ItemLike plate
	)
	{
		Object t;
		
		t = nuggetKey;
		e.shapeless()
		 .result(ingot)
		 .addAll(t, t, t, t, t, t, t, t, t)
		 .register();
		
		t = ingotKey;
		e.shapeless()
		 .result(block)
		 .addAll(t, t, t, t, t, t, t, t, t)
		 .register();
		
		e.shaped()
		 .result(plate, 3)
		 .shape("ppp")
		 .map('p', ingotKey)
		 .register();
		
		e.shapeless().result(nugget, 9).add(t).register();
		e.shapeless().result(ingot, 9).add(blockKey).register();
	}
	
	@Override
	public final void provideRecipes(RegisterRecipesEvent e)
	{
		try
		{
			this.regs = e.getRegistries();
			provideRecipesSafe(e);
		} finally
		{
			this.regs = null;
		}
	}
}
