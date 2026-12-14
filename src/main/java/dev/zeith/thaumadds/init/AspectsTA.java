package dev.zeith.thaumadds.init;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.registry.*;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.api.aspect.*;
import dev.zeith.thaumadds.content.aspect.AspectReplacersTA;
import dev.zeith.thaumadds.content.recipe.contributors.FluxConcentratorAspectContributor;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Consumer;

import static com.leclowndu93150.thaumaturge.api.aspect.TTAspects.*;

@EventBusSubscriber
public final class AspectsTA
		implements IAspectReplacer
{
	private static final AspectsTA INSTANCE = new AspectsTA();
	
	public static final ResourceKey<IAspect> CAELES = key("caeles");
	public static final ResourceKey<IAspect> DRACO = key("draco");
	public static final ResourceKey<IAspect> EXITIUM = key("exitium");
	public static final ResourceKey<IAspect> FLUCTUS = key("fluctus");
	public static final ResourceKey<IAspect> IMPERIUM = key("imperium");
	public static final ResourceKey<IAspect> INFERNUM = key("infernum");
	public static final ResourceKey<IAspect> SONUS = key("sonus");
	public static final ResourceKey<IAspect> VENTUS = key("ventus");
	public static final ResourceKey<IAspect> VISUM = key("visum");
	public static final ResourceKey<IAspect> GULA = key("gula");
	
	private final Map<Item, AspectList> baseAspects = new HashMap<>();
	private final Map<Item, AspectList> appendedAspects = new HashMap<>();
	private final Map<Item, AspectList> mapOfRemovedAspects = new HashMap<>();
	private HolderLookup.Provider registries;
	
	private AspectsTA()
	{
	}
	
	@Override
	public void prepareReplacer(RecipeManager recipes, HolderLookup.Provider registries)
	{
		this.registries = registries;
		this.baseAspects.clear();
		this.mapOfRemovedAspects.clear();
		
		setBaseAspects(TTBlocks.JAR_NORMAL, aspect(VACUOS, 4), aspect(ALKIMIA, 8));
		
		removeAspects(ItemsTA.MITHRILLIUM_INGOT, VINCULUM);
		setBaseAspects(Items.EGG, aspect(PERMUTATIO, 6));
		
		setBaseAspects(ItemTags.BUTTONS, aspect(IMPERIUM, 5));
		setBaseAspects(Tags.Items.MUSIC_DISCS, aspect(SONUS, 20));
		
		setBaseAspects(Blocks.SCULK, aspect(SONUS, 2));
		setBaseAspects(Blocks.SCULK_SENSOR, aspect(SONUS, 5));
		setBaseAspects(Blocks.SCULK_CATALYST, aspect(SONUS, 25));
		setBaseAspects(Blocks.SCULK_SHRIEKER, aspect(SONUS, 25));
		setBaseAspects(Blocks.SCULK_VEIN, aspect(SONUS, 1));
		
		setBaseAspects(Blocks.OBSERVER, aspect(VISUM, 3));
		setBaseAspects(Blocks.LEVER, aspect(IMPERIUM, 5));
		setBaseAspects(Blocks.TRIPWIRE_HOOK, aspect(IMPERIUM, 5));
		setBaseAspects(TTBlocks.PLANT_VISHROOM, aspect(VITIUM, 8));
		setBaseAspects(Blocks.NOTE_BLOCK, aspect(SONUS, 8));
		setBaseAspects(Blocks.JUKEBOX, aspect(SONUS, 12));
		setBaseAspects(Items.WATER_BUCKET, aspect(FLUCTUS, 4));
		setBaseAspects(Blocks.CHEST, aspect(VACUOS, 6));
		setBaseAspects(Items.GUNPOWDER, aspect(EXITIUM, 10));
		setBaseAspects(Blocks.COBBLESTONE, aspect(EXITIUM, 1));
		setBaseAspects(Blocks.NETHERRACK, aspect(EXITIUM, 1));
		setBaseAspects(Blocks.DRAGON_EGG, aspect(DRACO, 100));
		setBaseAspects(Items.DRAGON_BREATH, aspect(DRACO, 25));
		setBaseAspects(TTItems.THAUMOMETER, aspect(VISUM, 20));
		setBaseAspects(Items.CARROT, aspect(VISUM, 10));
		setBaseAspects(Blocks.NETHER_BRICKS, aspect(INFERNUM, 15));
		setBaseAspects(Blocks.NETHER_BRICK_STAIRS, aspect(INFERNUM, 10));
		setBaseAspects(Blocks.NETHER_BRICK_FENCE, aspect(INFERNUM, 5));
		setBaseAspects(Blocks.PISTON, aspect(FLUCTUS, 10), aspect(VENTUS, 10));
		setBaseAspects(TTBlocks.LOG_GREATWOOD, aspect(PRAECANTATIO, 10));
//		appendAspects(ItemsTAR.ZEITH_FUR, aspect(COGNITIO, 15), aspect(DRACO, 15), aspect(VICTUS, 15), aspect(CAELES, 2), aspect(AURAM, 20));
		setBaseAspects(Items.DRAGON_HEAD, aspect(DRACO, 30));
		setBaseAspects(Items.FEATHER, aspect(VENTUS, 5));
		setBaseAspects(Items.ROTTEN_FLESH, aspect(MORTUUS, 2));
		setBaseAspects(ItemsTA.VOID_FRUIT, aspect(ALIENIS, 4), aspect(HERBA, 5), aspect(COGNITIO, 1));
		setBaseAspects(BlocksTA.TAINTWOOD_PLANKS, aspect(VITIUM, 2));
		setBaseAspects(Items.CAKE, aspect(GULA, 7));
		setBaseAspects(Items.COOKIE, aspect(GULA, 1));
		
		appendFinalAspects(TagsTA.Items.INGOTS_ADAMINITE, aspect(CAELES, 16));
		appendFinalAspects(TagsTA.Items.INGOTS_MITHRILLIUM, aspect(CAELES, 6));
		appendFinalAspects(TTBlocks.ARCANE_EAR, aspect(SONUS, 12));
		appendFinalAspects(TTBlocks.LEVITATOR, aspect(FLUCTUS, 12), aspect(VENTUS, 20));
//		appendFinalAspects(Blocks.TNT, aspect(EXITIUM, 50));
	}
	
	@Override
	public void modifyBaseAspects(HolderLookup.Provider registries, Map<Item, AspectList> aspectMap)
	{
		for(var e : baseAspects.entrySet())
		{
			var currentAspects = aspectMap.getOrDefault(e.getKey(), AspectList.EMPTY);
			var newAspects = currentAspects.add(e.getValue());
			aspectMap.put(e.getKey(), newAspects);
		}
	}
	
	@Override
	public @NotNull AspectList replaceAspects(Item item, RecipeManager recipes, HolderLookup.Provider registries, IAspectIndex partial, AspectList list)
	{
		var add = appendedAspects.get(item);
		if(add != null)
			list = list.add(add);
		var rem = mapOfRemovedAspects.get(item);
		if(rem == null)
			return list;
		return AspectUtil.removeWildcard(list, rem);
	}
	
	private AspectInstance aspect(ResourceKey<IAspect> tag, int count)
	{
		return new AspectInstance(registries.holderOrThrow(tag), count);
	}
	
	private void setBaseAspects(ItemLike res, AspectInstance... toAdd)
	{
		Item item = res.asItem();
		baseAspects.put(item, baseAspects.getOrDefault(item, AspectList.EMPTY).add(AspectList.of(toAdd)));
	}
	
	private void setBaseAspects(TagKey<Item> tag, AspectInstance... toAdd)
	{
		expand(tag, it -> setBaseAspects(it, toAdd));
	}
	
	private void appendFinalAspects(ItemLike res, AspectInstance... toAdd)
	{
		Item item = res.asItem();
		appendedAspects.put(item, appendedAspects.getOrDefault(item, AspectList.EMPTY).add(AspectList.of(toAdd)));
	}
	
	private void appendFinalAspects(TagKey<Item> tag, AspectInstance... toAdd)
	{
		expand(tag, it -> appendFinalAspects(it, toAdd));
	}
	
	@SafeVarargs
	private void removeAspects(ItemLike res, ResourceKey<IAspect>... aspects)
	{
		Item item = res.asItem();
		var removed = mapOfRemovedAspects.getOrDefault(item, AspectList.EMPTY);
		
		for(var aspect : aspects)
		{
			Holder<IAspect> holder = Aspects.resolve(registries, aspect);
			if(holder == null) continue;
			int amt = removed.amountOf(holder);
			if(amt == AspectUtil.WILDCARD) continue;
			removed = removed.add(holder, AspectUtil.WILDCARD);
		}
		
		mapOfRemovedAspects.put(item, removed);
	}
	
	private void expand(TagKey<Item> tag, Consumer<Item> handler)
	{
		registries.lookupOrThrow(Registries.ITEM).get(tag).ifPresent(nt ->
		{
			for(var holder : nt)
				handler.accept(holder.value());
		});
	}
	
	@SubscribeEvent
	public static void onCommonSetup(FMLCommonSetupEvent event)
	{
		event.enqueueWork(() ->
		{
			AspectReplacersTA.register(List.of(
					INSTANCE
			));
			RegisterAspectReplacersEvent contributors = new RegisterAspectReplacersEvent();
			ModLoader.postEvent(contributors);
			AspectReplacersTA.register(contributors.replacers());
		});
	}
	
	@SubscribeEvent
	public static void registerContributors(RegisterAspectContributorsEvent e)
	{
		e.register(new FluxConcentratorAspectContributor());
	}
	
	private static ResourceKey<IAspect> key(String tag)
	{
		return ResourceKey.create(IAspect.REGISTRY_KEY, InfoTA.id(tag));
	}
}