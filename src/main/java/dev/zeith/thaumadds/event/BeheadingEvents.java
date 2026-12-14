package dev.zeith.thaumadds.event;

import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.api.item.IBeheadingWeaponItem;
import dev.zeith.thaumadds.content.recipe.BeheadingRecipe;
import dev.zeith.thaumadds.content.recipe.input.EntityRecipeInput;
import dev.zeith.thaumadds.init.RecipeTypesTA;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

@EventBusSubscriber
public class BeheadingEvents
{
	@SubscribeEvent
	public static void addBeheadingDrops(LivingDropsEvent e)
	{
		var ent = e.getEntity();
		var ds = e.getSource();
		
		var weapon = ds.getWeaponItem();
		if(weapon == null || weapon.isEmpty() || !(weapon.getItem() instanceof IBeheadingWeaponItem beh) || !(ent.level() instanceof ServerLevel level)) return;
		
		var rng = level.getRandomSequence(InfoTA.id("beheading_rolls"));
		if(!beh.shouldDropHead(ent, ds, rng, weapon)) return;
		
		var params = new LootParams.Builder(level)
				.withOptionalParameter(LootContextParams.DAMAGE_SOURCE, ds)
				.withOptionalParameter(LootContextParams.ATTACKING_ENTITY, ds.getEntity())
				.withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, ds.getDirectEntity())
				.withOptionalParameter(LootContextParams.LAST_DAMAGE_PLAYER, ent.getLastAttacker() instanceof Player p ? p : null);
		var input = new EntityRecipeInput(ent, weapon, params);
		
		BeheadingRecipe beheading = null;
		for(RecipeHolder<BeheadingRecipe> r : level.getRecipeManager().getAllRecipesFor(RecipeTypesTA.BEHEADING))
		{
			var bh = r.value();
			if(bh.matches(input, level))
			{
				beheading = bh;
				break;
			}
		}
		if(beheading == null) return;
		
		var drops = e.getDrops();
		final ItemStack output = beheading.assemble(input, level.registryAccess());
		if(drops.stream().anyMatch(ie -> ItemStack.isSameItem(ie.getItem(), output)))
			return;
		
		if(!output.isEmpty())
		{
			var prev = ent.captureDrops();
			ent.captureDrops(e.getDrops());
			ent.spawnAtLocation(output);
			ent.captureDrops(prev);
		}
	}
}