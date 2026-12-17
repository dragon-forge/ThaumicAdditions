package dev.zeith.thaumadds.content.item;

import com.leclowndu93150.thaumaturge.registry.TTMobEffects;
import dev.zeith.thaumadds.init.ItemsTA;
import dev.zeith.thaumadds.util.ThaumicHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import org.zeith.hammerlib.api.fml.IRegisterListener;
import org.zeith.hammerlib.api.items.ConsumableItem;
import org.zeith.hammerlib.core.adapter.TagAdapter;
import top.theillusivec4.curios.api.*;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public class ItemFragnantPendant
		extends Item
		implements ICurioItem, IRegisterListener
{
	public static ConsumableItem ODOUR_POWDER;
	
	public ItemFragnantPendant()
	{
		super(new Item.Properties().stacksTo(1));
		TagAdapter.bind(CuriosTags.NECKLACE, this);
	}
	
	@Override
	public void onPostRegistered()
	{
		ODOUR_POWDER = new ConsumableItem(1, Ingredient.of(ItemsTA.ODOUR_POWDER));
	}
	
	@Override
	public void curioTick(SlotContext slotContext, ItemStack stack)
	{
		if(!(slotContext.entity() instanceof ServerPlayer player)) return;
		if(player.tickCount % 40 != 0) return;
		if(player.hasEffect(TTMobEffects.WARP_WARD)) return;
		
		// Consume one odour powder from the inventory, if any
		if(!ODOUR_POWDER.consume(player.getInventory()))
			return;
		
		ThaumicHelper.applyWarpWard(player, true);
	}
}