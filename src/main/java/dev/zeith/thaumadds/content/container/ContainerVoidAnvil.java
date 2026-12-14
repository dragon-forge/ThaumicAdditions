package dev.zeith.thaumadds.content.container;

import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import dev.zeith.thaumadds.content.block.BlockVoidAnvil;
import dev.zeith.thaumadds.init.ContainerTypesTA;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.CommonHooks;

public class ContainerVoidAnvil
		extends AnvilMenu
{
	public ContainerVoidAnvil(int containerId, Inventory playerInventory, BlockPos pos)
	{
		super(containerId, playerInventory, playerInventory.player.level().isClientSide() ? ContainerLevelAccess.NULL : ContainerLevelAccess.create(playerInventory.player.level(), pos));
	}
	
	@Override
	protected void onTake(Player pPlayer, ItemStack pStack)
	{
		if(!pPlayer.getAbilities().instabuild)
		{
			pPlayer.giveExperienceLevels(-cost.get());
		}
		
		float breakChance = CommonHooks.onAnvilRepair(pPlayer, pStack, inputSlots.getItem(0), inputSlots.getItem(1));
		
		inputSlots.setItem(0, ItemStack.EMPTY);
		if(repairItemCountCost > 0)
		{
			ItemStack itemstack = inputSlots.getItem(1);
			if(!itemstack.isEmpty() && itemstack.getCount() > repairItemCountCost)
			{
				itemstack.shrink(repairItemCountCost);
				inputSlots.setItem(1, itemstack);
			} else
			{
				inputSlots.setItem(1, ItemStack.EMPTY);
			}
		} else
		{
			inputSlots.setItem(1, ItemStack.EMPTY);
		}
		
		cost.set(0);
		
		access.execute((world, pos) ->
		{
			if(!pPlayer.getAbilities().instabuild && pPlayer.getRandom().nextFloat() < breakChance * 1.5F)
				AuraHelper.polluteAura(world, pos, 1.0F, true);
			world.levelEvent(LevelEvent.SOUND_ANVIL_USED, pos, 0);
		});
	}
	
	@Override
	public void createResult()
	{
		ItemStack left = inputSlots.getItem(0);
		
		cost.set(1);
		
		int i = 0;
		long j = 0L;
		int k = 0;
		
		if(!left.isEmpty())
		{
			// don't fire the event if the left input slot is empty, because anvil shouldn't have recipes with an empty left slot
			if(!net.neoforged.neoforge.common.CommonHooks.onAnvilChange(this, left, inputSlots.getItem(1), resultSlots, itemName, j, player))
				return;  // event is canceled or overrides the output item
		}
		
		if(!left.isEmpty() && EnchantmentHelper.canStoreEnchantments(left))
		{
			ItemStack leftCopy = left.copy();
			ItemStack right = inputSlots.getItem(1);
			
			ItemEnchantments.Mutable enchList = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(leftCopy));
			
			j += (long) left.getOrDefault(DataComponents.REPAIR_COST, 0) + (long) right.getOrDefault(DataComponents.REPAIR_COST, 0);
			repairItemCountCost = 0;
			boolean hasStoredEnch = false;
			if(!right.isEmpty())
			{
				hasStoredEnch = right.has(DataComponents.STORED_ENCHANTMENTS);
				if(leftCopy.isDamageableItem() && leftCopy.getItem().isValidRepairItem(left, right))
				{
					int l2 = Math.min(leftCopy.getDamageValue(), leftCopy.getMaxDamage() / 4);
					if(l2 <= 0)
					{
						resultSlots.setItem(0, ItemStack.EMPTY);
						cost.set(0);
						return;
					}
					
					int j3;
					for(j3 = 0; l2 > 0 && j3 < right.getCount(); j3++)
					{
						int k3 = leftCopy.getDamageValue() - l2;
						leftCopy.setDamageValue(k3);
						i++;
						l2 = Math.min(leftCopy.getDamageValue(), leftCopy.getMaxDamage() / 4);
					}
					
					repairItemCountCost = j3;
				} else
				{
					if(!hasStoredEnch && (!leftCopy.is(right.getItem()) || !leftCopy.isDamageableItem()))
					{
						resultSlots.setItem(0, ItemStack.EMPTY);
						cost.set(0);
						return;
					}
					
					if(leftCopy.isDamageableItem() && !hasStoredEnch)
					{
						int l = left.getMaxDamage() - left.getDamageValue();
						int i1 = right.getMaxDamage() - right.getDamageValue();
						int j1 = i1 + leftCopy.getMaxDamage() * 12 / 100;
						int k1 = l + j1;
						int l1 = leftCopy.getMaxDamage() - k1;
						if(l1 < 0)
						{
							l1 = 0;
						}
						
						if(l1 < leftCopy.getDamageValue())
						{
							leftCopy.setDamageValue(l1);
							i += 2;
						}
					}
					
					var itemenchantments = EnchantmentHelper.getEnchantmentsForCrafting(right);
					boolean valid = false;
					boolean unenchantable = false;
					
					for(var entry : itemenchantments.entrySet())
					{
						var holder = entry.getKey();
						int i2 = enchList.getLevel(holder);
						int j2 = entry.getIntValue();
						j2 = i2 == j2 ? j2 + 1 : Math.max(j2, i2);
						var ench = holder.value();
						
						// Neo: Respect IItemExtension#supportsEnchantment - we also delegate the logic for Enchanted Books to this method.
						// Though we still allow creative players to combine any item with any enchantment in the anvil here.
						boolean isEnchantable = left.supportsEnchantment(holder);
						if(player.getAbilities().instabuild) isEnchantable = true;
						
						for(Holder<Enchantment> holder1 : enchList.keySet())
							if(!holder1.equals(holder) && !Enchantment.areCompatible(holder, holder1))
							{
								isEnchantable = false;
								i++;
							}
						
						if(isEnchantable)
						{
							valid = true;
							if(j2 > ench.getMaxLevel())
							{
								j2 = ench.getMaxLevel();
							}
							
							enchList.set(holder, j2);
							int cost = ench.getAnvilCost();
							if(hasStoredEnch)
								cost = Math.max(1, cost / 2);
							
							i += cost * j2;
							if(left.getCount() > 1)
							{
								i = 40;
							}
						} else
						{
							unenchantable = true;
						}
					}
					
					if(unenchantable && !valid)
					{
						resultSlots.setItem(0, ItemStack.EMPTY);
						cost.set(0);
						return;
					}
				}
			}
			
			if(itemName != null && !StringUtil.isBlank(itemName))
			{
				if(!itemName.equals(left.getHoverName().getString()))
				{
					k = 1;
					i += k;
					leftCopy.set(DataComponents.CUSTOM_NAME, Component.literal(itemName));
				}
			} else if(left.has(DataComponents.CUSTOM_NAME))
			{
				k = 1;
				i += k;
				leftCopy.remove(DataComponents.CUSTOM_NAME);
			}
			if(hasStoredEnch && !leftCopy.isBookEnchantable(right)) leftCopy = ItemStack.EMPTY;
			
			int k2 = (int) Mth.clamp(j + (long) i, 0L, 2147483647L);
			cost.set(k2);
			if(i <= 0) leftCopy = ItemStack.EMPTY;
			
			if(k == i && k > 0 && cost.get() >= 40)
				cost.set(39);
			
			// ThaumicAdditions: remove "too expensive"
//			if(cost.get() >= 40 && !player.getAbilities().instabuild)
//				leftCopy = ItemStack.EMPTY;
			
			if(!leftCopy.isEmpty())
			{
				int i3 = leftCopy.getOrDefault(DataComponents.REPAIR_COST, Integer.valueOf(0));
				if(i3 < right.getOrDefault(DataComponents.REPAIR_COST, Integer.valueOf(0)))
				{
					i3 = right.getOrDefault(DataComponents.REPAIR_COST, Integer.valueOf(0));
				}
				
				if(k != i || k == 0)
				{
					i3 = calculateIncreasedRepairCost(i3);
				}
				
				leftCopy.set(DataComponents.REPAIR_COST, i3);
				EnchantmentHelper.setEnchantments(leftCopy, enchList.toImmutable());
			}
			
			resultSlots.setItem(0, leftCopy);
			broadcastChanges();
		} else
		{
			resultSlots.setItem(0, ItemStack.EMPTY);
			cost.set(0);
		}
	}
	
	@Override
	protected boolean isValidBlock(BlockState state)
	{
		return state.getBlock() instanceof BlockVoidAnvil;
	}
	
	@Override
	public MenuType<?> getType()
	{
		return ContainerTypesTA.VOID_ANVIL;
	}
}