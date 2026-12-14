package dev.zeith.thaumadds.event;

import dev.zeith.thaumadds.content.item.belt.ItemBeltBase;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.*;

@EventBusSubscriber
public class BeltEvents
{
	@SubscribeEvent
	public static void onFall(LivingFallEvent e)
	{
		var entity = e.getEntity();
		
		float fallDistance = e.getDistance();
		for(var stack : getEquippedBelts(entity))
		{
			var item = stack.getItem();
			if(item instanceof ItemBeltBase belt)
				fallDistance = belt.updateFallDistance(entity, stack, fallDistance);
		}
		
		e.setDistance(fallDistance);
	}
	
	private static List<ItemStack> getEquippedBelts(LivingEntity entity)
	{
		var stacks = new ArrayList<ItemStack>();
		CuriosApi.getCuriosInventory(entity)
				 .flatMap(handler -> handler.getStacksHandler(ItemBeltBase.SLOT_ID))
		         .ifPresent(curioStacks ->
				 {
					 var handler2 = curioStacks.getStacks();
					 for(int i = 0; i < handler2.getSlots(); ++i)
					 {
						 var stack = handler2.getStackInSlot(i);
						 if(!stack.isEmpty()) stacks.add(stack);
					 }
				 });
		return stacks;
	}
}