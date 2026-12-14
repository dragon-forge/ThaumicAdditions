package dev.zeith.thaumadds.content.tile;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.content.taint.item.EssentiaCrystalFactory;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import dev.zeith.thaumadds.api.aspect.AspectUnit;
import dev.zeith.thaumadds.api.tile.ITintedTile;
import dev.zeith.thaumadds.content.item.base.IAspectTypedItem;
import net.minecraft.core.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammerlib.api.io.NBTSerializable;
import org.zeith.hammerlib.tiles.TileSyncable;

public class TileVisHolder
		extends TileSyncable
		implements ITintedTile
{
	@NBTSerializable
	public AspectUnit aspect;
	
	public TileVisHolder(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
	}
	
	@Override
	protected void applyImplicitComponents(@NotNull DataComponentInput pComponentInput)
	{
		super.applyImplicitComponents(pComponentInput);
		aspect = AspectUnit.of(pComponentInput.get(TTDataComponents.CRYSTAL_ASPECT));
	}
	
	public void setAspect(Holder<IAspect> aspect)
	{
		if(aspect == null)
		{
			if(this.aspect != null)
			{
				this.aspect = null;
				sync();
				setChanged();
				requestModelDataUpdate();
			}
			return;
		}
		
		if(this.aspect == null || !this.aspect.is(aspect))
		{
			this.aspect = new AspectUnit(aspect);
			sync();
			setChanged();
			requestModelDataUpdate();
		}
	}
	
	@Override
	public int getTint(int tintLayer)
	{
		if(aspect != null)
		{
			var v = aspect.aspect();
			if(v != null && v.isBound()) return v.value().color();
		}
		return 0xFFFFFFFF;
	}
	
	public ItemStack itemOf(IAspectTypedItem item)
	{
		return aspect != null && aspect.aspect() != null ? item.forAspect(aspect.aspect()) : ItemStack.EMPTY;
	}
	
	public ItemStack essentiaCrystal()
	{
		return aspect != null && aspect.aspect() != null ? EssentiaCrystalFactory.of(aspect.aspect()) : ItemStack.EMPTY;
	}
}