package dev.zeith.thaumadds.client.screen.tooltip;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.client.render.aspect.AspectTagRenderer;
import dev.zeith.thaumadds.content.tooltip.TooltipAspectGrid;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.util.Mth;

public record ClientTooltipAspectGrid(AspectList aspects, int maxRows, int limitCols)
		implements ClientTooltipComponent
{
	public static ClientTooltipAspectGrid of(TooltipAspectGrid base)
	{
		return new ClientTooltipAspectGrid(base.aspects(), base.maxRows(), base.limitCols());
	}
	
	@Override
	public void renderImage(Font pFont, int pX, int pY, GuiGraphics pGuiGraphics)
	{
		var entries = aspects.entries();
		for(int i = 0, len = entries.size(); i < len; i++)
		{
			var entry = entries.get(i);
			int x = i % maxRows;
			int y = i / maxRows;
			int xPos = pX + x * 18;
			int yPos = pY + y * 18;
			if(x == maxRows - 1 && y == limitCols - 1 && len - i > 1)
			{
				String str = "+" + Math.min(99, len - i);
				pGuiGraphics.drawString(pFont, str, xPos + (18 - pFont.width(str)) / 2, yPos + (18 - pFont.lineHeight) / 2, 0xFFFFFFFF);
				break;
			} else
			{
				AspectTagRenderer.render(pGuiGraphics, Minecraft.getInstance().font, xPos, yPos, entry.aspect(), entry.amount());
			}
		}
	}
	
	@Override
	public int getHeight()
	{
		return 18 * Math.min(Mth.ceil(aspects.size() / (float) maxRows), limitCols);
	}
	
	@Override
	public int getWidth(Font pFont)
	{
		return 18 * Math.min(maxRows, aspects.size());
	}
}