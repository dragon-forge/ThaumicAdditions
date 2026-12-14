package dev.zeith.thaumadds.content.item.weapon;

import dev.zeith.thaumadds.api.item.IBeheadingWeaponItem;
import dev.zeith.thaumadds.init.TiersTA;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.common.Tags;
import org.zeith.hammerlib.core.adapter.TagAdapter;

public class ItemBeheader
		extends SwordItem
		implements IBeheadingWeaponItem
{
	public ItemBeheader()
	{
		super(TiersTA.MITHRILIUM, new Item.Properties()
				.attributes(SwordItem.createAttributes(TiersTA.MITHRILIUM, 0, -2.8F))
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
		return random.nextInt(10) == 0;
	}
}