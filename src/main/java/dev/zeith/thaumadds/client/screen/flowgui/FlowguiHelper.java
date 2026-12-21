package dev.zeith.thaumadds.client.screen.flowgui;

import org.zeith.hammerlib.client.flowgui.GuiObject;
import org.zeith.hammerlib.client.flowgui.selector.GuiSelector;

public class FlowguiHelper
{
	public static final GuiSelector SIZE_FROM_CHILDREN = GuiSelector.parse(".size-from-children");
	public static final GuiSelector CENTERED_X = GuiSelector.parse(".centered-x");
	public static final GuiSelector CENTERED_Y = GuiSelector.parse(".centered-y");
	public static final GuiSelector CENTERED_XY = GuiSelector.parse(".centered");
	public static final GuiSelector ALIGN_TOP = GuiSelector.parse(".align-top");
	public static final GuiSelector ALIGN_BOTTOM = GuiSelector.parse(".align-bottom");
	public static final GuiSelector ALIGN_LEFT = GuiSelector.parse(".align-left");
	public static final GuiSelector ALIGN_RIGHT = GuiSelector.parse(".align-right");
	
	public static void applyTags(GuiObject root)
	{
		for(GuiObject g : root.select(SIZE_FROM_CHILDREN).reversed())
			g.sizeContainChildren();
		for(GuiObject g : root.select(ALIGN_TOP).reversed())
			g.topInParent();
		for(GuiObject g : root.select(ALIGN_BOTTOM).reversed())
			g.bottomInParent();
		for(GuiObject g : root.select(ALIGN_LEFT).reversed())
			g.leftInParent();
		for(GuiObject g : root.select(ALIGN_RIGHT).reversed())
			g.rightInParent();
		for(GuiObject g : root.select(CENTERED_X).reversed())
			g.centeredX(g.getParent().getUnscaledWidth());
		for(GuiObject g : root.select(CENTERED_Y).reversed())
			g.centeredY(g.getParent().getUnscaledHeight());
		for(GuiObject g : root.select(CENTERED_XY).reversed())
			g.centerInParent();
	}
}