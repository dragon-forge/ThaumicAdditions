package dev.zeith.thaumadds.init;

import com.google.common.collect.Sets;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import dev.zeith.thaumadds.ThaumicAdditions;
import dev.zeith.thaumadds.api.item.*;
import dev.zeith.thaumadds.content.item.*;
import dev.zeith.thaumadds.content.item.belt.*;
import dev.zeith.thaumadds.content.item.tool.*;
import dev.zeith.thaumadds.content.item.weapon.*;
import dev.zeith.thaumadds.init.item.ArmorItemsTA;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import org.zeith.hammerlib.annotations.*;

import java.util.Set;

@SimplyRegister(creativeTabs = @Ref(value = ThaumicAdditions.class, field = "MOD_TAB"))
public interface ItemsTA
		extends ArmorItemsTA
{
	Set<Item> CHARGE_ITEMS = Sets.newIdentityHashSet();
	
	@RegistryName("mithrillium_nugget")
	ItemMaterial MITHRILLIUM_NUGGET = mat(TagsTA.Items.NUGGETS_MITHRILLIUM);
	
	@RegistryName("adaminite_nugget")
	ItemMaterial ADAMINITE_NUGGET = mat(TagsTA.Items.NUGGETS_ADAMINITE);
	
	@RegistryName("mithminite_nugget")
	ItemMaterial MITHMINITE_NUGGET = mat(TagsTA.Items.NUGGETS_MITHMINITE);
	
	@RegistryName("mithrillium_ingot")
	ItemMaterial MITHRILLIUM_INGOT = mat(TagsTA.Items.INGOTS_MITHRILLIUM);
	
	@RegistryName("adaminite_ingot")
	ItemMaterial ADAMINITE_INGOT = mat(TagsTA.Items.INGOTS_ADAMINITE);
	
	@RegistryName("mithminite_ingot")
	ItemMaterial MITHMINITE_INGOT = mat(TagsTA.Items.INGOTS_MITHMINITE);
	
	@RegistryName("mithrillium_plate")
	ItemMaterial MITHRILLIUM_PLATE = mat(TagsTA.Items.PLATES_MITHRILLIUM);
	
	@RegistryName("adaminite_plate")
	ItemMaterial ADAMINITE_PLATE = mat(TagsTA.Items.PLATES_ADAMINITE);
	
	@RegistryName("mithminite_plate")
	ItemMaterial MITHMINITE_PLATE = mat(TagsTA.Items.PLATES_MITHMINITE);
	
	@RegistryName("eldritch_mechanism")
	ItemMaterial ELDRITCH_MECHANISM = mat();
	
	@RegistryName("adaminite_fabric")
	ItemMaterial ADAMINITE_FABRIC = mat();
	
	@RegistryName("mithminite_fabric")
	ItemMaterial MITHMINITE_FABRIC = mat();
	
	@RegistryName("mithrillium_resonator")
	ItemMaterial MITHRILLIUM_RESONATOR = mat();
	
	@RegistryName("levitation_device")
	ItemMaterial LEVITATION_DEVICE = mat();
	
	@RegistryName("seal_globe")
	ItemMaterial SEAL_GLOBE = new ItemMaterial(new Item.Properties().stacksTo(1), null);
	
	@RegistryName("odour_powder")
	ItemMaterial ODOUR_POWDER = mat();
	
	@RegistryName("phantom_ink_phial")
	ItemMaterial PHANTOM_INK_PHIAL = mat();
	
	@RegistryName("mithminite_blade")
	ItemMaterial MITHMINITE_BLADE = mat();
	
	@RegistryName("mithminite_handle")
	ItemMaterial MITHMINITE_HANDLE = mat();
	
	@RegistryName("vis_pod")
	ItemVisPod VIS_POD = new ItemVisPod(new Item.Properties());
	
	@RegistryName("vis_seeds")
	ItemVisSeeds VIS_SEEDS = new ItemVisSeeds(new Item.Properties());
	
	@RegistryName("the_beheader")
	ItemBeheader THE_BEHEADER = new ItemBeheader();
	
	@RegistryName("adaminite_sword")
	ItemAdaminiteSword ADAMINITE_SWORD = new ItemAdaminiteSword();
	
	@RegistryName("mithminite_scythe")
	ItemMithminiteScythe MITHMINITE_SCYTHE = new ItemMithminiteScythe();
	
	@RegistryName("fragnant_pendant")
	ItemFragnantPendant FRAGNANT_PENDANT = new ItemFragnantPendant();
	
	@RegistryName("disenchant_fabric")
	ItemDisenchantingFabric DISENCHANTING_FABRIC = new ItemDisenchantingFabric(new Item.Properties());
	
	@RegistryName("void_seed")
	ItemVoidSeed VOID_SEED = new ItemVoidSeed(() -> BlocksTA.VOID_CROP, new Item.Properties());
	
	@RegistryName("void_fruit")
	ItemVoidFruit VOID_FRUIT = new ItemVoidFruit();
	
	@RegistryName("crystal_bag")
	ItemCrystalBag CRYSTAL_BAG = new ItemCrystalBag(new Item.Properties());
	
	@RegistryName("vis_scribing_tools")
	ItemVisScribingTools VIS_SCRIBING_TOOLS = new ItemVisScribingTools(new Item.Properties());
	
	@RegistryName("vis_salt")
	ItemVisSalt VIS_SALT = new ItemVisSalt(new Item.Properties());
	
	@RegistryName("traveller_belt")
	ItemBeltTraveller TRAVELLER_BELT = new ItemBeltTraveller();
	
	@RegistryName("striding_belt")
	ItemBeltStriding STRIDING_BELT = new ItemBeltStriding();
	
	@RegistryName("meteor_belt")
	ItemBeltMeteor METEOR_BELT = new ItemBeltMeteor();
	
	@RegistryName("wormhole_mirror")
	ItemWormholeMirror WORMHOLE_MIRROR = new ItemWormholeMirror(new Item.Properties());
	
	@RegistryName("void_thaumometer")
	ItemVoidThaumometer VOID_THAUMOMETER = new ItemVoidThaumometer(new Item.Properties());
	
	@RegistryName("void_elemental_shovel")
	ItemVoidElementalShovel VOID_ELEMENTAL_SHOVEL = new ItemVoidElementalShovel(
			new Item.Properties().attributes(DiggerItem.createAttributes(TiersTA.VOID_ELEMENTAL, 1.5F, -3.0F)).rarity(Rarity.RARE));
	
	@RegistryName("void_elemental_pickaxe")
	ItemVoidElementalPickaxe VOID_ELEMENTAL_PICKAXE = new ItemVoidElementalPickaxe(
			new Item.Properties().attributes(DiggerItem.createAttributes(TiersTA.VOID_ELEMENTAL, 1.0F, -2.8F)).rarity(Rarity.RARE));
	
	@RegistryName("void_elemental_axe")
	ItemVoidElementalAxe VOID_ELEMENTAL_AXE = new ItemVoidElementalAxe(
			new Item.Properties().attributes(DiggerItem.createAttributes(TiersTA.VOID_ELEMENTAL, 5.0F, -3.0F)).rarity(Rarity.RARE));
	
	@RegistryName("void_elemental_hoe")
	ItemVoidElementalHoe VOID_ELEMENTAL_HOE = new ItemVoidElementalHoe(
			new Item.Properties().attributes(HoeItem.createAttributes(TiersTA.VOID_ELEMENTAL, -3.0F, 0.0F)).rarity(Rarity.RARE));
	
	@RegistryName("void_elemental_sword")
	ItemVoidElementalSword VOID_ELEMENTAL_SWORD = new ItemVoidElementalSword(
			new Item.Properties().attributes(SwordItem.createAttributes(TiersTA.VOID_ELEMENTAL, 3.0F, -2.4F)).rarity(Rarity.RARE));
	
	@RegistryName("chester")
	ItemChester CHESTER = new ItemChester();
	
	@RegistryName("bone_eye")
	Item BONE_EYE = new Item(new Item.Properties().stacksTo(1));
	
	@RegistryName("blue_bone")
	Item BLUE_BONE = new ItemBlueBone(new Item.Properties());

	@RegistryName("essentia_pistol")
	ItemEssentiaPistol ESSENTIA_PISTOL = new ItemEssentiaPistol(new Item.Properties());
	
	@RegistryName("shadow_beam_staff")
	ItemShadowBeamStaff SHADOW_BEAM_STAFF = new ItemShadowBeamStaff(new Item.Properties());
	
	@RegistryName("seal_symbol")
	ItemSealSymbol SEAL_SYMBOL = new ItemSealSymbol(new Item.Properties().stacksTo(16));
	
	@RegistryName("entity_cell")
	ItemEntityCell ENTITY_CELL = new ItemEntityCell(new Item.Properties());
	
	@RegistryName("seal_tome")
	ItemSealTome SEAL_TOME = new ItemSealTome(new Item.Properties().stacksTo(1));
	
	@RegistryName("zeith_fur")
	Item ZEITH_FUR = new ItemZeithFur(new Item.Properties());
	
	static void modifyComponents(ModifyDefaultComponentsEvent e)
	{
		var itr = e.getAllItems().iterator();
		while(itr.hasNext())
		{
			var it = itr.next();
			if(it instanceof IRemoveDurabilityComponents)
				e.modify(it, b -> b.remove(DataComponents.MAX_DAMAGE).remove(DataComponents.DAMAGE));
			if(it instanceof IChargeableItem ci)
			{
				e.modify(it, b -> b.set(TTDataComponents.RECHARGEABLE.get(), ci.getChargeProfile()));
				CHARGE_ITEMS.add(it);
			}
			if(it instanceof IComponentPatcherItem patcher)
				e.modify(it, patcher::patchComponents);
		}
		
		e.modify(ADAMINITE_HOOD, b -> b.set(TTDataComponents.GOGGLES_UPGRADE.get(), Unit.INSTANCE));
		e.modify(MITHMINITE_HOOD, b -> b.set(TTDataComponents.GOGGLES_UPGRADE.get(), Unit.INSTANCE).set(DataComponentsTA.SEAL_GLOBE_UPGRADE.get(), Unit.INSTANCE));
		e.modify(SEAL_GLOBE, b -> b.set(DataComponentsTA.SEAL_GLOBE_UPGRADE.get(), Unit.INSTANCE));
	}
	
	static ItemMaterial mat()
	{
		return mat(null);
	}
	
	static ItemMaterial mat(TagKey<Item> tag)
	{
		return new ItemMaterial(new Item.Properties(), tag);
	}
}
