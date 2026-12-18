package dev.zeith.thaumadds.content.tile;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.content.aspect.ReadOnlyAspectContainer;
import com.leclowndu93150.thaumaturge.content.infusion.EssentiaSources;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import com.leclowndu93150.thaumaturge.serialization.TTNbt;
import com.mojang.serialization.Codec;
import dev.zeith.thaumadds.content.container.ContainerShadowEnchanter;
import dev.zeith.thaumadds.content.data.ShadowEnchantmentInfo;
import dev.zeith.thaumadds.init.DataMapsTA;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.RegistryFixedCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammeranims.api.animation.interp.*;
import org.zeith.hammerlib.api.inv.SimpleInventory;
import org.zeith.hammerlib.api.io.NBTSerializable;
import org.zeith.hammerlib.api.tiles.IContainerTile;
import org.zeith.hammerlib.net.properties.*;
import org.zeith.hammerlib.tiles.TileSyncableTickable;
import org.zeith.hammerlib.util.java.DirectStorage;

import java.util.*;

public class TileShadowEnchanter
		extends TileSyncableTickable
		implements IContainerTile, ReadOnlyAspectContainer
{
	@NBTSerializable("Items")
	public final SimpleInventory inventory = new SimpleInventory(2);
	
	private static final Codec<Map<Holder<Enchantment>, Integer>> ENCHANTMENTS_CODEC = ExtraCodecs.strictUnboundedMap(RegistryFixedCodec.create(Registries.ENCHANTMENT), Codec.INT);
	
	public final Map<Holder<Enchantment>, Integer> enchants = new LinkedHashMap<>();
	
	@NBTSerializable("Infusing")
	public boolean infusing;
	
	@NBTSerializable("Pending")
	protected AspectList _pending = AspectList.EMPTY;
	
	@NBTSerializable("CraftTimer")
	public int craftTimer;
	
	public final PropertyBase<AspectList> pending = new PropertyBaseCodec<>(AspectUtil.ASPECT_LIST_CODEC_SERIALIZER, DirectStorage.create(n -> _pending = n, () -> _pending));
	private final EssentiaSources essentiaSources;
	
	public TileShadowEnchanter(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
		dispatcher.registerProperty("pending", pending);
		essentiaSources = new EssentiaSources(worldPosition).drainEffectTarget(Vec3.atLowerCornerWithOffset(pos, 0.5, 1.0, 0.5));
		inventory.isStackValid = (slot, stack) -> slot == 0
				&& !stack.isEmpty()
				&& EnchantmentHelper.canStoreEnchantments(stack)
				&& !EnchantmentHelper.hasAnyEnchantments(stack)
				&& !applicableEnchantments(stack, null).isEmpty();
	}
	
	public List<Holder<Enchantment>> shadowEnchantments()
	{
		if(level == null) return List.of();
		return level.registryAccess()
		            .lookupOrThrow(Registries.ENCHANTMENT)
		            .listElements()
		            .filter(holder -> holder.getData(DataMapsTA.SHADOW_ENCHANTMENTS) != null)
		            .map(h -> (Holder<Enchantment>) h)
		            .toList();
	}
	
	public boolean isApplicable(ItemStack stack, Holder<Enchantment> enchantment)
	{
		if(level == null || infusing) return false;
		if(stack.isEmpty() || !EnchantmentHelper.canStoreEnchantments(stack) || !stack.isPrimaryItemFor(enchantment))
			return false;
		if(!stack.isDamageableItem() && (enchantment.is(Enchantments.MENDING) || enchantment.is(Enchantments.UNBREAKING)))
			return false;
		for(Holder<Enchantment> other : enchants.keySet())
			if(!other.equals(enchantment) && !Enchantment.areCompatible(other, enchantment))
				return false;
		return true;
	}
	
	public boolean isApplicableBy(ItemStack stack, Holder<Enchantment> enchantment, Player player)
	{
		if(!isApplicable(stack, enchantment)) return false;
		ShadowEnchantmentInfo info = enchantment.getData(DataMapsTA.SHADOW_ENCHANTMENTS);
		return info != null && (player == null || info.canBeAppliedBy(getQueryFor(player), player));
	}
	
	@NotNull
	public Query getQueryFor(Player player)
	{
		QueryEntity qe = new QueryEntity(player);
		return qe;
	}
	
	public AspectList calculateAspects(Player player)
	{
		AspectList cost = AspectList.EMPTY;
		for(var entry : enchants.entrySet())
		{
			var info = entry.getKey().getData(DataMapsTA.SHADOW_ENCHANTMENTS);
			if(info == null) return AspectList.EMPTY;
			cost = cost.add(info.getAspects(getQueryFor(player), entry.getValue()));
		}
		return cost;
	}
	
	public void setLevel(Holder<Enchantment> enchantment, int delta, Player player)
	{
		if(!isApplicableBy(inventory.getItem(0), enchantment, player)) return;
		int old = enchants.getOrDefault(enchantment, 0);
		if(old == 0 && delta < 0) return;
		Enchantment ench = enchantment.value();
		int min = ench.getMinLevel();
		int max = ench.getMaxLevel();
		int next = Math.clamp(old == 0 ? min : old + delta, min, max);
		if(delta < 0 && old == min) enchants.remove(enchantment);
		else enchants.put(enchantment, next);
		setChanged();
		sync();
	}
	
	public void startCraft(Player player)
	{
		if(level == null || level.isClientSide || infusing || enchants.isEmpty() || !inventory.getItem(1).isEmpty()) return;
		AspectList cost = calculateAspects(player);
		if(cost.isEmpty()) return;
		pending.set(cost);
		infusing = true;
		craftTimer = 0;
		setChanged();
		sync();
		level.playSound(null, worldPosition, TTSounds.CRAFTSTART.get(), SoundSource.BLOCKS, 0.5F, 1.0F);
	}
	
	@Override
	public void serverTick()
	{
		var item0 = inventory.getItem(0);
		
		if(!infusing && item0.isEmpty())
		{
			boolean changed = false;
			if(!enchants.isEmpty())
			{
				enchants.clear();
				changed = true;
			}
			if(pending != null && !_pending.isEmpty())
			{
				pending.set(AspectList.EMPTY);
				changed = true;
			}
			if(changed)
			{
				setChanged();
				sync();
			}
		}
		
		if(!infusing || level == null || !(level instanceof ServerLevel server)) return;
		
		if(item0.isEmpty() || !inventory.getItem(1).isEmpty())
		{
			infusing = false;
			pending.set(AspectList.EMPTY);
			enchants.clear();
			craftTimer = 0;
			level.playSound(null, worldPosition, TTSounds.CRAFTFAIL.get(), SoundSource.BLOCKS, 1.0F, 0.6F);
			setChanged();
			sync();
			return;
		}
		
		if(_pending.isEmpty())
		{
			ItemStack output = item0.split(1);
			ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(output));
			enchants.forEach(enchantments::set);
			EnchantmentHelper.setEnchantments(output, enchantments.toImmutable());
			inventory.setItem(1, output);
			enchants.clear();
			infusing = false;
			craftTimer = 0;
			level.playSound(null, worldPosition, TTSounds.WAND.get(), SoundSource.BLOCKS, 0.5F, 1.0F);
			setChanged();
			sync();
			return;
		}
		
		++craftTimer;
		if(craftTimer % 6 != 0) return;
		
		AspectInstance aspect = _pending.entries().getFirst();
		if(essentiaSources.drain(server, aspect.aspect(), 0))
		{
			pending.set(_pending.remove(aspect.aspect(), 1));
			setChanged();
			sync();
		}
	}
	
	@Override
	public CompoundTag writeNBT(CompoundTag nbt, HolderLookup.Provider provider)
	{
		nbt = super.writeNBT(nbt, provider);
		TTNbt.store(nbt, "Enchantments", ENCHANTMENTS_CODEC, provider, enchants);
		return nbt;
	}
	
	@Override
	public void readNBT(CompoundTag nbt, HolderLookup.Provider provider)
	{
		super.readNBT(nbt, provider);
		enchants.clear();
		enchants.putAll(TTNbt.read(nbt, "Enchantments", ENCHANTMENTS_CODEC, provider).orElse(Map.of()));
	}
	
	public void dropContents()
	{
		if(level == null) return;
		for(int i = 0; i < inventory.getContainerSize(); i++)
		{
			ItemStack stack = inventory.getItem(i);
			if(!stack.isEmpty()) Block.popResource(level, worldPosition, stack.copy());
			inventory.setItem(i, ItemStack.EMPTY);
		}
	}
	
	@Override
	public AbstractContainerMenu openContainer(Player player, int windowId)
	{
		return new ContainerShadowEnchanter(windowId, player.getInventory(), this);
	}
	
	public List<Holder<Enchantment>> applicableEnchantments(Player player)
	{
		return applicableEnchantments(inventory.getItem(0), player);
	}
	
	public List<Holder<Enchantment>> applicableEnchantments(ItemStack stack, Player player)
	{
		return shadowEnchantments().stream().filter(enchantment -> isApplicableBy(stack, enchantment, player)).toList();
	}
	
	@Override
	public AspectList getAspects()
	{
		return _pending;
	}
}