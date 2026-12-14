package dev.zeith.thaumadds.content.item.weapon;

import dev.zeith.thaumadds.api.item.*;
import dev.zeith.thaumadds.init.TiersTA;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.Unbreakable;
import net.neoforged.neoforge.common.Tags;
import org.zeith.hammerlib.core.adapter.TagAdapter;

public class ItemAdaminiteSword
		extends SwordItem
		implements IBeheadingWeaponItem, IRemoveDurabilityComponents
{
	public ItemAdaminiteSword()
	{
		super(TiersTA.ADAMINITE, new Item.Properties()
				.attributes(SwordItem.createAttributes(TiersTA.ADAMINITE, 0, -2.4F))
				.component(DataComponents.UNBREAKABLE, new Unbreakable(true))
		);
		TagAdapter.bind(Tags.Items.MELEE_WEAPON_TOOLS, this);
		TagAdapter.bind(ItemTags.SWORD_ENCHANTABLE, this);
		TagAdapter.bind(ItemTags.SWORDS, this);
	}
	
	@Override
	public boolean isEnchantable(ItemStack pStack)
	{
		return true;
	}
	
	@Override
	public boolean shouldDropHead(LivingEntity entity, DamageSource damage, RandomSource random, ItemStack stack)
	{
		return random.nextInt(7) == 0;
	}
}