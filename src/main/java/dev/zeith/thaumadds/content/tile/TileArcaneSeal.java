package dev.zeith.thaumadds.content.tile;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.tile.ITintedTile;
import dev.zeith.thaumadds.api.utils.FixedSizeList;
import dev.zeith.thaumadds.content.block.BlockArcaneSeal;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.core.*;
import net.minecraft.core.component.*;
import net.minecraft.nbt.*;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.tiles.TileSyncableTickable;

import java.util.*;

public class TileArcaneSeal
		extends TileSyncableTickable
		implements ITintedTile, ISealEntity
{
	protected final List<Holder<IAspect>> symbols = new FixedSizeList<>(maxSymbols());
	protected OptionalInt dye = OptionalInt.empty();
	
	public TileArcaneSeal(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
	}
	
	@Override
	public void update()
	{
	
	}
	
	@Override
	public CompoundTag writeNBT(CompoundTag nbt, HolderLookup.Provider provider)
	{
		nbt = super.writeNBT(nbt, provider);
		for(int i = 0; i < symbols.size(); i++) AspectUtil.writeAspect(nbt, "Sym_" + i, symbols.get(i));
		if(dye.isPresent()) nbt.putInt("Dye", dye.getAsInt());
		return nbt;
	}
	
	@Override
	public void readNBT(CompoundTag nbt, HolderLookup.Provider provider)
	{
		for(int i = 0; i < symbols.size(); i++)
			symbols.set(i, AspectUtil.readAspect(nbt, "Sym_" + i, provider));
		this.dye = nbt.contains("Dye", Tag.TAG_INT) ? OptionalInt.of(nbt.getInt("Dye")) : OptionalInt.empty();
		super.readNBT(nbt, provider);
	}
	
	@Override
	protected void applyImplicitComponents(DataComponentInput pComponentInput)
	{
		super.applyImplicitComponents(pComponentInput);
		var dye = pComponentInput.get(DataComponents.DYED_COLOR);
		if(dye != null) this.dye = OptionalInt.of(dye.rgb());
		else this.dye = OptionalInt.empty();
	}
	
	@Override
	protected void collectImplicitComponents(DataComponentMap.Builder pComponents)
	{
		super.collectImplicitComponents(pComponents);
		if(this.dye.isPresent())
			pComponents.set(DataComponents.DYED_COLOR, new DyedItemColor(this.dye.getAsInt(), true));
	}
	
	@Override
	public int getTint(int tintLayer)
	{
		return tintLayer == 1 ? FastColor.ARGB32.opaque(dye.orElse(BlockArcaneSeal.DEFAULT_DYE_COLOR)) : 0xFFFFFFFF;
	}
	
	@Override
	public Level getSealLevel()
	{
		return level;
	}
	
	@Override
	public BlockPos getSealPos()
	{
		return worldPosition;
	}
	
	@Override
	public Direction getSealDirection()
	{
		return getBlockState().getValue(BlockStateProperties.FACING);
	}
	
	@Override
	public int maxSymbols()
	{
		return 3;
	}
	
	@Override
	public Optional<Holder<IAspect>> getSymbol(int index)
	{
		return index >= 0 && index < symbols.size() ? Optional.ofNullable(symbols.get(index)) : Optional.empty();
	}
	
	@Override
	public Optional<Holder<IAspect>> setSymbol(int index, @Nullable Holder<IAspect> symbol)
	{
		if(index < 0 || index >= symbols.size())
			return Optional.empty();
		var prev = getSymbol(index);
		if(Objects.equals(prev.orElse(null), symbol)) return prev;
		symbols.set(index, symbol);
		setChanged();
		sync();
		return prev;
	}
}