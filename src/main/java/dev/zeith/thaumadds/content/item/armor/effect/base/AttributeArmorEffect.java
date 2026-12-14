package dev.zeith.thaumadds.content.item.armor.effect.base;

import lombok.RequiredArgsConstructor;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.*;

import java.util.function.Supplier;

@RequiredArgsConstructor
public class AttributeArmorEffect
		extends ArmorEffect
{
	protected final Supplier<Holder<Attribute>> attribute;
	protected final double amount;
	protected final AttributeModifier.Operation operation;
	
	@Override
	public void addAttributes(IAttributeRegistry registry)
	{
		registry.add(attribute.get(), new AttributeModifier(getRegistryName().withPrefix("armor_effect/"), amount, operation));
	}
}