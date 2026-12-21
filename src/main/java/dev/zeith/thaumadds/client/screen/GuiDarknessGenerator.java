package dev.zeith.thaumadds.client.screen;

import dev.zeith.thaumadds.client.screen.flowgui.FlowguiHelper;
import dev.zeith.thaumadds.content.container.ContainerDarknessGenerator;
import dev.zeith.thaumadds.content.tile.TileDarknessGenerator;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.zeith.hammerlib.client.flowgui.reader.XmlFlowgui;
import org.zeith.hammerlib.client.screen.FlowguiScreen;

@XmlFlowgui("darkness_generator")
public class GuiDarknessGenerator
		extends FlowguiScreen<ContainerDarknessGenerator>
{
	public float progress;
	public int light;
	public int moon;
	
	public GuiDarknessGenerator(ContainerDarknessGenerator ctr, Inventory playerInv, Component name)
	{
		super(ctr, playerInv, name);
	}
	
	@Override
	protected void init()
	{
		super.init();
		FlowguiHelper.applyTags(root);
	}
	
	@Override
	public void render(GuiGraphics pose, int mouseX, int mouseY, float partialTime)
	{
		light = menu.getLight();
		moon = menu.getMoonPhase();
		progress = Mth.clamp((menu.getProgress() + partialTime) / (float) TileDarknessGenerator.MAX_PROGRESS, 0.0F, 1.0F);
		super.render(pose, mouseX, mouseY, partialTime);
	}
}