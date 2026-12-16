package dev.zeith.thaumadds.content.tile;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.content.aspect.*;
import com.leclowndu93150.thaumaturge.content.infusion.EssentiaSources;
import com.mojang.datafixers.util.Either;
import dev.zeith.thaumadds.content.data.CapturedEntity;
import dev.zeith.thaumadds.util.AspectUtil;
import lombok.Getter;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.extensions.IOwnedSpawner;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammerlib.api.io.NBTSerializable;
import org.zeith.hammerlib.net.properties.*;
import org.zeith.hammerlib.tiles.TileSyncableTickable;
import org.zeith.hammerlib.util.java.DirectStorage;
import org.zeith.hammerlib.util.physics.FrictionRotator;

public class TileEntitySummoner
		extends TileSyncableTickable
		implements ReadOnlyAspectContainer
{
	protected FrictionRotator spinner = new FrictionRotator();
	protected final IOwnedSpawner ownedSpawner = new IOwnedSpawner()
	{
		@Override
		public @NotNull Either<BlockEntity, Entity> getOwner()
		{
			return Either.left(TileEntitySummoner.this);
		}
	};
	
	@Getter
	@NBTSerializable("Entity")
	protected CapturedEntity entity;
	
	@NBTSerializable("Pending")
	protected AspectList _pending = AspectList.EMPTY;
	
	@NBTSerializable("SpawnDelay")
	protected int spawnDelay;
	
	public double spawnRange = 4;
	public int maxNearbyEntities = 6;
	
	protected Entity cachedRenderEntity;
	
	public final PropertyBool active = new PropertyBool();
	public final PropertyBase<AspectList> pending = new PropertyBaseCodec<>(AspectUtil.ASPECT_LIST_CODEC_SERIALIZER, DirectStorage.create(n -> _pending = n, () -> _pending));
	
	private final EssentiaSources essentiaSources;
	private int lastSuckedInTick;
	
	public TileEntitySummoner(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
		essentiaSources = new EssentiaSources(worldPosition).drainEffectTarget(Vec3.atCenterOf(pos));
		dispatcher.registerProperty("active", active);
		dispatcher.registerProperty("pending", pending);
		spinner.friction = 0.25F;
	}
	
	@Override
	public void clientTick()
	{
		spinner.update();
		super.clientTick();
		if(active.getBoolean())
			spinner.speedupTo(6.0F, 1.0F);
		else
			spinner.speedupTo(1.0F, 0.5F);
	}
	
	@Override
	public void serverTick()
	{
		super.serverTick();
		
		boolean redstone = level.getBestNeighborSignal(worldPosition) > 0;
		if(redstone || !(level instanceof ServerLevel sl))
		{
			active.setBool(false);
			return;
		}
		
		if(entity != null)
		{
			if(_pending.isEmpty())
			{
				lastSuckedInTick = ticksExisted;
				if(performSpawn(sl))
					resetPending();
			} else
			{
				AspectInstance first = _pending.entries().getFirst();
				if(atTickRate(6) && essentiaSources.drain(sl, first.aspect(), 0))
				{
					pending.set(_pending.remove(first.aspect(), 1));
					lastSuckedInTick = ticksExisted;
					setChanged();
				}
			}
		} else lastSuckedInTick = -1000;
		
		active.setBool(ticksExisted - lastSuckedInTick < 120);
	}
	
	public boolean performSpawn(ServerLevel level)
	{
		if(spawnDelay > 0)
		{
			--spawnDelay;
			setChanged();
			return false;
		}
		if(entity == null) return false;
		
		var rand = level.random;
		int spawnCount = 1 + rand.nextInt(4);
		
		int spawned = 0;
		for(int i = 0; i < spawnCount * 4; i++)
		{
			var res = trySpawnEntity(level);
			if(res.isTrue())
			{
				++spawned;
				if(spawned >= spawnCount) break;
			}
			if(res.isFalse()) break;
		}
		
		if(spawned == 0)
		{
			spawnDelay = 25 + rand.nextInt(50);
			setChanged();
			return false;
		}
		
		return spawned > 0;
	}
	
	protected TriState trySpawnEntity(ServerLevel pServerLevel)
	{
		if(entity == null) return TriState.FALSE;
		
		var rand = level.random;
		double d0 = worldPosition.getX() + (rand.nextDouble() - rand.nextDouble()) * this.spawnRange + 0.5;
		double d1 = worldPosition.getY() + rand.nextInt(3) - 1;
		double d2 = worldPosition.getZ() + (rand.nextDouble() - rand.nextDouble()) * this.spawnRange + 0.5;
		
		EntityType<?> type = this.entity.type().value();
		
		if(!pServerLevel.noCollision(type.getSpawnAABB(d0, d1, d2)))
		{
			spawnDelay = 5 + rand.nextInt(5);
			setChanged();
			return TriState.DEFAULT;
		}
		
		BlockPos blockpos = BlockPos.containing(d0, d1, d2);
		
		boolean vanillaResult = SpawnPlacements.getPlacementType(type).isSpawnPositionOk(pServerLevel, blockpos, type);
		if(!EventHooks.checkSpawnPlacements(type, pServerLevel, MobSpawnType.SPAWNER, blockpos, rand, vanillaResult))
			return TriState.DEFAULT;
		
		Entity entity = this.entity.create(pServerLevel, true);
		if(entity == null)
		{
			spawnDelay = 25 + rand.nextInt(100);
			setChanged();
			return TriState.DEFAULT;
		}
		
		int k = pServerLevel.getEntities(
				EntityTypeTest.forExactClass(entity.getClass()),
				new AABB(worldPosition).inflate(this.spawnRange),
				EntitySelector.NO_SPECTATORS
		).size();
		if(k >= this.maxNearbyEntities)
			return TriState.DEFAULT;
		
		entity.moveTo(d0, d1, d2, rand.nextFloat() * 360.0F, 0.0F);
		
		if(entity instanceof Mob mob)
		{
			SpawnData data = new SpawnData();
			if(!EventHooks.checkSpawnPositionSpawner(mob, pServerLevel, MobSpawnType.SPAWNER, data, null))
				return TriState.DEFAULT;
			boolean flag1 = data.getEntityToSpawn().size() == 1 && data.getEntityToSpawn().contains("id", 8);
			// Neo: Patch in FinalizeSpawn for spawners so it may be fired unconditionally, instead of only when vanilla would normally call it.
			// The local flag1 is the conditions under which the spawner will normally call Mob#finalizeSpawn.
			EventHooks.finalizeMobSpawnSpawner(mob, pServerLevel, pServerLevel.getCurrentDifficultyAt(entity.blockPosition()), MobSpawnType.SPAWNER, null, ownedSpawner, flag1);
			data.getEquipment().ifPresent(mob::equip);
		}
		
		if(!pServerLevel.addFreshEntity(entity))
		{
			spawnDelay = 25 + rand.nextInt(100);
			setChanged();
			return TriState.FALSE;
		}
		
		pServerLevel.levelEvent(LevelEvent.PARTICLES_MOBBLOCK_SPAWN, worldPosition, 0);
		pServerLevel.gameEvent(entity, GameEvent.ENTITY_PLACE, blockpos);
		if(entity instanceof Mob m) m.spawnAnim();
		
		return TriState.TRUE;
	}
	
	public float getSpin(float partialTicks)
	{
		return spinner.getActualRotation(partialTicks);
	}
	
	public boolean setEntity(CapturedEntity entity)
	{
		var prev = this.entity;
		this.cachedRenderEntity = null;
		this.entity = entity;
		
		var ce = getCachedEntity();
		if(ce != null)
		{
			AspectList cost = EntityAspects.of(ce);
			if(cost.isEmpty())
			{
				this.cachedRenderEntity = null;
				this.entity = prev;
				return false;
			}
		}
		
		resetPending();
		setChanged();
		sync();
		
		return true;
	}
	
	public void resetPending()
	{
		var ce = getCachedEntity();
		var prev = _pending;
		if(ce != null) pending.set(EntityAspects.of(ce));
		else pending.set(AspectList.EMPTY);
		if(!prev.equals(_pending))
		{
			setChanged();
			sync();
			lastSuckedInTick = ticksExisted;
		}
	}
	
	public Entity getCachedEntity()
	{
		if(cachedRenderEntity == null)
		{
			if(entity != null)
				cachedRenderEntity = entity.create(level, true);
		} else
		{
			if(entity == null || entity.type().value() != cachedRenderEntity.getType())
				cachedRenderEntity = null;
		}
		
		return cachedRenderEntity;
	}
	
	@Override
	public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider provider)
	{
		this.cachedRenderEntity = null;
		super.handleUpdateTag(tag, provider);
	}
	
	@Override
	public AspectList getAspects()
	{
		return _pending;
	}
}