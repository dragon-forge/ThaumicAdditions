package dev.zeith.thaumadds.content.item.tool;

import com.leclowndu93150.thaumaturge.api.research.scan.*;
import com.leclowndu93150.thaumaturge.content.entity.EntityFluxRift;
import com.leclowndu93150.thaumaturge.content.item.ThaumometerItem;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.api.item.IThaumometerDisplay;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Locale;

public class ItemVoidThaumometer
		extends ThaumometerItem
		implements IThaumometerDisplay
{
	public ItemVoidThaumometer(Properties properties)
	{
		super(properties.stacksTo(1));
	}
	
	@Override
	public Component getTextDisplay(Player player, ItemStack stack, ScanTarget target)
	{
		if(target instanceof ScannedEntity se && se.entity() instanceof EntityFluxRift r)
			return getRiftText(r);
		return null;
	}
	
	public Component getRiftText(EntityFluxRift rift)
	{
		var mc = Component.translatable("gui.thaumaturge.infusion.stability." + rift.stabilityTier().name().toLowerCase(Locale.ROOT));
		if(rift.isCollapsing())
			mc = mc.append(", ").append(Component.translatable("gui." + InfoTA.MOD_ID + ".flux_rift.collapsing"));
		return mc.withStyle(ChatFormatting.LIGHT_PURPLE);
	}
}