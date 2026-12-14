package dev.zeith.thaumadds.content.tile;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaList;
import com.leclowndu93150.thaumaturge.serialization.TTNbt;
import dev.zeith.thaumadds.api.tile.ITintedTile;
import dev.zeith.thaumadds.init.DataComponentsTA;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammerlib.tiles.TileSyncable;

public class TileArcaneCake
		extends TileSyncable
		implements ITintedTile
{
	@NotNull
	private AspectList salt = AspectList.EMPTY;
	
	public TileArcaneCake(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
	}
	
	public @NotNull AspectList getSalt()
	{
		return salt;
	}
	
	public void setSalt(@NotNull AspectList salt)
	{
		this.salt = salt;
		setChanged();
	}
	
	@Override
	protected void applyImplicitComponents(@NotNull DataComponentInput pComponentInput)
	{
		super.applyImplicitComponents(pComponentInput);
		salt = pComponentInput.getOrDefault(DataComponentsTA.VIS_SALT, EssentiaList.EMPTY).contents();
	}
	
	@Override
	public CompoundTag writeNBT(CompoundTag nbt, HolderLookup.Provider provider)
	{
		nbt = super.writeNBT(nbt, provider);
		TTNbt.storeNullable(nbt, "Salt", AspectList.CODEC, provider, salt);
		return nbt;
	}
	
	@Override
	public void readNBT(CompoundTag nbt, HolderLookup.Provider provider)
	{
		super.readNBT(nbt, provider);
		salt = TTNbt.read(nbt, "Salt", AspectList.CODEC, provider).orElse(AspectList.EMPTY);
	}
	
	@Override
	public int getTint(int tintLayer)
	{
		return tintLayer == 1 ? salt.isEmpty() ? 0xFFFF5555 : AspectUtil.getColor(salt) : 0xFFFFFFFF;
	}
}