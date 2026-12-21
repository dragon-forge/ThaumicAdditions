package dev.zeith.thaumadds.content.item.armor;

import com.leclowndu93150.thaumaturge.api.items.IVisDiscountGear;
import dev.zeith.thaumadds.api.item.IRemoveDurabilityComponents;
import dev.zeith.thaumadds.content.item.armor.effect.base.*;
import dev.zeith.thaumadds.init.*;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import org.jetbrains.annotations.NotNull;

public class ItemMithminiteDress
		extends ItemArmorWithEffects
		implements IVisDiscountGear, IRemoveDurabilityComponents
{
	public ItemMithminiteDress(ArmorItem.Type type, Item.Properties properties)
	{
		super(Holder.direct(MaterialsTA.MITHMINITE), type, properties);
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
	public int getVisDiscount(ItemStack stack)
	{
		if(stack.getOrDefault(DataComponentsTA.DISABLE_ARMOR_EFFECT, false))
			return 0;
		return switch(getType())
		{
			case BOOTS -> 12;
			case LEGGINGS -> 16;
			case CHESTPLATE -> 20;
			default -> 18;
		};
	}
	
	@Override
	public void gatherAllEffects(ArmorEffectList.@NotNull ArmorEffectListBuilder builder)
	{
		switch(type)
		{
			case HELMET ->
			{
				builder.effectDirect(ArmorEffectsTA.MITHMINITE_LUCK);
				builder.effectDirect(ArmorEffectsTA.WATER_BREATHING);
				builder.effectDirect(ArmorEffectsTA.MENDING);
				builder.effectDirect(ArmorEffectsTA.WARP_WARD);
				builder.effectDirect(ArmorEffectsTA.NIGHT_VISION);
				builder.effectDirect(ArmorEffectsTA.GOGGLES_UPGRADE);
				builder.effectDirect(ArmorEffectsTA.SEAL_GLOBE_UPGRADE);
				builder.effectDirect(ArmorEffectsTA.SANITY_CHECKER);
			}
			case CHESTPLATE ->
			{
				builder.effectDirect(ArmorEffectsTA.CREATIVE_FLIGHT);
				builder.effectDirect(ArmorEffectsTA.MITHMINITE_VAMPIRISM);
				builder.effectDirect(ArmorEffectsTA.MITHMINITE_HEALTH);
				builder.effectDirect(ArmorEffectsTA.FIRE_PROTECTION);
			}
			case LEGGINGS ->
			{
				builder.effectDirect(ArmorEffectsTA.NEGATE_FOV_CHANGES);
				builder.effectDirect(ArmorEffectsTA.MITHMINITE_MOVEMENT_SPEED);
				builder.effectDirect(ArmorEffectsTA.MITHMINITE_SWIM_SPEED);
				builder.effectDirect(ArmorEffectsTA.VIBRATION_SILENCER);
			}
			case BOOTS ->
			{
				builder.effectDirect(ArmorEffectsTA.MITHMINITE_BOOTS_JUMP_BOOST);
				builder.effectDirect(ArmorEffectsTA.FALL_PROTECTION);
				builder.effectDirect(ArmorEffectsTA.STEP_ASSIST);
				builder.effectDirect(ArmorEffectsTA.FARMLAND_CARE);
				builder.effectDirect(ArmorEffectsTA.MITHMINITE_BOOTS_BOOST);
			}
		}
		
		builder.effectDirect(ArmorEffectsTA.MITHMINITE_DEBUFF_NEUTRALIZER);
	}
}