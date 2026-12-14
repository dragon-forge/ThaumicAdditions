package dev.zeith.thaumadds.event;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.api.capability.PlayerResearchAccess;
import com.leclowndu93150.thaumaturge.content.taint.item.ItemEssentiaCrystal;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.init.*;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;

@EventBusSubscriber
public class SaltCrushingEvents
{
	@SubscribeEvent
	public static void onFall(LivingFallEvent e)
	{
		float fallDistance = e.getDistance();
		if(!(e.getEntity() instanceof ServerPlayer pl)
				|| fallDistance < 3
				|| !canCrushCrystals(pl)
		) return;
		
		var box = pl.getBoundingBox();
		box = new AABB(box.minX, box.minY, box.minZ, box.maxX, box.minY + (box.maxY - box.minY) * 0.1, box.maxZ);
		
		// 2 crystals crushed
		// 1 extra crystal crushed per two block
		int crushPotential = fallDistance >= 15 ? 2 + Mth.floor(fallDistance / 4) : 0;
		
		int maxCrush = 0, crushed = 0;
		
		var level = pl.serverLevel();
		
		stop:
		for(var it : level.getEntitiesOfClass(ItemEntity.class, box))
		{
			if(!canCrush(it.getItem())) continue;
			++maxCrush;
			
			var rand = pl.getRandom();
			var stack = it.getItem();
			Holder<IAspect> aspect = ItemEssentiaCrystal.aspectOf(stack);
			
			if(crushPotential > 0)
				while(!stack.isEmpty())
				{
					stack.shrink(1);
					
					--crushPotential;
					++crushed;
					
					if(rand.nextInt(4) != 0)
					{
						var pos = it.position();
						ItemEntity ie = new ItemEntity(level, pos.x, pos.y, pos.z, ItemsTA.VIS_SALT.salt(aspect));
						it.setDeltaMovement(it.getDeltaMovement().add(
								(rand.nextDouble() - rand.nextDouble()) * 0.1,
								0,
								(rand.nextDouble() - rand.nextDouble()) * 0.1
						));
						it.setDefaultPickUpDelay();
						level.addFreshEntity(ie);
						level.playSound(null, pl, TTSounds.CRYSTAL.get(), SoundSource.PLAYERS, 1.0F, 0.8F);
					}
					
					if(crushPotential <= 0) break stop;
				}
			
			if(crushPotential <= 0) break stop;
		}
		
		if(maxCrush > 0 && crushed == 0)
			level.playSound(null, pl, TTSounds.CRYSTAL.get(), SoundSource.PLAYERS, 1.0F, 0.2F);
	}
	
	@SubscribeEvent
	public static void onPrePickup(ItemEntityPickupEvent.Pre e)
	{
		if(!canCrushCrystals(e.getPlayer()) || e.getItemEntity().hasPickUpDelay()) return;
		
		// Prevent crystals from being picked up if player is falling.
		// Needed to crush them into vis salt before they get picked up inside onFall.
		if(canCrush(e.getItemEntity().getItem()) && e.getPlayer().fallDistance > 3 && !e.getPlayer().onGround())
		{
			e.getItemEntity().setPickUpDelay(2);
			e.setCanPickup(TriState.FALSE);
		}
	}
	
	public static boolean canCrush(ItemStack stack)
	{
		Holder<IAspect> aspect;
		return !stack.isEmpty() && stack.getItem() instanceof ItemEssentiaCrystal
				&& (aspect = ItemEssentiaCrystal.aspectOf(stack)) != null
				&& aspect.getData(DataMapsTA.ASPECT_EFFECTS) != null;
	}
	
	public static boolean canCrushCrystals(Player player)
	{
		return PlayerResearchAccess.of(player).hasReachedStage(InfoTA.id("vis_salt"), 1);
	}
}