package dev.zeith.thaumadds.content.tile;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import com.leclowndu93150.thaumaturge.serialization.TTNbt;
import dev.zeith.thaumadds.content.container.ContainerAuraDisperser;
import dev.zeith.thaumadds.init.*;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.core.*;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammerlib.api.inv.SimpleInventory;
import org.zeith.hammerlib.api.io.NBTSerializable;
import org.zeith.hammerlib.api.tiles.IContainerTile;
import org.zeith.hammerlib.net.properties.PropertyInt;
import org.zeith.hammerlib.tiles.TileSyncableTickable;
import org.zeith.hammerlib.util.java.DirectStorage;

public class TileAuraDisperser
		extends TileSyncableTickable
		implements IContainerTile
{
	public static final int USES_PER_SALT = 20;
	public static final int USE_INTERVAL = 20;
	
	public static final int AURA_PARTICLES_PER_TICK = 96;
	
	@NBTSerializable("Items")
	public final SimpleInventory inventory = new SimpleInventory(9);
	
	public AspectList aspects = AspectList.EMPTY;
	
	@NBTSerializable("Uses")
	public int uses;
	
	@NBTSerializable("Cooldown")
	public int cooldown;
	
	public int aspectColor = 0xFFFFFFFF;
	
	public final PropertyInt colorProp = new PropertyInt(DirectStorage.create(v -> aspectColor = v, () -> aspectColor));
	
	public TileAuraDisperser(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
		inventory.isStackValid = (i, it) -> it.is(ItemsTA.VIS_SALT);
		dispatcher.registerProperty("aspectColor", colorProp);
	}
	
	@Override
	public AbstractContainerMenu openContainer(Player player, int windowId)
	{
		return new ContainerAuraDisperser(windowId, player.getInventory(), this);
	}
	
	@Override
	public void serverTick()
	{
		var sel = select();
		
		if((uses <= 0 || aspects.isEmpty()) && !sel.isEmpty())
		{
			var ec = sel.get(TTDataComponents.ESSENTIA_CONTENTS.get());
			
			if(ec != null && !ec.isEmpty())
			{
				setAspects(ec.contents());
				sel.shrink(1);
				uses = USES_PER_SALT;
				setChanged();
			}
		}
		
		if(!aspects.isEmpty() && level.getBestNeighborSignal(worldPosition) == 0)
			applyAura();
	}
	
	public void applyAura()
	{
		if(uses <= 0 || ++cooldown < USE_INTERVAL)
			return;
		
		var face = getBlockState().getValue(BlockStateProperties.FACING);
		AABB area = new AABB(worldPosition)
				.move(face.getStepX() * 5, face.getStepY() * 4, face.getStepZ() * 5)
				.deflate(-4, -3, -4);
		
		boolean did = false;
		for(LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, area))
			did = AspectUtil.applyAspectEffects(e, ItemStack.EMPTY, aspects) > 0 || did;
		
		if(did)
		{
			cooldown = 0;
			--uses;
			
			double cx = (area.minX + area.maxX) / 2, cy = (area.minY + area.maxY) / 2, cz = (area.minZ + area.maxZ) / 2;
			
			if(level instanceof ServerLevel sl)
				sl.sendParticles(
						ColorParticleOption.create(ParticlesTA.AURA_DISPERSER, aspectColor),
						cx, cy, cz,
						AURA_PARTICLES_PER_TICK,
						(area.maxX - area.minX) / 2, (area.maxY - area.minY) / 2, (area.maxZ - area.minZ) / 2,
						0
				);
			
			if(uses == 0)
				setAspects(AspectList.EMPTY);
			
			setChanged();
		}
	}
	
	public void setAspects(AspectList aspects)
	{
		this.aspects = aspects;
		this.colorProp.setInt(aspects.isEmpty() ? 0xFFFFFFFF : AspectUtil.getColor(aspects));
		setChanged();
	}
	
	public @NotNull ItemStack select()
	{
		for(int i = 0, len = inventory.getContainerSize(); i < len; ++i)
		{
			var stack = inventory.getItem(i);
			
			if(!stack.isEmpty() && stack.is(ItemsTA.VIS_SALT))
				return stack;
		}
		
		return ItemStack.EMPTY;
	}
	
	public void dropContents(Level lvl)
	{
		for(int i = 0, len = inventory.getContainerSize(); i < len; ++i)
		{
			var stack = inventory.getItem(i);
			
			if(!stack.isEmpty())
				Block.popResource(lvl, worldPosition, stack.copy());
			
			inventory.setItem(i, ItemStack.EMPTY);
		}
	}
	
	@Override
	public CompoundTag writeNBT(CompoundTag nbt, HolderLookup.Provider provider)
	{
		nbt = super.writeNBT(nbt, provider);
		TTNbt.storeNullable(nbt, "Aspects", AspectList.CODEC, provider, aspects.isEmpty() ? null : aspects);
		return nbt;
	}
	
	@Override
	public void readNBT(CompoundTag nbt, HolderLookup.Provider provider)
	{
		super.readNBT(nbt, provider);
		setAspects(TTNbt.read(nbt, "Aspects", AspectList.CODEC, provider).orElse(AspectList.EMPTY));
	}
}