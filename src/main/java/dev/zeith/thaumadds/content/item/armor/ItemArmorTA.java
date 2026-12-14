package dev.zeith.thaumadds.content.item.armor;

import com.google.common.base.Suppliers;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import dev.zeith.thaumadds.init.DataComponentsTA;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.jetbrains.annotations.Unmodifiable;
import org.zeith.hammerlib.core.adapter.TagAdapter;

import java.util.*;
import java.util.function.Supplier;

public class ItemArmorTA
		extends ArmorItem
{
	protected final Supplier<ItemAttributeModifiers> defaultModifiers = Suppliers.memoize(this::createAttributes);
	protected final boolean hasFunctionality;
	
	public ItemArmorTA(ArmorMaterial pMaterial, Type pType, Properties pProperties, boolean hasFunctionality)
	{
		this(Holder.direct(pMaterial), pType, pProperties, hasFunctionality);
	}
	
	public ItemArmorTA(Holder<ArmorMaterial> pMaterial, Type pType, Properties pProperties, boolean hasFunctionality)
	{
		super(pMaterial, pType, pProperties.stacksTo(1));
		this.hasFunctionality = hasFunctionality;
		for(TagKey<Item> tag : getTags()) TagAdapter.bind(tag, this);
	}
	
	@Override
	public boolean overrideOtherStackedOnMe(ItemStack pStack, ItemStack pOther, Slot pSlot, ClickAction pAction, Player pPlayer, SlotAccess pAccess)
	{
		if(hasFunctionality && pAction == ClickAction.SECONDARY && pSlot.allowModification(pPlayer))
		{
			boolean disabled = pStack.getOrDefault(DataComponentsTA.DISABLE_ARMOR_EFFECT, false);
			if(disabled) pStack.remove(DataComponentsTA.DISABLE_ARMOR_EFFECT);
			else pStack.set(DataComponentsTA.DISABLE_ARMOR_EFFECT, true);
			playSound(pPlayer, TTSounds.TICKS.get(), 0.8F, 1.0F);
			return true;
		}
		
		return super.overrideOtherStackedOnMe(pStack, pOther, pSlot, pAction, pPlayer, pAccess);
	}
	
	protected void playSound(Entity pEntity, SoundEvent sound, float volume, float pitch)
	{
		pEntity.playSound(sound, volume, pitch);
	}
	
	protected void modifyArmorAttributes(ItemAttributeModifiers.Builder builder)
	{
	}
	
	@Override
	public Optional<TooltipComponent> getTooltipImage(ItemStack pStack)
	{
		return Optional.ofNullable(pStack.get(DataComponentsTA.ACTIVE_ARMOR_EFFECTS));
	}
	
	@Override
	public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack)
	{
		if(stack.getOrDefault(DataComponentsTA.DISABLE_ARMOR_EFFECT, false))
			return super.getDefaultAttributeModifiers();
		return getDefaultAttributeModifiers();
	}
	
	@Override
	public ItemAttributeModifiers getDefaultAttributeModifiers()
	{
		return this.defaultModifiers.get();
	}
	
	protected ItemAttributeModifiers createAttributes()
	{
		ItemAttributeModifiers.Builder b = ItemAttributeModifiers.builder();
		for(ItemAttributeModifiers.Entry entry : super.getDefaultAttributeModifiers().modifiers())
			b.add(entry.attribute(), entry.modifier(), entry.slot());
		modifyArmorAttributes(b);
		return b.build();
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