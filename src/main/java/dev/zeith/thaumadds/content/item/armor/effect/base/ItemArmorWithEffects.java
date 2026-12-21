package dev.zeith.thaumadds.content.item.armor.effect.base;

import dev.zeith.thaumadds.init.ArmorEffectsTA;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Unmodifiable;
import org.zeith.hammerlib.core.adapter.TagAdapter;

import java.util.*;

import static dev.zeith.thaumadds.content.item.armor.effect.base.ArmorEffectManager.ACTIVE_ARMOR_EFFECTS;

public abstract class ItemArmorWithEffects
		extends ArmorItem
		implements IHasArmorEffects
{
	protected final EquipmentSlotGroup slotGroup;
	protected final EquipmentSlot equipmentSlot;
	
	public ItemArmorWithEffects(Holder<ArmorMaterial> pMaterial, Type pType, Properties pProperties)
	{
		super(pMaterial, pType, pProperties.stacksTo(1));
		this.slotGroup = slotGroupFromArmorPiece(pType);
		this.equipmentSlot = slotFromArmorPiece(pType);
		for(TagKey<Item> tag : getTags()) TagAdapter.bind(tag, this);
	}
	
	public ItemArmorWithEffects(ArmorMaterial pMaterial, Type pType, Properties pProperties)
	{
		this(Holder.direct(pMaterial), pType, pProperties);
	}
	
	@Override
	public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks)
	{
		if(type != Type.CHESTPLATE)
			return super.elytraFlightTick(stack, entity, flightTicks);
		return ArmorEffectManager.isActive(stack, ArmorEffectsTA.ELYTRA);
	}
	
	@Override
	public boolean canElytraFly(ItemStack stack, LivingEntity entity)
	{
		if(type != Type.CHESTPLATE)
			return super.canElytraFly(stack, entity);
		return ArmorEffectManager.isActive(stack, ArmorEffectsTA.ELYTRA);
	}
	
	protected EquipmentSlotGroup slotGroupFromArmorPiece(Type type)
	{
		return switch(type)
		{
			case BOOTS -> EquipmentSlotGroup.FEET;
			case LEGGINGS -> EquipmentSlotGroup.LEGS;
			case CHESTPLATE -> EquipmentSlotGroup.CHEST;
			case HELMET -> EquipmentSlotGroup.HEAD;
			case BODY -> EquipmentSlotGroup.BODY;
			default -> throw new IllegalArgumentException("Invalid armor piece type: " + type);
		};
	}
	
	protected EquipmentSlot slotFromArmorPiece(Type type)
	{
		return switch(type)
		{
			case BOOTS -> EquipmentSlot.FEET;
			case LEGGINGS -> EquipmentSlot.LEGS;
			case CHESTPLATE -> EquipmentSlot.CHEST;
			case HELMET -> EquipmentSlot.HEAD;
			case BODY -> EquipmentSlot.BODY;
			default -> throw new IllegalArgumentException("Invalid armor piece type: " + type);
		};
	}
	
	@Override
	public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected)
	{
		if(pEntity instanceof LivingEntity entity && entity.getItemBySlot(equipmentSlot) == pStack)
			ArmorEffectManager.getActiveMapFixing(pStack).tick(pStack, entity);
	}
	
	@Override
	public void onAnimalArmorTick(ItemStack stack, Level level, Mob horse)
	{
		ArmorEffectManager.getActiveMapFixing(stack).tick(stack, horse);
	}
	
	@Override
	public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack)
	{
		var out = ItemAttributeModifiers.builder();
		
		for(ItemAttributeModifiers.Entry modifier : super.getDefaultAttributeModifiers(stack).modifiers())
			out.add(modifier.attribute(), modifier.modifier(), modifier.slot());
		
		for(ItemAttributeModifiers.Entry modifier : stack.getOrDefault(ACTIVE_ARMOR_EFFECTS, ActiveArmorEffectMap.EMPTY).modifiers().apply(slotGroup).modifiers())
			out.add(modifier.attribute(), modifier.modifier(), modifier.slot());
		
		return out.build();
	}
	
	@Override
	public boolean overrideOtherStackedOnMe(ItemStack pStack, ItemStack pOther, Slot pSlot, ClickAction pAction, Player pPlayer, SlotAccess pAccess)
	{
		if(pAction == ClickAction.SECONDARY && pSlot.allowModification(pPlayer))
		{
			return true;
		}
		
		return super.overrideOtherStackedOnMe(pStack, pOther, pSlot, pAction, pPlayer, pAccess);
	}
	
	@Override
	public Optional<TooltipComponent> getTooltipImage(ItemStack pStack)
	{
		return Optional.ofNullable(pStack.get(ACTIVE_ARMOR_EFFECTS));
	}
	
	protected void playSound(Entity pEntity, SoundEvent sound, float volume, float pitch)
	{
		pEntity.playSound(sound, volume, pitch);
	}
	
	protected @Unmodifiable List<TagKey<Item>> getTags()
	{
		return switch(type)
		{
			case HELMET -> List.of(ItemTags.HEAD_ARMOR_ENCHANTABLE, ItemTags.HEAD_ARMOR);
			case CHESTPLATE -> List.of(ItemTags.CHEST_ARMOR_ENCHANTABLE, ItemTags.CHEST_ARMOR);
			case LEGGINGS -> List.of(ItemTags.LEG_ARMOR_ENCHANTABLE, ItemTags.LEG_ARMOR);
			case BOOTS -> List.of(ItemTags.FOOT_ARMOR_ENCHANTABLE, ItemTags.FOOT_ARMOR);
			default -> List.of();
		};
	}
}