package dev.zeith.thaumadds.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AnvilMenu;

public class GuiVoidAnvil
		extends AnvilScreen
{
	private final Player player;
	
	public GuiVoidAnvil(AnvilMenu pMenu, Inventory pPlayerInventory, Component pTitle)
	{
		super(pMenu, pPlayerInventory, pTitle);
		this.player = pPlayerInventory.player;
	}
	
	@Override
	protected void renderLabels(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY)
	{
		pGuiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0x404040, false);
		pGuiGraphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0x404040, false);
		
		int i = this.menu.getCost();
		if(i > 0)
		{
			int color = 0x80ff20;
			Component label = null;
			
			// ThaumicAdditions: remove "too expensive"
//			if (i >= 40 && !this.minecraft.player.getAbilities().instabuild) {
//				label = TOO_EXPENSIVE_TEXT;
//				color = 16736352;
//			} else
			if(this.menu.getSlot(2).hasItem())
			{
				label = Component.translatable("container.repair.cost", i);
				if(!this.menu.getSlot(2).mayPickup(this.player))
					color = 0xff6060;
			}
			
			if(label != null)
			{
				int x = this.imageWidth - 8 - this.font.width(label) - 2;
				int y = 69;
				pGuiGraphics.fill(x - 2, 67, this.imageWidth - 8, 79, 1325400064);
				pGuiGraphics.drawString(this.font, label, x, y, color);
			}
		}
	}
}