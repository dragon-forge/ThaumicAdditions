package dev.zeith.thaumadds.content.seal.instances;

import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.funcs.IFunctionRegistry;
import dev.zeith.thaumadds.content.seal.effects.SealEffectTickBoost;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import org.zeith.hammeranims.api.animation.interp.Query;
import org.zeith.hammerlib.api.forge.BlockAPI;
import org.zeith.hammerlib.api.io.NBTSerializable;

import java.util.*;

import static dev.zeith.lzvm.op.LzVarOp.readOnly;

public class SealInstTickBoost
		extends SealEffectInstance<SealEffectTickBoost>
		implements IServerTickingSealInstance
{
	@NBTSerializable
	public final PosCursor cursor = new PosCursor();
	
	protected final Set<BlockPos> boostingPositions = new HashSet<>();
	
	protected BlockPos lastPos = BlockPos.ZERO;
	
	public SealInstTickBoost(ISealEntity seal, SealEffectTickBoost config)
	{
		super(seal, config);
		cursor.setAxes(Direction.Axis.Y, Direction.Axis.X);
		workTimeout = config.interval();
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
		if(seal.isReceivingRedstone() || !checkCondition()) return;
		defineWorkingArea();
		int ticks = seal.tickCount();
		if(ticks % config.searchInterval() == 0)
			search(level);
		if(ticks % config.interval() == 0 && doBoost(level))
			stayWorking();
	}
	
	protected void search(ServerLevel level)
	{
		for(int i = 0, len = 12 + config.radius(); i < len; i++)
		{
			var pos = cursor.next();
			if(config.isBoostable(level, pos) && boostingPositions.add(pos.immutable()))
				seal.sealChanged(false);
			
			// DEBUG:
			// level.sendParticles(ParticleTypes.CRIT, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1, 0, 0, 0, 0);
		}
	}
	
	protected boolean doBoost(ServerLevel level)
	{
		if(boostingPositions.isEmpty())
			return false;
		boolean work = false;
		
		var rand = level.random;
		var eligible = new LinkedList<>(boostingPositions);
		
		final int bt = config.boostedTicks();
		final int max = Math.min(config.maxBoost(), eligible.size());
		
		for(int i = 0; i < max && !eligible.isEmpty(); ++i)
		{
			var pos = eligible.remove(rand.nextInt(eligible.size()));
			var chunk = level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4);
			if(chunk == null) continue;
			if(BlockAPI.tick(level, pos, bt))
			{
				work = true;
				
				lastPos = pos;
				onWork.get();
			}
		}
		
		return work;
	}
	
	@Override
	public CompoundTag serializeNBT(HolderLookup.Provider provider)
	{
		var nbt = super.serializeNBT(provider);
		if(!boostingPositions.isEmpty()) nbt.putLongArray("Boost", boostingPositions.stream().mapToLong(BlockPos::asLong).toArray());
		return nbt;
	}
	
	@Override
	public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt)
	{
		super.deserializeNBT(provider, nbt);
		boostingPositions.clear();
		for(long boost : nbt.getLongArray("Boost")) boostingPositions.add(BlockPos.of(boost));
	}
	
	protected void defineWorkingArea()
	{
		SealEffectInstance.fromSealAndRange(cursor, seal, config.radius(), -2, 2);
	}
}