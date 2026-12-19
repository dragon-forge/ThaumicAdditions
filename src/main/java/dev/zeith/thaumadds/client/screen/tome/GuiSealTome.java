package dev.zeith.thaumadds.client.screen.tome;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import dev.zeith.thaumadds.api.seal.*;
import dev.zeith.thaumadds.client.screen.flowgui.GuiAspectListObject;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import org.zeith.hammerlib.client.flowgui.reader.XmlFlowgui;
import org.zeith.hammerlib.client.screen.FlowguiSimpleScreen;

import java.util.*;

@XmlFlowgui("seal_tome")
public class GuiSealTome
		extends FlowguiSimpleScreen
{
	public final List<ExpandedSealCombination> combinations;
	protected final List<GuiAspectListObject> browsers = new ArrayList<>();
	protected final Level level;
	public int viewOffset;
	
	public static long scroll;
	public byte scrollCooldown;
	
	public TomePage left = TomePage.EMPTY;
	public TomePage right = TomePage.EMPTY;
	
	public GuiSealTome(Level level)
	{
		super(Component.empty());
		this.level = level;
		combinations = new ArrayList<>();
		var regs = level.registryAccess();
		for(var v : level.registryAccess().registryOrThrow(SealCombination.REGISTRY_KEY))
			combinations.add(ExpandedSealCombination.expand(regs, v));
//		combinations.addLast(combinations.getFirst());
		updatePages();
	}
	
	public boolean canTurnLeft()
	{
		return viewOffset > 0;
	}
	
	public boolean canTurnRight()
	{
		return viewOffset < combinations.size() - 1;
	}
	
	public void turnLeft()
	{
		viewOffset = Math.clamp(viewOffset - 2, 0, combinations.size() - 1);
		updatePages();
		rebuildWidgets();
	}
	
	public void turnRight()
	{
		viewOffset = Math.clamp(viewOffset + 2, 0, combinations.size() - 1);
		updatePages();
		rebuildWidgets();
	}
	
	@Override
	public void tick()
	{
		super.tick();
		
		viewOffset = Math.clamp(viewOffset, 0, combinations.size() - 1);
		
		if(++scrollCooldown >= 20)
		{
			scrollCooldown = 0;
			++scroll;
			updatePages();
		}
	}
	
	@Override
	protected void init()
	{
		super.init();
		browsers.clear();
		root.visitObjects(o ->
		{
			if(o instanceof GuiAspectListObject g)
				browsers.add(g);
		});
	}
	
	protected void updatePages()
	{
		left = TomePage.create(level, combinations.get(viewOffset), scroll);
		if(viewOffset + 1 < combinations.size()) right = TomePage.create(level, combinations.get(viewOffset + 1), scroll);
		else right = TomePage.EMPTY;
	}
	
	@Override
	public void render(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick)
	{
		super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
		for(GuiAspectListObject sel : browsers)
			if(sel.drawTooltip(font, pGuiGraphics, pMouseX, pMouseY, null))
				return;
	}
	
	@Override
	public boolean mouseScrolled(double pMouseX, double pMouseY, double pScrollX, double pScrollY)
	{
		if(pScrollY > 0)
		{
			if(canTurnLeft())
			{
				turnLeft();
				minecraft.getSoundManager().play(SimpleSoundInstance.forUI(TTSounds.PAGETURN.get(), 1.0F));
			}
		} else if(pScrollY < 0)
		{
			if(canTurnRight())
			{
				turnRight();
				minecraft.getSoundManager().play(SimpleSoundInstance.forUI(TTSounds.PAGETURN.get(), 1.0F));
			}
		}
		
		return true;
	}
	
	@Override
	public boolean isPauseScreen()
	{
		return false;
	}
	
	public static class TomePage
	{
		public static final TomePage EMPTY = new TomePage(AspectList.EMPTY, AspectList.EMPTY, AspectList.EMPTY, Component.empty());
		
		public final AspectList first;
		public final AspectList second;
		public final AspectList third;
		public final Component description;
		
		public TomePage(AspectList first, AspectList second, AspectList third, Component description)
		{
			this.first = first;
			this.second = second;
			this.third = third;
			this.description = description;
		}
		
		public static TomePage create(Level level, ExpandedSealCombination combo, long scroll)
		{
			var syms = combo.symbols();
			FakeSeal fs = new FakeSeal(syms.size(), level);
			AspectList[] list = {AspectList.EMPTY, AspectList.EMPTY, AspectList.EMPTY};
			for(int i = 0; i < syms.size(); i++)
			{
				List<Holder<IAspect>> options = syms.get(i);
				var aspect = options.get((int) (scroll % options.size()));
				fs.setSymbol(i, aspect);
				list[i] = list[i].add(aspect, 1);
			}
			fs.lastCombination = Holder.direct(combo.combo());
			fs.refreshRuntime();
			SealRuntime rt = fs.getRuntime();
			return new TomePage(list[0], list[1], list[2], rt != null ? rt.getSealDescription() : Component.translatable(combo.combo().description()));
		}
	}
}