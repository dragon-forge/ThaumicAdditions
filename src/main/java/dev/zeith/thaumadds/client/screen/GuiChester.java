package dev.zeith.thaumadds.client.screen;

import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.content.container.ContainerChester;
import dev.zeith.thaumadds.init.ItemsTA;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.zeith.hammerlib.client.screen.ScreenWTFMojang;

public class GuiChester
		extends ScreenWTFMojang<ContainerChester>
{
	public static final ResourceLocation BACK = InfoTA.tx("gui/gui_chester_base");
	public static final ResourceLocation SLOTS = InfoTA.tx("gui/gui_chester_slots");
	
	public GuiChester(ContainerChester menu, Inventory playerInv, Component title)
	{
		super(menu, playerInv, title);
		
		imageWidth = 176;
		imageHeight = 192;
	}
	
	@Override
	protected void renderBackground(GuiGraphics graphics, float partialTick, int mouseX, int mouseY)
	{
		var chester = menu.chester;
		
		graphics.blit(BACK, leftPos, topPos, 0, 0, imageWidth, imageHeight);
		
		if(chester != null && !chester.isRemoved())
		{
			int healthBarWidth = Mth.ceil(39.0F * chester.getHealth() / chester.getMaxHealth());
			if(healthBarWidth > 0)
				graphics.blit(BACK, leftPos + 130, topPos + 6, 176, 16, healthBarWidth, 6);
			
			int rows = chester.inventory.getContainerSize() / 9;
			if(rows > 0)
				graphics.blit(SLOTS, leftPos + 7, topPos + 16, 7, 16, 161, rows * 18);
		}
	}
	
	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY)
	{
		graphics.drawString(font, ItemsTA.CHESTER.getDescription(), 8, 6, 0x101010, false);
		graphics.drawString(font, Component.translatable("container.inventory"), 8, 96, 0x101010, false);
	}
}