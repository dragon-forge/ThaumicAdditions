package dev.zeith.thaumadds.content.item;

import com.google.common.base.MoreObjects;
import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.content.taint.item.EssentiaCrystalFactory;
import com.leclowndu93150.thaumaturge.registry.*;
import dev.zeith.thaumadds.content.container.ContainerCrystalBag;
import dev.zeith.thaumadds.content.tooltip.TooltipAspectGrid;
import dev.zeith.thaumadds.init.ContainerTypesTA;
import dev.zeith.thaumadds.util.AspectSortRule;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

@EventBusSubscriber
public class ItemCrystalBag
		extends Item
{
	// 0 = sorted by name (a -> z)
	// 1 = sorted by amount (999 -> 0)
	// 2 = sorted by name (z -> a)
	// 3 = sorted by amount (0 -> 999)
	public static @NotNull AspectSortRule sortRule = AspectSortRule.BY_NAME_ASC;
	
	public ItemCrystalBag(Properties pProperties)
	{
		super(pProperties.stacksTo(1));
	}
	
	public int insertAspect(@NotNull ItemStack bag, Holder<IAspect> type, int amount, boolean simulate)
	{
		int insert = Math.min(amount, getRoomForAspect(bag, type));
		if(!simulate) setStoredAspects(bag, getStoredAspects(bag).add(type, insert));
		return insert;
	}
	
	public int extractAspect(@NotNull ItemStack bag, Holder<IAspect> type, int amount, boolean simulate)
	{
		var stored = getStoredAspects(bag);
		int take = Math.min(amount, stored.amountOf(type));
		if(!simulate) setStoredAspects(bag, getStoredAspects(bag).reduce(type, take));
		return take;
	}
	
	public int getRoomForAspect(@NotNull ItemStack bag, Holder<IAspect> type)
	{
		return getMaxAspectCapacity(bag) - getStoredAspects(bag).amountOf(type);
	}
	
	public int getMaxAspectCapacity(@NotNull ItemStack bag)
	{
		return Short.MAX_VALUE;
	}
	
	@NotNull
	public AspectList getStoredAspects(@NotNull ItemStack bag)
	{
		if(bag.isEmpty()) return AspectList.EMPTY;
		return MoreObjects.firstNonNull(bag.get(TTDataComponents.ASPECTS), AspectList.EMPTY);
	}
	
	public boolean setStoredAspects(@NotNull ItemStack bag, @NotNull AspectList asp)
	{
		if(bag.isEmpty()) return false;
		bag.set(TTDataComponents.ASPECTS, asp);
		return true;
	}
	
	@Override
	public void onDestroyed(ItemEntity pItemEntity)
	{
		var stack = pItemEntity.getItem();
		AspectList aspects = getStoredAspects(stack);
		if(aspects.isEmpty()) return;
		ItemUtils.onContainerDestroyed(pItemEntity, aspects.entries().stream().map(e -> EssentiaCrystalFactory.of(e.aspect(), e.amount())).toList());
	}
	
	@Override
	public Optional<TooltipComponent> getTooltipImage(ItemStack pStack)
	{
		var aspects = getStoredAspects(pStack);
		return aspects.isEmpty() ? Optional.empty() : Optional.of(new TooltipAspectGrid(sortRule.sort(aspects), 6, 3));
	}
	
	@Override
	public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand)
	{
		var item = pPlayer.getItemInHand(pUsedHand);
		if(pUsedHand != InteractionHand.MAIN_HAND)
			return InteractionResultHolder.pass(item);
		
		if(pPlayer instanceof ServerPlayer sp)
		{
			final int slot = pPlayer.getInventory().selected;
			if(!pPlayer.getInventory().getItem(slot).is(this))
				return InteractionResultHolder.pass(item);
			ContainerTypesTA.CRYSTAL_BAG.open(sp, item.getHoverName(), new OpenedBagInfo(this, slot));
		}
		
		return InteractionResultHolder.sidedSuccess(pPlayer.getItemInHand(pUsedHand), pLevel.isClientSide());
	}
	
	@SubscribeEvent
	public static void pickupItem(ItemEntityPickupEvent.Pre e)
	{
		var picker = e.getPlayer();
		
		if(picker.containerMenu instanceof ContainerCrystalBag) return;
		
		var picked = e.getItemEntity();
		ItemStack stack = picked.getItem();
		
		if(stack.isEmpty() || !stack.is(TTItems.ESSENTIA_CRYSTAL)) return;
		
		AspectInstance instance = stack.get(TTDataComponents.CRYSTAL_ASPECT.get());
		if(instance == null) return;
		
		for(int i = 0; i < 9; ++i)
		{
			ItemStack bagStack = picker.getInventory().getItem(i);
			if(bagStack.isEmpty() || !(bagStack.getItem() instanceof ItemCrystalBag cb)) continue;
			
			int canInsert = cb.getRoomForAspect(bagStack, instance.aspect());
			if(canInsert <= 0) continue;
			
			stack.shrink(cb.insertAspect(bagStack, instance.aspect(), stack.getCount(), false));
			
			if(!stack.isEmpty()) continue;
			
			e.setCanPickup(TriState.FALSE);
			picked.discard();
		}
	}
	
	public record OpenedBagInfo(ItemCrystalBag bag, int inventorySlot)
	{
		public static final StreamCodec<RegistryFriendlyByteBuf, OpenedBagInfo> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.holderRegistry(Registries.ITEM).map(h -> h.value() instanceof ItemCrystalBag c ? c : null, Holder::direct), OpenedBagInfo::bag,
				ByteBufCodecs.INT, OpenedBagInfo::inventorySlot,
				OpenedBagInfo::new
		);
		
		public ItemStack get(Inventory inventory)
		{
			var st = inventory.getItem(inventorySlot);
			if(st.isEmpty() || !st.is(bag)) return ItemStack.EMPTY;
			return st;
		}
	}
}