package dev.zeith.thaumadds.client.screen;

import dev.zeith.thaumadds.client.screen.flowgui.FlowguiHelper;
import dev.zeith.thaumadds.content.container.ContainerCrystalCrusher;
import dev.zeith.thaumadds.content.tile.TileCrystalCrusher;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.zeith.hammerlib.client.flowgui.reader.XmlFlowgui;
import org.zeith.hammerlib.client.screen.FlowguiScreen;

@XmlFlowgui("crystal_crusher")
public class GuiCrystalCrusher
		extends FlowguiScreen<ContainerCrystalCrusher>
{
	public float progress;
	
	public GuiCrystalCrusher(ContainerCrystalCrusher ctr, Inventory playerInv, Component name)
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
		progress = Mth.clamp((menu.getProgress() + partialTime) / (float) TileCrystalCrusher.MAX_CRAFT_TIME, 0.0F, 1.0F);
		super.render(pose, mouseX, mouseY, partialTime);
	}
}