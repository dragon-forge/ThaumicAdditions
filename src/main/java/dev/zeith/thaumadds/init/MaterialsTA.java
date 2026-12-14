package dev.zeith.thaumadds.init;

import dev.zeith.thaumadds.InfoTA;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import org.zeith.hammerlib.annotations.*;

import java.util.*;

@SimplyRegister
public interface MaterialsTA
{
	@RegistryName("adaminite")
	ArmorMaterial ADAMINITE = new ArmorMaterial(
			defense(5, 9, 12, 6),
			50,
			SoundEvents.ARMOR_EQUIP_LEATHER,
			() -> Ingredient.of(TagsTA.Items.NUGGETS_ADAMINITE),
			List.of(new ArmorMaterial.Layer(InfoTA.id("adaminite"))),
			8.0F,
			0.0F
	);
	
	@RegistryName("mithminite")
	ArmorMaterial MITHMINITE = new ArmorMaterial(
			defense(8, 12, 18, 10),
			75,
			SoundEvents.ARMOR_EQUIP_LEATHER,
			() -> Ingredient.of(TagsTA.Items.NUGGETS_ADAMINITE),
			List.of(new ArmorMaterial.Layer(InfoTA.id("mithminite"))),
			12.0F,
			0.15F
	);
	
	private static Map<ArmorItem.Type, Integer> defense(int boots, int leggings, int chestplate, int helmet)
	{
		Map<ArmorItem.Type, Integer> map = new EnumMap<>(ArmorItem.Type.class);
		map.put(ArmorItem.Type.BOOTS, boots);
		map.put(ArmorItem.Type.LEGGINGS, leggings);
		map.put(ArmorItem.Type.CHESTPLATE, chestplate);
		map.put(ArmorItem.Type.HELMET, helmet);
		return map;
	}
}