package dev.zeith.thaumadds.util.world;

import it.unimi.dsi.fastutil.longs.*;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.zeith.hammeranims.core.utils.InstanceHelpers;
import org.zeith.hammerlib.api.io.ICompoundSerializable;
import org.zeith.hammerlib.client.utils.VirtualWorld;

public class WorldSnapshot
		extends VirtualWorld
		implements ICompoundSerializable
{
	public Long2ByteMap blockLights = new Long2ByteOpenHashMap();
	public Long2ByteMap skyLights = new Long2ByteOpenHashMap();
	
	{
		skyLights.defaultReturnValue((byte) 15);
		blockLights.defaultReturnValue((byte) 15);
	}
	
	public void capture(LevelReader src, BlockPos pos)
	{
		RegistryAccess registries = src.registryAccess();
		setBlock(pos, src.getBlockState(pos));
		long serial = pos.asLong();
		var te = src.getBlockEntity(pos);
		if(te != null)
		{
			var copy = tiles.get(serial);
			copyTile(te, copy, registries);
		}
		blockLights.put(serial, (byte) src.getBrightness(LightLayer.BLOCK, pos));
		skyLights.put(serial, (byte) src.getBrightness(LightLayer.SKY, pos));
	}
	
	protected void copyTile(BlockEntity src, BlockEntity dst, RegistryAccess registries)
	{
		if(src == null || dst == null) return;
		dst.loadCustomOnly(src.saveCustomOnly(registries), registries);
	}
	
	@Override
	public int getRawBrightness(BlockPos pos, int pAmount)
	{
		long l = pos.asLong();
		int i = this.skyLights.getOrDefault(l, (byte) 0) - pAmount;
		int j = this.blockLights.getOrDefault(l, (byte) 0);
		return Math.max(j, i);
	}
	
	@Override
	public int getBrightness(LightLayer type, BlockPos pos)
	{
		return type == LightLayer.SKY ? this.skyLights.get(pos.asLong()) : this.blockLights.get(pos.asLong());
	}
	
	@Override
	public CompoundTag serializeNBT(HolderLookup.Provider provider)
	{
		var nbt = new CompoundTag();
		BlockPalette palette = new BlockPalette();
		
		var blocksTag = InstanceHelpers.newNBTList();
		
		for(var pos : this)
		{
			var l = pos.asLong();
			var blk = InstanceHelpers.newNBTCompound();
			
			blk.putLong("P", l);
			blk.putInt("I", palette.map(getBlockState(pos)));
			blk.putByte("B", blockLights.get(l));
			blk.putByte("S", skyLights.get(l));
			
			var te = getBlockEntity(pos);
			if(te != null) blk.put("T", te.saveWithoutMetadata(provider));
			
			blocksTag.add(blk);
		}
		
		nbt.put("Blocks", blocksTag);
		nbt.put("Palette", palette.serializeNBT(provider));
		
		return nbt;
	}
	
	@Override
	public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt)
	{
		BlockPalette palette = new BlockPalette();
		palette.deserializeNBT(provider, nbt.getList("Palette", Tag.TAG_COMPOUND));
		
		var blocksTag = nbt.getList("Blocks", Tag.TAG_COMPOUND);
		for(int i = 0, len = blocksTag.size(); i < len; i++)
		{
			var blk = blocksTag.getCompound(i);
			long l = blk.getLong("P");
			var pos = BlockPos.of(l);
			
			setBlock(pos, palette.unmap(blk.getInt("I")));
			blockLights.put(l, blk.getByte("B"));
			skyLights.put(l, blk.getByte("S"));
			
			var te = getBlockEntity(pos);
			if(te != null && blk.contains("T", Tag.TAG_COMPOUND)) te.loadWithComponents(blk.getCompound("T"), provider);
		}
	}
}