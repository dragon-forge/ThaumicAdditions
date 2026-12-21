package dev.zeith.thaumadds.client.screen;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import dev.zeith.thaumadds.client.screen.flowgui.*;
import dev.zeith.thaumadds.content.container.ContainerCrystalBag;
import dev.zeith.thaumadds.content.item.ItemCrystalBag;
import dev.zeith.thaumadds.init.SoundsTA;
import dev.zeith.thaumadds.net.C2SPacketCrystalBagAspectClick;
import dev.zeith.thaumadds.util.AspectSortRule;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import org.zeith.hammerlib.client.flowgui.objects.GuiSliderObject;
import org.zeith.hammerlib.client.flowgui.reader.XmlFlowgui;
import org.zeith.hammerlib.client.screen.FlowguiScreen;
import org.zeith.hammerlib.net.Network;

import java.util.Objects;

@XmlFlowgui("crystal_bag")
public class GuiCrystalBag
		extends FlowguiScreen<ContainerCrystalBag>
{
	GuiAspectListObject aspectBrowser;
	GuiSliderObject aspectScroll;
	
	public AspectList aspects = AspectList.EMPTY;
	public boolean browser_hovered = false;
	
	public GuiCrystalBag(ContainerCrystalBag container, Inventory playerInv, Component name)
	{
		super(container, playerInv, name);
	}
	
	public boolean isSortRule(int rule)
	{
		return ItemCrystalBag.sortRule.id() == rule;
	}
	
	public void setSortRule(int rule)
	{
		if(ItemCrystalBag.sortRule.id() == rule) return;
		ItemCrystalBag.sortRule = AspectSortRule.byId(Math.clamp(rule, 0, 3));
		rebuildWidgets();
	}
	
	@Override
	protected void init()
	{
		int prevScroll = aspectBrowser != null ? aspectBrowser.skipRows : 0;
		
		super.init();
		aspectBrowser = Objects.requireNonNull(root.findByNameIgnoreCase("aspect_browser", GuiAspectListObject.class), "Could not find aspect_browser");
		aspectBrowser.onClick = (inst, btn) -> Network.sendToServer(new C2SPacketCrystalBagAspectClick(inst != null ? inst.aspect().getKey() : null, hasShiftDown(), btn));
		aspectBrowser.skipRows = prevScroll;
		aspectBrowser.onPostRender((partialTime, mouse) -> browser_hovered = aspectBrowser.isHoveredOver());
		
		FlowguiHelper.applyTags(root);
		
		resortAspects();
		
		var scroll_area = root.findByNameIgnoreCase("scroll_area");
		if(scroll_area != null)
		{
			var prev = aspectScroll != null ? aspectScroll.getFraction() : Double.NaN;
			aspectScroll = new GuiSliderObject("scroll_bar");
			aspectScroll.size(scroll_area.getUnscaledWidth(), scroll_area.getUnscaledHeight());
			aspectScroll.setVisible(false);
			aspectScroll.onValueChange = this::onAspectScrollMoved;
			scroll_area.addChild(aspectScroll);
			syncAspectScroll();
			if(Double.isFinite(prev))
				aspectScroll.setFractionalValue(prev);
		}
	}
	
	protected int aspectScrollMax()
	{
		if(aspectBrowser == null) return 0;
		int rows = Mth.ceil(aspects.size() / (float) aspectBrowser.cols);
		return Math.max(0, rows - aspectBrowser.rows);
	}
	
	protected void syncAspectScroll()
	{
		if(aspectScroll == null || aspectBrowser == null) return;
		
		int max = aspectScrollMax();
		aspectScroll.setVisible(max > 0);
		// Callback maps the fraction back to skipRows, which is a no-op when already in sync.
		aspectScroll.setFractionalValue(max > 0 ? (double) Math.min(aspectBrowser.skipRows, max) / max : 0.0);
	}
	
	protected void onAspectScrollMoved(double val)
	{
		if(aspectBrowser == null) return;
		
		int max = aspectScrollMax();
		int target = Mth.clamp((int) Math.round(val * max), 0, max);
		
		if(target != aspectBrowser.skipRows)
		{
			aspectBrowser.skipRows = target;
			minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundsTA.CLICKING, 1.1F));
		}
	}
	
	@Override
	public void render(GuiGraphics pose, int mouseX, int mouseY, float partialTime)
	{
		if(getFocused() == null)
			setFocused(root);
		super.render(pose, mouseX, mouseY, partialTime);
	}
	
	@Override
	protected void renderTooltip(GuiGraphics pGuiGraphics, int pX, int pY)
	{
		if(aspectBrowser != null && aspectBrowser.drawTooltip(font, pGuiGraphics, pX, pY, null))
			return;
		super.renderTooltip(pGuiGraphics, pX, pY);
	}
	
	@Override
	public boolean mouseScrolled(double pMouseX, double pMouseY, double pScrollX, double pScrollY)
	{
		if(aspectBrowser != null)
		{
			int pSkip = aspectBrowser.skipRows;
			boolean scrolled = root.mouseScrolled(pMouseX, pMouseY, pScrollX, pScrollY) || super.mouseScrolled(pMouseX, pMouseY, pScrollX, pScrollY);
			if(aspectBrowser.skipRows != pSkip)
			{
				syncAspectScroll();
				return scrolled;
			}
			return scrolled;
		}
		
		return root.mouseScrolled(pMouseX, pMouseY, pScrollX, pScrollY) || super.mouseScrolled(pMouseX, pMouseY, pScrollX, pScrollY);
	}
	
	@Override
	protected void containerTick()
	{
		super.containerTick();
		resortAspects();
	}
	
	protected void resortAspects()
	{
		aspects = ItemCrystalBag.sortRule.sort(getMenu().getAspects());
	}
}