package dev.zeith.thaumadds.content.tile;

import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.api.damagesource.TTDamageSources;
import com.leclowndu93150.thaumaturge.content.essentia.flow.*;
import com.leclowndu93150.thaumaturge.registry.TTMobEffects;
import dev.zeith.thaumadds.content.recipe.FluxConcentratorRecipe;
import dev.zeith.thaumadds.content.recipe.input.FluxConcentratorRecipeInput;
import dev.zeith.thaumadds.init.RecipeTypesTA;
import dev.zeith.thaumadds.net.S2CPacketSpawnFluxParticles;
import dev.zeith.thaumadds.util.BlockHelper;
import it.unimi.dsi.fastutil.longs.*;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.io.NBTSerializable;
import org.zeith.hammerlib.net.*;
import org.zeith.hammerlib.tiles.TileSyncableTickable;

import java.util.*;

public class TileFluxConcentrator
		extends TileSyncableTickable
		implements EssentiaIntakeHost
{
	private static final int INTAKE_SUCTION = 128;
	private static final int INTAKE_INTERVAL = 5;
	private static final int MAX_CHARGES = 20;
	
	public final EssentiaIntake intake = new EssentiaIntake(this, TTAspects.VITIUM, INTAKE_SUCTION, INTAKE_INTERVAL);
	
	@NBTSerializable
	private boolean reserve;
	
	@NBTSerializable
	public int charges, cooldown;
	
	protected List<BlockPos> fluxed = new ArrayList<>();
	
	protected Map<BlockPos, BlockState> cache = new HashMap<>();
	
	protected List<RecipeHolder<FluxConcentratorRecipe>> concentratorRecipes = List.of();
	protected final Map<BlockPos, FluxConcentratorRecipe> positionedCache = new HashMap<>();
	
	protected boolean changed = false;
	
	public TileFluxConcentrator(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
	}
	
	@Override
	public void serverTick()
	{
		if(cooldown > 0)
		{
			--cooldown;
			setChanged();
		}
		
		// Periodically query all available recipe
		if(concentratorRecipes.isEmpty() || atTickRate(20))
			concentratorRecipes = level.getRecipeManager().getAllRecipesFor(RecipeTypesTA.FLUX_CONCENTRATOR);
		
		pullEssentia();
		transferReserve();
		
		if(level.getBestNeighborSignal(worldPosition) > 0)
		{
			if(!fluxed.isEmpty() && atTickRate(5))
			{
				BlockPos furthest = fluxed.getFirst();
				for(BlockPos pos : fluxed)
					if(pos.distSqr(worldPosition) > furthest.distSqr(worldPosition))
						furthest = pos;
				fluxed.remove(furthest);
				changed = true;
			}
		} else
		{
			if(atTickRate(20))
				pollute();
			
			var rand = level.random;
			
			if(charges > 0 && !fluxed.isEmpty() && atTickRate(5))
			{
				final int len = Math.min(fluxed.size() / 2, 5);
				
				LongSet visited = new LongOpenHashSet(len);
				for(int i = 0; i < len; ++i)
				{
					BlockPos sel = fluxed.get(rand.nextInt(fluxed.size()));
					visited.add(sel.asLong());
				}
				
				Network.sendToArea(new HLTargetPoint(worldPosition, 32, level), new S2CPacketSpawnFluxParticles(visited.toLongArray()));
			}
			
			if(!fluxed.isEmpty() && atTickRate(600) && rand.nextBoolean())
			{
				BlockPos sel = fluxed.get(rand.nextInt(fluxed.size()));
				AuraHelper.polluteAura(level, sel, 0.5F + rand.nextFloat() * 0.5F, true);
			}
		}
		
		if(changed)
		{
			changed = false;
			setChanged();
			sync();
		}
	}
	
	protected void pullEssentia()
	{
		if(!wantsEssentia() || !intake.pullOne())
			return;
		if(charges >= MAX_CHARGES)
			reserve = true;
		else
			charges = Math.max(charges + MAX_CHARGES, MAX_CHARGES);
		setChanged();
	}
	
	protected void transferReserve()
	{
		if(charges > 0 || !reserve)
		{
			return;
		}
		reserve = false;
		charges = MAX_CHARGES;
		setChanged();
	}
	
	protected void pollute()
	{
		var facing = intakeFace();
		
		if(fluxed.isEmpty())
		{
			fluxed.add(worldPosition.relative(facing.getOpposite()));
			cache.put(fluxed.getFirst(), level.getBlockState(fluxed.getFirst()));
		}
		
		int fs = fluxed.size();
		
		int mx = Integer.MAX_VALUE;
		int my = Integer.MAX_VALUE;
		int mz = Integer.MAX_VALUE;
		int xx = Integer.MIN_VALUE;
		int xy = Integer.MIN_VALUE;
		int xz = Integer.MIN_VALUE;
		
		boolean changed = false;
		for(int i = 0; i < fs; ++i)
		{
			BlockPos pos = fluxed.get(i);
			
			mx = Math.min(pos.getX(), mx);
			my = Math.min(pos.getY(), my);
			mz = Math.min(pos.getZ(), mz);
			xx = Math.max(pos.getX(), xx);
			xy = Math.max(pos.getY(), xy);
			xz = Math.max(pos.getZ(), xz);
			
			for(int j = pos.getY(), height = level.getMaxBuildHeight(); j < height; ++j)
			{
				BlockPos ap = pos.above(j - pos.getY());
				if(!BlockHelper.isPassable(level, ap, Direction.UP))
					break;
				if(j == height - 1)
				{
					fluxed.clear();
					return;
				}
			}
			
			if(pos.distSqr(worldPosition) < 256)
			{
				var cached = cache.get(pos);
				var state = level.getBlockState(pos);
				if(!Objects.equals(cached, state))
					changed = true;
				
				BlockPos targ;
				for(var face : Direction.values())
					if(BlockHelper.isPassable(level, pos, face) && !fluxed.contains(targ = pos.relative(face)))
					{
						var rs = level.getBlockState(targ);
						if(BlockHelper.isPassable(level, targ, face.getOpposite()) || findRecipe(targ) != null)
						{
							fluxed.add(targ);
							cache.put(targ, rs);
							--charges;
						}
					}
			}
		}
		if(changed)
		{
			redefine();
			this.changed = true;
		}
		
		for(var elb : level.getEntitiesOfClass(LivingEntity.class, new AABB(mx, my, mz, xx + 1, xy + 1, xz + 1)))
			if(fluxed.contains(elb.blockPosition()))
			{
				elb.addEffect(new MobEffectInstance(TTMobEffects.VIS_EXHAUST, 219));
				if(atTickRate(30))
					elb.hurt(TTDamageSources.dissolve(level), 1.0F);
				if(charges >= 5)
					charges -= 5;
			}
		
		if(cooldown <= 0 && charges >= 10)
		{
			cooldown += 200;
			for(int i = 0; i < fluxed.size(); ++i)
			{
				BlockPos pos = fluxed.get(i);
				
				FluxConcentratorRecipe recipe;
				if(!level.isEmptyBlock(pos) && (recipe = findRecipe(pos)) != null)
				{
					var res = recipe.getResultState(new FluxConcentratorRecipeInput(pos, worldPosition), level);
					if(res != null) level.setBlockAndUpdate(pos, res);
					
					cooldown += 400;
					charges -= 10;
					this.changed = true;
					break;
				}
			}
		}
	}
	
	protected void redefine()
	{
		fluxed.clear();
		cache.clear();
		
		var world = level;
		var facing = intakeFace();
		
		fluxed.add(worldPosition.relative(facing.getOpposite()));
		cache.put(fluxed.getFirst(), world.getBlockState(fluxed.getFirst()));
		
		for(int i = 0; i < fluxed.size(); ++i)
		{
			BlockPos pos = fluxed.get(i);
			
			for(int j = pos.getY(); j < world.getHeight(); ++j)
			{
				BlockPos ap = pos.above(j - pos.getY());
				if(!BlockHelper.isPassable(world, ap, Direction.UP))
					break;
				if(j == world.getHeight() - 1)
				{
					fluxed.clear();
					return;
				}
			}
			
			if(pos.distSqr(worldPosition) < 256)
			{
				BlockPos targ;
				for(var face : Direction.values())
					if(BlockHelper.isPassable(world, pos, face) && !fluxed.contains(targ = pos.relative(face)))
					{
						var rs = world.getBlockState(targ);
						if(BlockHelper.isPassable(world, targ, face.getOpposite()) || findRecipe(targ) != null)
						{
							fluxed.add(targ);
							cache.put(targ, rs);
							changed = true;
						}
					}
			}
		}
	}
	
	protected @Nullable FluxConcentratorRecipe findRecipe(final BlockPos pos)
	{
		if(level == null) return null;
		
		final FluxConcentratorRecipeInput input = new FluxConcentratorRecipeInput(pos, worldPosition);
		
		final var cached = positionedCache.get(pos);
		if(cached != null)
		{
			if(cached.matches(input, level))
				return cached;
			positionedCache.remove(pos);
		}
		
		for(int i = 0, len = concentratorRecipes.size(); i < len; i++)
		{
			final var r = concentratorRecipes.get(i).value();
			if(r.matches(input, level))
			{
				positionedCache.put(pos, r);
				return r;
			}
		}
		return null;
	}
	
	@Override
	public Direction intakeFace()
	{
		return getBlockState().getValue(BlockStateProperties.FACING);
	}
	
	@Override
	public boolean wantsEssentia()
	{
		return !reserve || charges < MAX_CHARGES;
	}
	
	@Override
	public CompoundTag writeNBT(CompoundTag nbt, HolderLookup.Provider provider)
	{
		nbt = super.writeNBT(nbt, provider);
		
		var positions = new long[fluxed.size()];
		for(int i = 0, fluxedSize = positions.length; i < fluxedSize; i++)
			positions[i] = fluxed.get(i).asLong();
		nbt.putLongArray("FPS", positions);
		
		return nbt;
	}
	
	@Override
	public void readNBT(CompoundTag nbt, HolderLookup.Provider provider)
	{
		var fps = nbt.getLongArray("FPS");
		fluxed.clear();
		for(var l : fps) fluxed.add(BlockPos.of(l));
		
		super.readNBT(nbt, provider);
	}
	
	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider provider)
	{
		var tag = new CompoundTag();
		// Avoid synchronizing all the saved block for no reason.
		return tag;
	}
	
	@Override
	public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider provider)
	{
	
	}
}