package dev.zeith.thaumadds.content.tile;

import com.leclowndu93150.thaumaturge.content.effect.Effects;
import com.leclowndu93150.thaumaturge.registry.*;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.content.container.ContainerDarknessGenerator;
import dev.zeith.thaumadds.util.world.PosCursor;
import lombok.Getter;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import org.zeith.hammerlib.api.inv.SimpleInventory;
import org.zeith.hammerlib.api.io.NBTSerializable;
import org.zeith.hammerlib.api.tiles.IContainerTile;
import org.zeith.hammerlib.tiles.TileSyncableTickable;

public class TileDarknessGenerator
		extends TileSyncableTickable
		implements IContainerTile
{
	public static final int MAX_PROGRESS = 2048;
	
	@NBTSerializable("Items")
	public final SimpleInventory inventory = new SimpleInventory(2);
	
	@NBTSerializable("Obelisk")
	public BlockPos obeliskLocation;
	
	@NBTSerializable("Progress")
	protected @Getter int progress;
	
	protected @Getter int light;
	protected @Getter int moonPhase;
	
	protected PosCursor obeliskSearcher = new PosCursor();
	
	public TileDarknessGenerator(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
		inventory.isStackValid = (i, stack) -> i == 0 && stack.is(Tags.Items.SEEDS);
		obeliskSearcher.setAxes(Direction.Axis.Y, Direction.Axis.X);
	}
	
	@Override
	public void clientTick()
	{
	}
	
	@Override
	public void serverTick()
	{
		if(!atTickRate(10)) return;
		
		moonPhase = level.getMoonPhase();
		light = Math.max(
				level.getBrightness(LightLayer.SKY, worldPosition),
				level.getBrightness(LightLayer.BLOCK, worldPosition)
		);
		
		if(light < 3 && findObelisk() && hasSeed() && canOutput())
		{
			int add = 15 - Math.round(level.getMoonBrightness() * 12.0F);
			
			if(progress < MAX_PROGRESS)
			{
				progress = Math.clamp(progress + add, 0, MAX_PROGRESS);
				if(level instanceof ServerLevel sl && sl.getRandomSequence(InfoTA.id("darkness_generator")).nextInt(10) == 0)
				{
					var zapSrc = pickObeliskZapSrc();
					if(zapSrc != null)
						Effects.voidStream(sl, zapSrc)
						       .to(Vec3.atLowerCornerWithOffset(worldPosition, 0.5, 0.75, 0.5))
						       .seed(sl.random.nextInt(8))
						       .send();
				}
				setChanged();
			}
			
			if(progress >= MAX_PROGRESS)
			{
				inventory.getItem(0).shrink(1);
				progress = 0;
				
				var it = inventory.getItem(1);
				if(it.isEmpty())
					inventory.setItem(1, TTItems.VOID_SEED.toStack());
				else if(it.is(TTItems.VOID_SEED) && it.getCount() < it.getMaxStackSize())
					inventory.setItem(1, TTItems.VOID_SEED.toStack(it.getCount() + 1));
				
				setChanged();
			}
			
			level.setBlockAndUpdate(worldPosition, getBlockState().setValue(BlockStateProperties.ENABLED, true));
		} else
		{
			if(!hasSeed())
			{
				if(progress > 0)
				{
					progress = Math.clamp(progress - 25, 0, MAX_PROGRESS);
					setChanged();
				}
			}
			level.setBlockAndUpdate(worldPosition, getBlockState().setValue(BlockStateProperties.ENABLED, false));
		}
	}
	
	protected Vec3 pickObeliskZapSrc()
	{
		var loc = this.obeliskLocation;
		if(loc == null || level == null) return null;
		BlockPos floor = loc;
		BlockPos ceil = loc;
		while(isObelisk(level, floor.below())) floor = floor.below();
		while(isObelisk(level, ceil.above())) ceil = ceil.above();
		var rng = level.random;
		return new Vec3(
				loc.getX() + rng.nextDouble(),
				floor.getY() + (ceil.getY() + 1 - floor.getY()) * rng.nextDouble(),
				loc.getZ() + rng.nextDouble()

//				loc.getX() + 0.5,
//				(ceil.getY() + 1 + floor.getY()) / 2.0,
//				loc.getZ() + 0.5
		);
	}
	
	@Override
	public AbstractContainerMenu openContainer(Player player, int windowId)
	{
		return new ContainerDarknessGenerator(windowId, player.getInventory(), this);
	}
	
	protected boolean hasSeed()
	{
		var it = inventory.getItem(0);
		return !it.isEmpty() && it.is(Tags.Items.SEEDS);
	}
	
	protected boolean canOutput()
	{
		var it = inventory.getItem(1);
		return it.isEmpty() || (it.is(TTItems.VOID_SEED) && it.getCount() < it.getMaxStackSize());
	}
	
	protected boolean findObelisk()
	{
		if(obeliskLocation != null)
		{
			if(!level.isLoaded(obeliskLocation))
				return true;
			if(isObelisk(level, obeliskLocation))
				return true;
		}
		
		obeliskSearcher.setRange(worldPosition.offset(-6, -3, -6), worldPosition.offset(6, 6, 6));
		
		for(int i = 0; i < 12; i++)
		{
			var p = obeliskSearcher.next();
			if(!level.isLoaded(p)) continue;
			if(isObelisk(level, p))
			{
				obeliskLocation = p.immutable();
				setChanged();
				return true;
			}
		}
		
		return false;
	}
	
	protected static boolean isObelisk(Level level, BlockPos pos)
	{
		return level.getBlockState(pos).is(TTBlocks.ELDRITCH_OBELISK);
	}
	
	public void dropContents(Level level)
	{
		for(int i = 0, len = inventory.getContainerSize(); i < len; ++i)
		{
			var stack = inventory.getItem(i);
			
			if(!stack.isEmpty())
				Block.popResource(level, worldPosition, stack.copy());
			
			inventory.setItem(i, ItemStack.EMPTY);
		}
		
		setChanged();
	}
}