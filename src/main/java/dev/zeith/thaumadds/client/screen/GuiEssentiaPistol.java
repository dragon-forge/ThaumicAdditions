package dev.zeith.thaumadds.client.screen;

import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.client.screen.flowgui.GuiEssentiaMeterObject;
import dev.zeith.thaumadds.content.container.ContainerEssentiaPistol;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import org.zeith.hammerlib.client.flowgui.reader.XmlFlowgui;
import org.zeith.hammerlib.client.screen.FlowguiScreen;

import java.util.List;
import java.util.Optional;

@XmlFlowgui("essentia_pistol")
public class GuiEssentiaPistol
		extends FlowguiScreen<ContainerEssentiaPistol>
{
	public GuiEssentiaMeterObject visMeter;

	public GuiEssentiaPistol(ContainerEssentiaPistol container, Inventory playerInv, Component name)
	{
		super(container, playerInv, name);
	}

	@Override
	protected void init()
	{
		super.init();

		var meterArea = root.findByNameIgnoreCase("meter_area");
		if(meterArea != null)
		{
			visMeter = new GuiEssentiaMeterObject("vis_meter", getMenu());
			visMeter.size(meterArea.getUnscaledWidth(), meterArea.getUnscaledHeight());
			meterArea.addChild(visMeter);
		}
	}

	@Override
	protected void renderTooltip(GuiGraphics pGuiGraphics, int pX, int pY)
	{
		if(visMeter != null && visMeter.hoverAmount >= 0)
		{
			pGuiGraphics.renderTooltip(font, List.of(
					Component.translatable("tooltip." + InfoTA.MOD_ID + ".essentia_pistol.shoot", visMeter.hoverAmount).withStyle(ChatFormatting.GRAY)
			), Optional.empty(), pX, pY);
			return;
		}

		super.renderTooltip(pGuiGraphics, pX, pY);
	}
}