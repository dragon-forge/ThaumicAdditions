package dev.zeith.thaumadds.content.item;

import dev.zeith.thaumadds.init.EntitiesTA;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

public class ItemChester
		extends Item
{
	public ItemChester()
	{
		super(new Properties().stacksTo(16));
	}
	
	@Override
	public InteractionResult useOn(UseOnContext context)
	{
		var level = context.getLevel();
		var pos = context.getClickedPos().relative(context.getClickedFace());
		
		if(!level.isClientSide())
		{
			if(level.isEmptyBlock(pos))
			{
				var chester = EntitiesTA.CHESTER.create(level);
				if(chester != null)
				{
					chester.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0F, 0.0F);
					if(context.getPlayer() instanceof ServerPlayer sp)
						chester.owner = sp.getUUID();
					level.addFreshEntity(chester);
				}
				
				context.getItemInHand().shrink(1);
			} else return InteractionResult.PASS;
		}
		
		return InteractionResult.sidedSuccess(level.isClientSide());
	}
}