package dev.zeith.thaumadds.api.item;

import com.leclowndu93150.thaumaturge.api.research.scan.ScanTarget;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public interface IThaumometerDisplay
{
	@Nullable
	Component getTextDisplay(Player player, ItemStack stack, ScanTarget target);
}