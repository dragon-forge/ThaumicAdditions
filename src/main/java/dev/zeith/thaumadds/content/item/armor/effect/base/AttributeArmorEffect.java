package dev.zeith.thaumadds.content.item.armor.effect.base;

import dev.zeith.thaumadds.init.ArmorEffectsTA;
import lombok.*;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.*;

import java.util.function.Supplier;

@Getter
@RequiredArgsConstructor
public class AttributeArmorEffect
		extends ArmorEffect
{
	private final Supplier<Holder<Attribute>> attribute;
	protected final double amount;
	protected final AttributeModifier.Operation operation;
	
	@Override
	public void addAttributes(IAttributeRegistry registry)
	{
		var h = getAttribute();
		if(this == ArmorEffectsTA.MITHMINITE_HEALTH) return; // Health is handled in a separate case
		registry.add(h, new AttributeModifier(getRegistryName().withPrefix("armor_effect/"), amount, operation));
	}
	
	public Holder<Attribute> getAttribute()
	{
		return attribute.get();
	}
}