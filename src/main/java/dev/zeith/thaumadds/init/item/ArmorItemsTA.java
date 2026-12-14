package dev.zeith.thaumadds.init.item;

import dev.zeith.thaumadds.ThaumicAdditions;
import dev.zeith.thaumadds.content.item.armor.ItemAdaminiteDress;
import dev.zeith.thaumadds.content.item.armor.ItemMithminiteDress;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.Unbreakable;
import org.zeith.hammerlib.annotations.*;

@SimplyRegister(prefix = "armor/", creativeTabs = @Ref(value = ThaumicAdditions.class, field = "MOD_TAB"))
public interface ArmorItemsTA
{
	@RegistryName("adaminite_hood")
	ItemAdaminiteDress ADAMINITE_HOOD = new ItemAdaminiteDress(ArmorItem.Type.HELMET, armorProps());
	
	@RegistryName("adaminite_robe")
	ItemAdaminiteDress ADAMINITE_ROBE = new ItemAdaminiteDress(ArmorItem.Type.CHESTPLATE, armorProps());
	
	@RegistryName("adaminite_belt")
	ItemAdaminiteDress ADAMINITE_BELT = new ItemAdaminiteDress(ArmorItem.Type.LEGGINGS, armorProps());
	
	@RegistryName("adaminite_boots")
	ItemAdaminiteDress ADAMINITE_BOOTS = new ItemAdaminiteDress(ArmorItem.Type.BOOTS, armorProps());
	
	@RegistryName("mithminite_hood")
	ItemMithminiteDress MITHMINITE_HOOD = new ItemMithminiteDress(ArmorItem.Type.HELMET, armorProps());
	
	@RegistryName("mithminite_robe")
	ItemMithminiteDress MITHMINITE_ROBE = new ItemMithminiteDress(ArmorItem.Type.CHESTPLATE, armorProps());
	
	@RegistryName("mithminite_belt")
	ItemMithminiteDress MITHMINITE_BELT = new ItemMithminiteDress(ArmorItem.Type.LEGGINGS, armorProps());
	
	@RegistryName("mithminite_boots")
	ItemMithminiteDress MITHMINITE_BOOTS = new ItemMithminiteDress(ArmorItem.Type.BOOTS, armorProps());
	
	static Item.Properties armorProps()
	{
		return new Item.Properties().component(DataComponents.UNBREAKABLE, new Unbreakable(true));
	}
}