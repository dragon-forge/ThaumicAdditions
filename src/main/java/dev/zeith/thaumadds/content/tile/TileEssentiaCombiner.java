package dev.zeith.thaumadds.content.tile;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.api.essentia.*;
import com.leclowndu93150.thaumaturge.content.aspect.ReadOnlyAspectContainer;
import com.leclowndu93150.thaumaturge.content.essentia.jar.AbstractBlockEntityJar;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import dev.zeith.lzvm.op.LzVarOp;
import dev.zeith.thaumadds.init.*;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.*;
import org.zeith.hammeranims.api.animation.interp.Query;
import org.zeith.hammeranims.api.animsys.*;
import org.zeith.hammeranims.api.animsys.layer.AnimationLayer;
import org.zeith.hammeranims.api.tile.IAnimatedTile;
import org.zeith.hammerlib.api.io.NBTSerializable;
import org.zeith.hammerlib.net.properties.PropertyBool;
import org.zeith.hammerlib.tiles.TileSyncableTickable;
import org.zeith.hammerlib.util.java.DirectStorage;
import org.zeith.hammerlib.util.physics.FrictionRotator;

public class TileEssentiaCombiner
		extends TileSyncableTickable
		implements IEssentiaConduit, IAnimatedTile, ReadOnlyAspectContainer
{
	protected final AnimationSystem animations = AnimationSystem.create(this);
	public static final int MAX_CRAFT_TIME = 100;
	private static final int INTAKE_SUCTION = 128;
	
	public Holder<IAspect> inA, inB, output;
	
	@NBTSerializable("Vis")
	public int vis;
	
	@NBTSerializable("CraftingTime")
	public int craftingTime;
	
	@NBTSerializable("Crafting")
	public boolean crafting;
	
	@NBTSerializable("Spinner")
	public final FrictionRotator spinner = new FrictionRotator();
	
	protected boolean changed;
	
	protected final PropertyBool isCrafting = new PropertyBool(DirectStorage.create(v -> crafting = v, () -> crafting));
	
	public TileEssentiaCombiner(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
		dispatcher.registerProperty("crafting", isCrafting);
		spinner.friction = 0.5F;
	}
	
	@Override
	public void clientTick()
	{
		spinner.friction = 0.25F;
		animations.tick();
		spinner.update();
		
		if(crafting)
			spinner.speedupTo(20.0F, 1.0F);
	}
	
	@Override
	public void serverTick()
	{
		spinner.friction = 0.25F;
		animations.tick();
		spinner.update();
		
		boolean powered = level.getBestNeighborSignal(worldPosition) > 0;
		
		int newVis = (inA != null ? 1 : 0) + (inB != null ? 1 : 0) + (output != null ? 1 : 0);
		if(newVis != vis)
		{
			vis = newVis;
			setChanged();
			sync();
		}
		
		boolean isCrafting = false;
		
		var cout = getOutput(inA, inB);
		if(inA != null && inB != null && output == null && cout != null)
		{
			int max = getMaxCraftTime();
			if(craftingTime < max)
			{
				if(!powered)
				{
					craftingTime++;
					isCrafting = true;
					setChanged();
				}
				if(atTickRate(10) && !powered)
					level.playSound(null, worldPosition, TTSounds.PUMP.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
			}
			if(craftingTime >= max)
			{
				output = cout;
				craftingTime = 0;
				inA = null;
				inB = null;
				setChanged();
			}
		}
		
		if(this.crafting != isCrafting)
		{
			this.isCrafting.setBool(isCrafting);
			setChanged();
		}
		
		if(crafting)
			spinner.speedupTo(20.0F, 1.0F);
		
		pullEssentia();
		pushOutput();
		
		if(changed)
		{
			changed = false;
			setChanged();
			sync();
		}
		
		if(atTickRate(20))
			sync();
	}
	
	public int getMaxCraftTime()
	{
		return MAX_CRAFT_TIME;
	}
	
	protected void markChanged()
	{
		setChanged();
	}
	
	protected void pullEssentia()
	{
		var front = facing();
		
		pullFrom(front.getClockWise());
		pullFrom(front.getCounterClockWise());
	}
	
	protected void pullFrom(Direction face)
	{
		var remoteFace = face.getOpposite();
		
		var supplier = EssentiaAccess.conduit(level, worldPosition.relative(face), remoteFace);
		if(supplier == null || !supplier.releasesOn(remoteFace))
			return;
		
		var held = supplier.heldAspect(remoteFace);
		if(held == null || !canAccept(held))
			return;
		
		if(supplier.extract(held, 1, remoteFace, false) == 1)
		{
			if(inA == null)
				inA = held;
			else if(inB == null)
				inB = held;
			markChanged();
		}
	}
	
	protected void pushOutput()
	{
		if(output == null)
			return;
		
		var up = worldPosition.above();
		if(level.getBlockEntity(up) instanceof AbstractBlockEntityJar jar)
		{
			if(jar.insert(output, 1, Direction.UP, false) > 0)
			{
				output = null;
				markChanged();
			}
		} else
		{
			var supplier = EssentiaAccess.conduit(level, up, Direction.DOWN);
			if(supplier != null && supplier.receivesOn(Direction.DOWN) && supplier.insert(output, 1, Direction.DOWN, false) == 1)
			{
				output = null;
				markChanged();
			}
		}
	}
	
	protected Direction facing()
	{
		return getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);
	}
	
	public @Nullable Holder<IAspect> getOutput(@Nullable Holder<IAspect> a, @Nullable Holder<IAspect> b)
	{
		if(a == null || b == null)
			return null;
		
		var registry = level.registryAccess().registry(IAspect.REGISTRY_KEY).orElse(null);
		if(registry == null)
			return null;
		
		for(Holder<IAspect> s : registry.asHolderIdMap())
		{
			var value = s.value();
			if(value.isPrimal() || value.components().size() != 2)
				continue;
			
			var components = value.components();
			boolean first = AspectUtil.same(components.getFirst(), a);
			boolean second = AspectUtil.same(components.get(1), b);
			if(first && second || AspectUtil.same(components.getFirst(), b) && AspectUtil.same(components.get(1), a))
				return s;
		}
		
		return null;
	}
	
	public boolean isUsable(@Nullable Holder<IAspect> a)
	{
		if(a == null)
			return false;
		
		var registry = level.registryAccess().registry(IAspect.REGISTRY_KEY).orElse(null);
		if(registry == null)
			return false;
		
		for(Holder<IAspect> s : registry.asHolderIdMap())
		{
			var value = s.value();
			if(value.isPrimal() || value.components().size() != 2)
				continue;
			
			var components = value.components();
			if(AspectUtil.same(components.getFirst(), a) || AspectUtil.same(components.get(1), a))
				return true;
		}
		
		return false;
	}
	
	public boolean canAccept(@Nullable Holder<IAspect> type)
	{
		return canAccept(type, inA, inB);
	}
	
	protected boolean canAccept(@Nullable Holder<IAspect> type, @Nullable Holder<IAspect> a, @Nullable Holder<IAspect> b)
	{
		if(a == null && b == null)
			return isUsable(type);
		if(a == null && b != null)
			return getOutput(b, type) != null;
		if(a != null && b == null)
			return getOutput(a, type) != null;
		return false;
	}
	
	protected boolean isInputFace(@Nullable Direction side)
	{
		if(side == null || level == null)
			return false;
		
		var front = facing();
		return side == front.getClockWise() || side == front.getCounterClockWise();
	}
	
	public void dropContents(Level lvl)
	{
		if(vis > 0)
			AuraHelper.polluteAura(lvl, worldPosition, vis, true);
	}
	
	@Override
	public int insert(Holder<IAspect> aspect, int amount, Direction side, boolean simulate)
	{
		if(isInputFace(side) && canAccept(aspect))
		{
			if(inA == null)
			{
				inA = aspect;
				return 1;
			}
			
			if(inB == null)
			{
				inB = aspect;
				return 1;
			}
		}
		return 0;
	}
	
	@Override
	public int extract(Holder<IAspect> aspect, int amount, Direction side, boolean simulate)
	{
		if(!releasesOn(side))
			return 0;
		
		var out = output;
		if(out == null || !AspectUtil.same(aspect, out))
			return 0;
		
		int taken = Math.min(amount, 1); // the slot holds a single unit
		
		if(!simulate && taken > 0)
		{
			output = null;
			markChanged();
		}
		
		return taken;
	}
	
	@Override
	public @Nullable Holder<IAspect> heldAspect(@Nullable Direction side)
	{
		var front = facing();
		return front == Direction.UP ? output : front == front.getClockWise() ? inA : front == front.getCounterClockWise() ? inB : null;
	}
	
	@Override
	public int heldAmount(@Nullable Direction side)
	{
		return heldAspect(side) != null ? 1 : 0;
	}
	
	@Override
	public EssentiaPull pull(@Nullable Direction side)
	{
		if(isInputFace(side) && heldAspect(side) == null)
			return new EssentiaPull(null, INTAKE_SUCTION); // any usable aspect will do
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
		return side == Direction.UP;
	}
	
	@Override
	public boolean receivesOn(Direction side)
	{
		return isInputFace(side);
	}
	
	@Override
	public boolean connectsOn(Direction side)
	{
		return isInputFace(side) || side == Direction.UP;
	}
	
	@Override
	public int roomFor(Holder<IAspect> aspect, Direction side)
	{
		if(!receivesOn(side))
			return 0;
		
		var a = inA;
		var b = inB;
		int room = 0;
		while((a == null || b == null) && canAccept(aspect, a, b))
		{
			if(a == null)
				a = aspect;
			else
				b = aspect;
			++room;
		}
		
		return room;
	}
	
	@Override
	public CompoundTag writeNBT(CompoundTag nbt, HolderLookup.Provider provider)
	{
		nbt = super.writeNBT(nbt, provider);
		
		AspectUtil.writeAspect(nbt, "InA", inA);
		AspectUtil.writeAspect(nbt, "InB", inB);
		AspectUtil.writeAspect(nbt, "Output", output);
		
		return nbt;
	}
	
	@Override
	public void readNBT(CompoundTag nbt, HolderLookup.Provider provider)
	{
		super.readNBT(nbt, provider);
		
		inA = AspectUtil.readAspect(nbt, "InA", provider);
		inB = AspectUtil.readAspect(nbt, "InB", provider);
		output = AspectUtil.readAspect(nbt, "Output", provider);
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
		q.setVariable("query.facing", LzVarOp.readOnly(() -> getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING).toYRot()));
		q.setVariable("query.spin", LzVarOp.readOnly(() -> spinner.getActualRotation(q.partialTicks)));
		return q;
	}
	
	@Override
	public void setupSystem(AnimationSystem.Builder builder)
	{
		builder.geometry(GeometryTA.ESSENTIA_COMBINER);
		builder.addLayers(AnimationLayer.builder(CommonLayerNames.AMBIENT).initialAnimation(AnimationsTA.ESSENTIA_COMBINER.holder("spinner")));
	}
	
	@Override
	public AnimationSystem getAnimationSystem()
	{
		return animations;
	}
	
	@Override
	public AspectList getAspects()
	{
		AspectList aspects = AspectList.EMPTY;
		if(output != null)
			aspects = aspects.add(output, 1);
		if(inA != null)
			aspects = aspects.add(inA, 1);
		if(inB != null)
			aspects = aspects.add(inB, 1);
//		if(inA != null && inB != null)
//		{
//			var r = getOutput(inA, inB);
//			if(r != null)
//				aspects.add(r, 0);
//		}
		return aspects;
	}
}