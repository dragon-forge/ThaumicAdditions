package dev.zeith.thaumadds.content.item.armor;

import com.leclowndu93150.thaumaturge.api.items.IVisDiscountGear;
import dev.zeith.thaumadds.api.item.IRemoveDurabilityComponents;
import dev.zeith.thaumadds.content.item.armor.effect.base.*;
import dev.zeith.thaumadds.init.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import org.jetbrains.annotations.NotNull;

public class ItemAdaminiteDress
		extends ItemArmorWithEffects
		implements IVisDiscountGear, IRemoveDurabilityComponents
{
	public ItemAdaminiteDress(ArmorItem.Type type, Item.Properties properties)
	{
		super(MaterialsTA.ADAMINITE, type, properties);
	}
	
	@Override
	public boolean canWalkOnPowderedSnow(ItemStack stack, LivingEntity wearer)
	{
		return type == Type.BOOTS;
	}
	
	@Override
	public boolean isEnchantable(ItemStack stack)
	{
		return true;
	}
	
	@Override
	public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks)
	{
		if(type != Type.CHESTPLATE)
			return super.elytraFlightTick(stack, entity, flightTicks);
		return ArmorEffectManager.isActive(stack, ArmorEffectsTA.ADAMINITE_FLIGHT);
	}
	
	@Override
	public boolean canElytraFly(ItemStack stack, LivingEntity entity)
	{
		if(type != Type.CHESTPLATE)
			return super.canElytraFly(stack, entity);
		return ArmorEffectManager.isActive(stack, ArmorEffectsTA.ADAMINITE_FLIGHT);
	}
	
	@Override
	public int getVisDiscount(ItemStack stack)
	{
		return switch(getType())
		{
			case BOOTS -> 4;
			case CHESTPLATE -> 10;
			default -> 8;
		};
	}
	
	@Override
	public void gatherAllEffects(@NotNull ArmorEffectList.ArmorEffectListBuilder builder)
	{
		switch(type)
		{
			case HELMET ->
			{
				builder.effectDirect(ArmorEffectsTA.GOGGLES_UPGRADE);
			}
			case CHESTPLATE ->
			{
				builder.effectDirect(ArmorEffectsTA.ADAMINITE_FLIGHT);
				builder.effectDirect(ArmorEffectsTA.ADAMINITE_VAMPIRISM);
			}
			case LEGGINGS ->
			{
				builder.effectDirect(ArmorEffectsTA.NEGATE_FOV_CHANGES);
				builder.effectDirect(ArmorEffectsTA.ADAMINITE_MOVEMENT_SPEED);
				builder.effectDirect(ArmorEffectsTA.ADAMINITE_SWIM_SPEED);
			}
			case BOOTS ->
			{
				builder.effectDirect(ArmorEffectsTA.STEP_ASSIST);
				builder.effectDirect(ArmorEffectsTA.FARMLAND_CARE);
			}
		}
	}
}