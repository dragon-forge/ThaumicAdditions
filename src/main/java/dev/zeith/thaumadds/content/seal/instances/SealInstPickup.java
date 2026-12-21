package dev.zeith.thaumadds.content.seal.instances;

import dev.zeith.lzvm.jvm.LzExpression;
import dev.zeith.lzvm.op.ReadonlyLzVarOp;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.funcs.IFunctionRegistry;
import dev.zeith.thaumadds.content.seal.effects.SealEffectPickup;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.zeith.hammeranims.api.animation.interp.Query;

import static dev.zeith.lzvm.op.LzVarOp.readOnly;

public class SealInstPickup
		extends SealEffectInstance<SealEffectPickup>
		implements IServerTickingSealInstance, IClientTickingSealInstance
{
	public final PosCursor cursor = new PosCursor();
	
	protected Vec3 lastPos = Vec3.ZERO;
	protected Vec3 depositPos = Vec3.ZERO;
	public final LzExpression onTug, onPickup;
	
	public SealInstPickup(ISealEntity seal, SealEffectPickup config)
	{
		super(seal, config);
		cursor.setAxes(Direction.Axis.Y, Direction.Axis.X);
		onTug = createExpression(config.onTug());
		onPickup = createExpression(config.onPickup());
	}
	
	@Override
	public void registerScoped(Query q, IFunctionRegistry registry)
	{
		super.registerScoped(q, registry);
		q.setVariable("seal.target.exists", ReadonlyLzVarOp.ofBool(() -> lastPos != Vec3.ZERO));
		q.setVariable("seal.target.x", readOnly(() -> lastPos.x));
		q.setVariable("seal.target.y", readOnly(() -> lastPos.y));
		q.setVariable("seal.target.z", readOnly(() -> lastPos.z));
		q.setVariable("seal.storage.x", readOnly(() -> depositPos.x));
		q.setVariable("seal.storage.y", readOnly(() -> depositPos.y));
		q.setVariable("seal.storage.z", readOnly(() -> depositPos.z));
	}
	
	protected void tick(Level level)
	{
		if(seal.isReceivingRedstone() || !checkCondition()) return;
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
				lastPos = ie.getBoundingBox().getCenter();
				onTug.get();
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
		if(level.isClientSide() || !(level instanceof ServerLevel sl) || !checkCondition()) return;
		
		if(ie.getItem().isEmpty())
		{
			ie.discard();
			return;
		}
		
		if(seal.isReceivingRedstone()) return;
		
		for(var e : findAllContainers(sl).entrySet())
		{
			var it = ie.getItem();
			int prevCount = it.getCount();
			var leftover = ItemHandlerHelper.insertItem(e.getValue(), it, false);
			
			if(leftover.isEmpty())
			{
				ie.setItem(ItemStack.EMPTY);
				lastPos = ie.getBoundingBox().getCenter();
				depositPos = Vec3.atLowerCornerOf(e.getKey());
				ie.discard();
				onPickup.get();
				return;
			}
			
			if(leftover.getCount() < prevCount)
			{
				ie.setItem(leftover);
				lastPos = ie.getBoundingBox().getCenter();
				depositPos = Vec3.atLowerCornerOf(e.getKey());
				onPickup.get();
			}
		}
	}
	
	protected void defineWorkingArea()
	{
		int radius = config.radius();
		SealEffectInstance.fromSealAndRange(cursor, seal, radius, -3, 3);
	}
}