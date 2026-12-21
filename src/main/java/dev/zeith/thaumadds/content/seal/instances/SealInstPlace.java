package dev.zeith.thaumadds.content.seal.instances;

import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.funcs.IFunctionRegistry;
import dev.zeith.thaumadds.content.seal.effects.SealEffectPlace;
import dev.zeith.thaumadds.util.ThaumicHelper;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammeranims.api.animation.interp.Query;

import static dev.zeith.lzvm.op.LzVarOp.readOnly;

public class SealInstPlace
		extends SealEffectInstance<SealEffectPlace>
		implements IServerTickingSealInstance
{
	public final PosCursor cursor = new PosCursor();
	
	protected BlockPos lastPos = BlockPos.ZERO;
	
	public SealInstPlace(ISealEntity seal, SealEffectPlace config)
	{
		super(seal, config);
		cursor.setAxes(Direction.Axis.Y, Direction.Axis.X);
	}
	
	@Override
	public void registerScoped(Query q, IFunctionRegistry registry)
	{
		super.registerScoped(q, registry);
		q.setVariable("seal.target.x", readOnly(() -> lastPos.getX()));
		q.setVariable("seal.target.y", readOnly(() -> lastPos.getY()));
		q.setVariable("seal.target.z", readOnly(() -> lastPos.getZ()));
	}
	
	@Override
	public void updateServer(ServerLevel level)
	{
		if(seal.tickCount() % config.interval() != 0 || seal.isReceivingRedstone()) return;
		defineWorkingArea();
		if(!checkCondition()) return;
		IItemHandler ctr = findContainer(level);
		if(ctr == null) return;
		
		for(int i = 0; i < 8; i++)
		{
			var pos = cursor.next().immutable();
			if(!level.isLoaded(pos)) continue;
			
			var above = pos.above();
			if(!level.getBlockState(above).isAir()) continue;
			
			if(replant(level, pos, ctr))
			{
				lastPos = pos;
				onWork.get();
				stayWorking();
				break;
			}
		}
	}
	
	protected boolean replant(ServerLevel level, BlockPos soilPos, @NotNull IItemHandler handler)
	{
		for(int slot = 0; slot < handler.getSlots(); slot++)
		{
			var stack = handler.extractItem(slot, 1, true);
			if(stack.isEmpty() || !config.filter().test(stack)) continue;
			
			if(!ThaumicHelper.useItem(level, stack, soilPos, Vec3.atLowerCornerWithOffset(soilPos.below(), 0.5, 1, 0.5), Direction.UP).consumesAction())
				continue;
			
			handler.extractItem(slot, 1, false);
			return true;
		}
		return false;
	}
	
	protected void defineWorkingArea()
	{
		int radius = config.radius();
		SealEffectInstance.fromSealAndRange(cursor, seal, radius, -2, 1);
	}
}