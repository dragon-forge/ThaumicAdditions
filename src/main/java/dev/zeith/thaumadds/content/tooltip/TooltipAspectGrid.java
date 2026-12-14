package dev.zeith.thaumadds.content.tooltip;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public record TooltipAspectGrid(AspectList aspects, int maxRows, int limitCols)
		implements TooltipComponent
{
}