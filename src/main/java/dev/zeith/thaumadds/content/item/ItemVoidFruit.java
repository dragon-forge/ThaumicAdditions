package dev.zeith.thaumadds.content.item;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.api.research.pool.AspectPoolAccess;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import net.minecraft.core.Holder;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import java.util.*;

public class ItemVoidFruit
		extends Item
{
	public ItemVoidFruit()
	{
		super(new Item.Properties()
				.food(new FoodProperties.Builder()
						.nutrition(5)
						.saturationModifier(2.0F)
						.alwaysEdible()
						.build()
				)
		);
	}
	
	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity)
	{
		ItemStack ret = super.finishUsingItem(stack, level, entity);
		if(level instanceof ServerLevel server && entity instanceof ServerPlayer player)
			onEaten(server, player);
		return ret;
	}
	
	private void onEaten(ServerLevel level, ServerPlayer player)
	{
		level.playSound(null, player.blockPosition(), TTSounds.POOF.value(), SoundSource.PLAYERS, 0.5F, player.getRandom().nextFloat() * 0.1F + 0.9F);
		
		var registry = level.registryAccess().registry(IAspect.REGISTRY_KEY).orElse(null);
		if(registry == null) return;
		List<Holder<IAspect>> aspectList = new LinkedList<>();
		for(var loc : registry.asHolderIdMap())
			if(AspectPoolAccess.isDiscovered(player, loc))
				aspectList.add(loc);
		if(aspectList.isEmpty()) return;
		
		var random = player.getRandom();
		
		var aspects = AspectList.EMPTY;
		
		for(int i = 0, base = 1 + random.nextInt(3); i < base + random.nextInt(3) && !aspectList.isEmpty(); ++i)
		{
			Holder<IAspect> aspect = aspectList.remove(random.nextInt(aspectList.size()));
			aspects = aspects.add(aspect, random.nextInt(1, 3));
		}
		
		AspectPoolAccess.grantAll(player, aspects);
	}
}