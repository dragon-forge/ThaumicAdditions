package dev.zeith.thaumadds.content.seal.instances;

import dev.zeith.lzvm.jvm.LzExpression;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.content.seal.effects.SealEffectPickup;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public class SealInstPickup
		extends SealEffectInstance<SealEffectPickup>
		implements IServerTickingSealInstance, IClientTickingSealInstance
{
	public final PosCursor cursor = new PosCursor();
	
	public final LzExpression onWork;
	
	public SealInstPickup(ISealEntity seal, SealEffectPickup config)
	{
		super(seal, config);
		cursor.setAxes(Direction.Axis.Y, Direction.Axis.X);
		onWork = createExpression(config.onWork());
	}
	
	protected void tick(Level level)
	{
		if(seal.isReceivingRedstone()) return;
		defineWorkingArea();
		
		var pos = seal.getSealPos();
		var shape = level.getBlockState(pos).getShape(level, pos);
		if(shape.isEmpty()) return;
		
		var center = shape.bounds().getCenter().add(Vec3.atLowerCornerOf(pos));
		AABB box = cursor.boundary();
		
		for(var ie : level.getEntitiesOfClass(ItemEntity.class, box))
			if(!ie.getItem().isEmpty() && !ie.isRemoved())
			{
				var dir = center.subtract(ie.getBoundingBox().getCenter()).normalize().scale(0.1);
				
				ie.setNoGravity(true);
				ie.setDeltaMovement(dir);
				stayWorking();
			}
	}
	
	@Override
	public void updateClient(Level level)
	{
		tick(level);
	}
	
	@Override
	public void updateServer(ServerLevel level)
	{
		tick(level);
	}
	
	@Override
	public void entityInside(Entity entity)
	{
		if(!(entity instanceof ItemEntity ie)) return;
		
		var level = seal.getSealLevel();
		if(level.isClientSide() || !(level instanceof ServerLevel sl)) return;
		
		if(ie.getItem().isEmpty())
		{
			ie.discard();
			return;
		}
		
		if(seal.isReceivingRedstone()) return;
		
		var behind = seal.getSealPos().relative(seal.getSealDirection().getOpposite());
		
		for(var face : Direction.values())
		{
			var handler = sl.getCapability(Capabilities.ItemHandler.BLOCK, behind, face);
			if(handler == null) continue;
			
			var leftover = ItemHandlerHelper.insertItem(handler, ie.getItem(), false);
			if(leftover.isEmpty())
			{
				ie.setItem(ItemStack.EMPTY);
				ie.discard();
				onWork.get();
				return;
			}
		}
	}
	
	protected void defineWorkingArea()
	{
		int radius = config.radius();
		SealEffectInstance.fromSealAndRange(cursor, seal, radius, -3, 3);
	}
}