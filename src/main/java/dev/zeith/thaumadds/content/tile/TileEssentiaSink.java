package dev.zeith.thaumadds.content.tile;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.api.essentia.*;
import com.leclowndu93150.thaumaturge.content.aspect.ReadOnlyAspectContainer;
import dev.zeith.thaumadds.api.item.IAspectChargableItem;
import dev.zeith.thaumadds.util.AspectUtil;
import lombok.Getter;
import net.minecraft.core.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.io.NBTSerializable;
import org.zeith.hammerlib.tiles.TileSyncableTickable;

import static dev.zeith.thaumadds.content.block.BlockCrystalLamp.ALT;

@Getter
public class TileEssentiaSink
		extends TileSyncableTickable
		implements IEssentiaConduit, ReadOnlyAspectContainer
{
	private static final int SUCTION = 120;
	
	@NBTSerializable
	private ItemStack item = ItemStack.EMPTY;
	
	public TileEssentiaSink(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
	}
	
	public boolean setItem(ItemStack stack)
	{
		if(!item.isEmpty() || stack.isEmpty() || !(stack.getItem() instanceof IAspectChargableItem)) return false;
		item = stack.copyWithCount(1);
		setChanged();
		sync();
		return true;
	}
	
	public ItemStack removeItem()
	{
		ItemStack removed = item;
		item = ItemStack.EMPTY;
		setChanged();
		sync();
		return removed;
	}
	
	@Override
	public void serverTick()
	{
		if(level == null || !getBlockState().hasProperty(BlockStateProperties.HORIZONTAL_FACING)) return;
		if(getBlockState().getValue(ALT)) return;
		if(!(item.getItem() instanceof IAspectChargableItem it)) return;
		
		Holder<IAspect> wanted = it.getCurrentRequest(item, level.registryAccess());
		if(wanted == null) return;
		
		Direction face = getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING).getCounterClockWise();
		Direction remoteFace = face.getOpposite();
		var source = EssentiaAccess.conduit(level, worldPosition.relative(face), remoteFace);
		if(source == null || !source.releasesOn(remoteFace)) return;
		
		Holder<IAspect> available = source.heldAspect(remoteFace);
		if(!AspectUtil.same(available, wanted) || source.heldAmount(remoteFace) <= 0 || !it.canAcceptAspect(item, available, level.registryAccess())) return;
		
		if(source.extract(available, 1, remoteFace, true) == 1 && it.acceptAspect(item, available, 1, level.registryAccess()) == 1)
		{
			source.extract(available, 1, remoteFace, false);
			setChanged();
			sync();
		}
	}
	
	private boolean intake(Direction side)
	{
		return side != null
				&& !getBlockState().getValue(ALT)
				&& getBlockState().hasProperty(BlockStateProperties.HORIZONTAL_FACING)
				&& side == getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING).getCounterClockWise();
	}
	
	@Override
	public int insert(Holder<IAspect> aspect, int amount, Direction side, boolean simulate)
	{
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
		return null;
	}
	
	@Override
	public int heldAmount(@Nullable Direction side)
	{
		return 0;
	}
	
	@Override
	public EssentiaPull pull(@Nullable Direction side)
	{
		if(!(intake(side) && item.getItem() instanceof IAspectChargableItem)) return EssentiaPull.NONE;
		var request = ((IAspectChargableItem) item.getItem()).getCurrentRequest(item, registryAccess());
		return request == null ? EssentiaPull.NONE : EssentiaPull.of(request, SUCTION);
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
		return intake(side);
	}
	
	@Override
	public boolean connectsOn(Direction side)
	{
		return intake(side);
	}
	
	@Override
	public int roomFor(Holder<IAspect> aspect, Direction side)
	{
		return 0;
	}
	
	@Override
	public AspectList getAspects()
	{
		return item.getItem() instanceof IAspectChargableItem charged ? charged.getHeldAspects(item, registryAccess()) : AspectList.EMPTY;
	}
	
	public void dropContents(Level level)
	{
		if(!item.isEmpty())
		{
			ItemEntity entity = new ItemEntity(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, removeItem());
			level.addFreshEntity(entity);
		}
	}
}