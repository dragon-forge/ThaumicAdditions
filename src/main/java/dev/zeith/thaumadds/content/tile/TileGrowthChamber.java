package dev.zeith.thaumadds.content.tile;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.api.essentia.*;
import com.leclowndu93150.thaumaturge.content.aspect.ReadOnlyAspectContainer;
import com.leclowndu93150.thaumaturge.registry.*;
import dev.zeith.thaumadds.content.container.ContainerGrowthChamber;
import dev.zeith.thaumadds.init.BlocksTA;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.core.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.inv.SimpleInventory;
import org.zeith.hammerlib.api.io.NBTSerializable;
import org.zeith.hammerlib.api.tiles.IContainerTile;
import org.zeith.hammerlib.net.properties.*;
import org.zeith.hammerlib.tiles.TileSyncableTickable;
import org.zeith.hammerlib.util.java.DirectStorage;

public class TileGrowthChamber
		extends TileSyncableTickable
		implements IEssentiaConduit, IContainerTile, ReadOnlyAspectContainer
{
	public static final float MAX_AURA_DRAIN = 20.0F;
	private static final int INTAKE_SUCTION = 128;
	public int capacity = 6;
	
	@NBTSerializable("Items")
	public final SimpleInventory growthInventory = new SimpleInventory(2);
	
	@NBTSerializable("Buffer")
	public int buffer;
	
	@NBTSerializable("DrainedVis")
	public float drainedVis;
	
	@Nullable
	public Holder<IAspect> slotAspect;
	
	public final PropertyInt bufferProp = new PropertyInt(DirectStorage.create(i -> buffer = i, () -> buffer));
	public final PropertyFloat drainedVisProp = new PropertyFloat(DirectStorage.create(i -> drainedVis = i, () -> drainedVis));
	
	public TileGrowthChamber(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
		growthInventory.isStackValid = (i, it) -> it.is(BlocksTA.CRYSTAL_BLOCK.asItem());
		dispatcher.registerProperty("progress", bufferProp);
		dispatcher.registerProperty("drainedVis", drainedVisProp);
	}
	
	@Override
	public AbstractContainerMenu openContainer(Player player, int windowId)
	{
		return new ContainerGrowthChamber(windowId, player.getInventory(), this);
	}
	
	@Override
	public void update()
	{
		var input = growthInventory.getItem(0);
		AspectInstance inst;
		if(!input.isEmpty() && input.is(BlocksTA.CRYSTAL_BLOCK.asItem()) && (inst = input.get(TTDataComponents.CRYSTAL_ASPECT)) != null)
		{
			if(slotAspect != null && !AspectUtil.same(slotAspect, inst.aspect()) && buffer > 0)
			{
				AuraHelper.polluteAura(level, worldPosition, buffer, true);
				bufferProp.setInt(0);
				drainedVisProp.setFloat(0.0F);
				setChanged();
			}
			slotAspect = inst.aspect();
		} else
			slotAspect = null;
	}
	
	@Override
	public void serverTick()
	{
		update();
		
		var output = growthInventory.getItem(1);
		if(!output.isEmpty() && output.getCount() >= output.getMaxStackSize())
			return;
		
		if(slotAspect == null)
		{
			if(buffer > 0)
			{
				AuraHelper.polluteAura(level, worldPosition, buffer, true);
				bufferProp.setInt(0);
				setChanged();
			}
			
			if(drainedVis > 0)
			{
				AuraHelper.addVis(level, worldPosition, drainedVis);
				drainedVisProp.setFloat(0.0F);
				setChanged();
			}
			
			return;
		}
		
		pullEssentia();
		
		if(canCraft())
		{
			final float prev = drainedVis;
			drainedVisProp.setFloat(prev + AuraHelper.drainVis(level, worldPosition, Math.min(MAX_AURA_DRAIN / (20.0F * 60), MAX_AURA_DRAIN - prev), false));
			
			if(prev != drainedVis)
				setChanged();
			
			if(drainedVis >= MAX_AURA_DRAIN)
			{
				craft();
				bufferProp.setInt(buffer - 1);
				drainedVisProp.setFloat(0.0F);
				setChanged();
			}
		}
	}
	
	protected void pullEssentia()
	{
		var wanted = slotAspect;
		if(wanted == null || buffer >= capacity)
			return;
		
		for(var face : Direction.values())
		{
			var supplier = EssentiaAccess.conduit(level, worldPosition.relative(face), face.getOpposite());
			
			if(supplier != null && supplier.releasesOn(face.getOpposite()))
			{
				var held = supplier.heldAspect(face.getOpposite());
				if(AspectUtil.same(held, wanted))
				{
					int taken = supplier.extract(wanted, capacity - buffer, face.getOpposite(), false);
					if(taken > 0)
					{
						bufferProp.setInt(buffer + taken);
						setChanged();
					}
				}
			}
		}
	}
	
	public boolean canCraft()
	{
		var output = growthInventory.getItem(1);
		if(!output.isEmpty() && output.getCount() >= output.getMaxStackSize())
			return false;
		
		var input = growthInventory.getItem(0);
		return !input.isEmpty() && input.is(BlocksTA.CRYSTAL_BLOCK.asItem()) && slotAspect != null && buffer > 0;
	}
	
	public void craft()
	{
		var output = growthInventory.getItem(1);
		if(output.isEmpty())
		{
			var is = new ItemStack(TTItems.ESSENTIA_CRYSTAL.get());
			is.set(TTDataComponents.CRYSTAL_ASPECT.get(), new AspectInstance(slotAspect, 1));
			growthInventory.setItem(1, is);
		} else if(output.is(TTItems.ESSENTIA_CRYSTAL) && output.getCount() < output.getMaxStackSize())
		{
			output.grow(1);
		}
	}
	
	public void dropContents(Level lvl)
	{
		for(int i = 0, len = growthInventory.getContainerSize(); i < len; ++i)
		{
			var stack = growthInventory.getItem(i);
			if(!stack.isEmpty())
				Block.popResource(lvl, worldPosition, stack.copy());
			growthInventory.setItem(i, ItemStack.EMPTY);
		}
		
		if(buffer > 0)
			AuraHelper.polluteAura(lvl, worldPosition, buffer, true);
	}
	
	@Override
	public int insert(Holder<IAspect> aspect, int amount, Direction side, boolean simulate)
	{
		if(AspectUtil.same(aspect, slotAspect))
		{
			int accepted = Math.min(amount, this.capacity - this.buffer);
			if(!simulate && accepted > 0)
			{
				bufferProp.setInt(buffer + accepted);
				setChanged();
			}
			return Math.max(accepted, 0);
		}
		return 0;
	}
	
	@Override
	public int extract(Holder<IAspect> aspect, int amount, Direction side, boolean simulate)
	{
		return 0;
	}
	
	@Override
	public @Nullable Holder<IAspect> heldAspect(@Nullable Direction side)
	{
		return slotAspect;
	}
	
	@Override
	public int heldAmount(@Nullable Direction side)
	{
		return buffer;
	}
	
	@Override
	public EssentiaPull pull(@Nullable Direction side)
	{
		if(wantsEssentia() && slotAspect != null)
			return new EssentiaPull(slotAspect, INTAKE_SUCTION);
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
		return true;
	}
	
	@Override
	public boolean connectsOn(Direction side)
	{
		return true;
	}
	
	@Override
	public int roomFor(Holder<IAspect> aspect, Direction side)
	{
		if(slotAspect != null && AspectUtil.same(aspect, aspect))
			return Math.max(capacity - buffer, 0);
		return 0;
	}
	
	public boolean wantsEssentia()
	{
		var output = growthInventory.getItem(1);
		if(!output.isEmpty() && output.getCount() >= output.getMaxStackSize())
			return false;
		
		var input = growthInventory.getItem(0);
		return !input.isEmpty() && input.is(BlocksTA.CRYSTAL_BLOCK.asItem()) && buffer < capacity;
	}
	
	@Override
	public AspectList getAspects()
	{
		AspectList al = AspectList.EMPTY;
		if(slotAspect != null && buffer > 0)
			al.add(slotAspect, buffer);
		return al;
	}
}