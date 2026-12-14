package dev.zeith.thaumadds.api.event;

import lombok.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.EntityEvent;

@Setter
@Getter
public class GetEntityHeadEvent
		extends EntityEvent
{
	protected ItemStack head = ItemStack.EMPTY;
	
	public GetEntityHeadEvent(Entity entity)
	{
		super(entity);
	}
}