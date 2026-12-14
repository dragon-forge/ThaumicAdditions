package dev.zeith.thaumadds.content.tile;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.api.essentia.*;
import com.leclowndu93150.thaumaturge.content.aspect.ReadOnlyAspectContainer;
import com.leclowndu93150.thaumaturge.content.particle.VisSparkleParticleOptions;
import dev.zeith.lzvm.op.LzVarOp;
import dev.zeith.thaumadds.init.*;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.*;
import org.joml.*;
import org.zeith.hammeranims.api.animation.interp.Query;
import org.zeith.hammeranims.api.animsys.*;
import org.zeith.hammeranims.api.animsys.layer.AnimationLayer;
import org.zeith.hammeranims.api.tile.IAnimatedTile;
import org.zeith.hammerlib.api.io.NBTSerializable;
import org.zeith.hammerlib.net.properties.PropertyBool;
import org.zeith.hammerlib.tiles.TileSyncableTickable;
import org.zeith.hammerlib.util.java.DirectStorage;
import org.zeith.hammerlib.util.physics.FrictionRotator;

import java.lang.Math;

public class TileAuraCharger
		extends TileSyncableTickable
		implements IEssentiaConduit, IAnimatedTile, ReadOnlyAspectContainer
{
	protected final AnimationSystem animations = AnimationSystem.create(this);
	
	public static final int CAPACITY = 10;
	private static final int INTAKE_SUCTION = 128;
	private static final float OVERCHARGE_FACTOR = 2.5F;
	private static final float VIS_PER_ESSENTIA = 10.0F;
	
	@NBTSerializable("Amount")
	public int amount;
	
	@NBTSerializable("Spinner")
	public final FrictionRotator spinner = new FrictionRotator();
	
	protected boolean rotating;
	
	protected final PropertyBool isRotating = new PropertyBool(DirectStorage.create(v -> rotating = v, () -> rotating));
	
	public TileAuraCharger(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
		dispatcher.registerProperty("rotating", isRotating);
		spinner.friction = 0.25F;
	}
	
	@Override
	public void clientTick()
	{
		spinner.friction = 0.25F;
		animations.tick();
		spinner.update();
		
		if(rotating)
		{
			spinner.speedupTo(6.0F, 1.0F);
			
			var auramColor = registryAccess().holderOrThrow(TTAspects.AURAM).value().color();
			Matrix4d[] fxs = {
					getAnimatedBoneMatrix("fx_1", 1.0F),
					getAnimatedBoneMatrix("fx_2", 1.0F),
			};
			
			var world = level;
			var rng = world.random;
			
			Vector3d tmp = new Vector3d();
			
			for(Matrix4d fx : fxs)
			{
				if(fx == null) continue;
				var pos = fx.transformPosition(tmp.set(0));
				double x = pos.x, y = pos.y, z = pos.z;
				
				for(int i = 0; i < 4; i++)
				{
					var direction = fx.transformPosition(tmp.set(rng.nextGaussian() * 0.5, rng.nextFloat() * 6.0, rng.nextGaussian() * 0.5));
					world.addParticle(new VisSparkleParticleOptions(direction.x, direction.y, direction.z, auramColor), x, y, z, 0, 0, 0);
				}
			}
		}
	}
	
	@Override
	public void serverTick()
	{
		spinner.friction = 0.25F;
		animations.tick();
		spinner.update();
		
		if(level.getBestNeighborSignal(worldPosition) > 0)
		{
			setRotating(false);
			return;
		}
		
		float base = AuraHelper.getAuraBase(level, worldPosition);
		float vis = AuraHelper.getVis(level, worldPosition);
		
		if(amount > 0 && vis < base * OVERCHARGE_FACTOR)
		{
			setRotating(true);
			
			if(atTickRate(100))
			{
				AuraHelper.addVis(level, worldPosition, VIS_PER_ESSENTIA);
				--amount;
				sync();
			}
		} else
			setRotating(false);
		
		pullEssentia();
	}
	
	protected void setRotating(boolean value)
	{
		if(this.rotating != value)
		{
			this.isRotating.setBool(value);
			sync();
		}
	}
	
	public int getCapacity()
	{
		return CAPACITY;
	}
	
	protected void pullEssentia()
	{
		if(amount >= getCapacity())
			return;
		
		var wanted = Aspects.resolve(level, TTAspects.AURAM);
		if(wanted == null)
			return;
		
		var supplier = EssentiaAccess.conduit(level, worldPosition.below(), Direction.UP);
		if(supplier == null || !supplier.releasesOn(Direction.UP))
			return;
		
		var held = supplier.heldAspect(Direction.UP);
		if(held == null || !AspectUtil.same(held, wanted))
			return;
		
		int room = getCapacity() - amount;
		int taken = supplier.extract(held, room, Direction.UP, false);
		if(taken > 0)
		{
			amount += taken;
			sync();
		}
	}
	
	public void dropContents(Level lvl)
	{
		if(amount > 0)
			AuraHelper.polluteAura(lvl, worldPosition, amount, true);
	}
	
	protected boolean isIntake(@Nullable Direction side)
	{
		return side == Direction.DOWN;
	}
	
	protected boolean isAuram(@Nullable Holder<IAspect> aspect)
	{
		var wanted = Aspects.resolve(level, TTAspects.AURAM);
		return AspectUtil.same(aspect, wanted);
	}
	
	@Override
	public int insert(Holder<IAspect> aspect, int amountIn, Direction side, boolean simulate)
	{
		if(!isIntake(side) || !isAuram(aspect))
			return 0;
		
		int room = getCapacity() - this.amount;
		int add = Math.min(amountIn, room);
		
		if(!simulate && add > 0)
		{
			this.amount += add;
			sync();
		}
		
		return add;
	}
	
	@Override
	public int extract(Holder<IAspect> aspect, int amountIn, Direction side, boolean simulate)
	{
		return 0;
	}
	
	@Override
	public @Nullable Holder<IAspect> heldAspect(@Nullable Direction side)
	{
		if(!isIntake(side) || amount <= 0)
			return null;
		
		return Aspects.resolve(level, TTAspects.AURAM);
	}
	
	@Override
	public int heldAmount(@Nullable Direction side)
	{
		return isIntake(side) ? amount : 0;
	}
	
	@Override
	public EssentiaPull pull(@Nullable Direction side)
	{
		if(isIntake(side) && amount < getCapacity())
			return EssentiaPull.of(Aspects.resolve(level, TTAspects.AURAM), INTAKE_SUCTION);
		
		return EssentiaPull.NONE;
	}
	
	@Override
	public int pullThreshold()
	{
		return 0;
	}
	
	@Override
	public boolean releasesOn(Direction side)
	{
		return false;
	}
	
	@Override
	public boolean receivesOn(Direction side)
	{
		return isIntake(side);
	}
	
	@Override
	public boolean connectsOn(Direction side)
	{
		return isIntake(side);
	}
	
	@Override
	public int roomFor(Holder<IAspect> aspect, Direction side)
	{
		if(!isIntake(side) || !isAuram(aspect))
			return 0;
		
		return getCapacity() - amount;
	}
	
	protected boolean hasReceivedUpdate = false;
	
	@Override
	public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider provider)
	{
		if(hasReceivedUpdate)
		{
			float pRotation = spinner.rotation;
			float pSpeed = spinner.speed;
			float pCurrentSpeed = spinner.currentSpeed;
			
			super.handleUpdateTag(tag, provider);
			
			spinner.rotation = pRotation;
			spinner.speed = pSpeed;
			spinner.currentSpeed = pCurrentSpeed;
		} else
		{
			super.handleUpdateTag(tag, provider);
		}
		hasReceivedUpdate = true;
	}
	
	@Override
	public @NotNull Query createQuery()
	{
		var q = IAnimatedTile.super.createQuery();
		q.setVariable("query.spin", LzVarOp.readOnly(() -> spinner.getActualRotation(q.partialTicks)));
		return q;
	}
	
	@Override
	public void setupSystem(AnimationSystem.Builder builder)
	{
		builder.geometry(GeometryTA.AURA_CHARGER);
		builder.addLayers(AnimationLayer.builder(CommonLayerNames.AMBIENT).initialAnimation(AnimationsTA.AURA_CHARGER.holder("spinner")));
	}
	
	@Override
	public AnimationSystem getAnimationSystem()
	{
		return animations;
	}
	
	@Override
	public AspectList getAspects()
	{
		if(amount <= 0)
			return AspectList.EMPTY;
		
		var held = Aspects.resolve(level, TTAspects.AURAM);
		return held == null ? AspectList.EMPTY : AspectList.EMPTY.add(held, amount);
	}
}