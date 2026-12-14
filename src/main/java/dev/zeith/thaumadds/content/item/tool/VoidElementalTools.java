package dev.zeith.thaumadds.content.item.tool;

import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import dev.zeith.thaumadds.init.*;
import dev.zeith.thaumadds.util.ComponentHelper;
import lombok.experimental.UtilityClass;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

@UtilityClass
public final class VoidElementalTools
{
	public static final float VIS_COST = 0.1F;
	
	public static void modifyComponents(ModifyDefaultComponentsEvent e)
	{
		ComponentHelper.replaceToolTier(e, ItemsTA.VOID_ELEMENTAL_PICKAXE, TiersTA.VOID_ELEMENTAL, 1.0F, -2.8F);
		ComponentHelper.replaceToolTier(e, ItemsTA.VOID_ELEMENTAL_AXE, TiersTA.VOID_ELEMENTAL, 5.0F, -3.0F);
		ComponentHelper.replaceToolTier(e, ItemsTA.VOID_ELEMENTAL_SHOVEL, TiersTA.VOID_ELEMENTAL, 1.5F, -3.0F);
		ComponentHelper.replaceToolTier(e, ItemsTA.VOID_ELEMENTAL_HOE, TiersTA.VOID_ELEMENTAL, -3.0F, 0.0F);
		ComponentHelper.replaceToolTier(e, ItemsTA.VOID_ELEMENTAL_SWORD, TiersTA.VOID_ELEMENTAL, 3.0F, -1.6F, SwordItem.createToolProperties());
	}
	
	public static void repair(Level level, BlockPos pos, ItemStack stack)
	{
		float drained = AuraHelper.drainVis(level, pos, VoidElementalTools.VIS_COST, true);
		if(drained >= VoidElementalTools.VIS_COST)
		{
			AuraHelper.drainVis(level, pos, VoidElementalTools.VIS_COST, false);
			var dmg = stack.getDamageValue();
			if(dmg > 0 && stack.isDamageableItem()) stack.setDamageValue(dmg - 1);
		}
	}
}