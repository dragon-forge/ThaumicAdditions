package dev.zeith.thaumadds.client.screen.tome;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import com.mojang.blaze3d.platform.InputConstants;
import dev.zeith.thaumadds.api.seal.SealCombination;
import dev.zeith.thaumadds.client.screen.flowgui.GuiAspectListObject;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import org.zeith.hammerlib.client.flowgui.GuiObject;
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
	public static int viewOffset;
	protected int soundCooldown;
	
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
		
		combinations.sort((a, b) ->
		{
			var sa = a.symbols();
			var sb = b.symbols();
			int c = Integer.compare(sa.size(), sb.size());
			if(c != 0) return c;
			for(int i = 0; i < sa.size(); i++)
			{
				c = compareSlot(sa.get(i), sb.get(i));
				if(c != 0) return c;
			}
			return 0;
		});
	}
	
	public GuiSealTome select(SealCombination combination)
	{
		if(combination == null) return this;
		for(int i = 0; i < combinations.size(); i++)
		{
			var ec = combinations.get(i);
			if(ec.combo() == combination)
			{
				viewOffset = i - i % 2;
				return this;
			}
		}
		return this;
	}
	
	private static int compareSlot(List<Holder<IAspect>> a, List<Holder<IAspect>> b)
	{
		var ha = bestOption(a);
		var hb = bestOption(b);
		boolean pa = ha.value().isPrimal();
		boolean pb = hb.value().isPrimal();
		if(pa != pb) return pa ? -1 : 1;
		return ha.value().tag().compareTo(hb.value().tag());
	}
	
	private static Holder<IAspect> bestOption(List<Holder<IAspect>> options)
	{
		Holder<IAspect> best = null;
		for(Holder<IAspect> h : options)
			if(best == null || (best.value().isPrimal() != h.value().isPrimal() ? h.value().isPrimal() : h.value().tag().compareTo(best.value().tag()) < 0))
				best = h;
		return best;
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
		rebuildWidgets();
	}
	
	public void turnRight()
	{
		viewOffset = Math.clamp(viewOffset + 2, 0, combinations.size() - 1);
		rebuildWidgets();
	}
	
	@Override
	protected void init()
	{
		updatePages();
		
		super.init();
		browsers.clear();
		root.visitObjects(o ->
		{
			if(o instanceof GuiAspectListObject g)
				browsers.add(g);
		});
		
		GuiObject leftAspects = root.findByNameIgnoreCase("left_aspects");
		if(leftAspects != null)
		{
			leftAspects.sizeContainChildren();
			leftAspects.centerInParent();
		}
		
		GuiObject rightAspects = root.findByNameIgnoreCase("right_aspects");
		if(rightAspects != null)
		{
			rightAspects.sizeContainChildren();
			rightAspects.centerInParent();
		}
	}
	
	@Override
	public void tick()
	{
		super.tick();
		
		if(soundCooldown > 0)
			--soundCooldown;
		
		viewOffset = Math.clamp(viewOffset, 0, combinations.size() - 1);
		
		if(++scrollCooldown >= 20)
		{
			scrollCooldown = 0;
			++scroll;
			updatePages();
		}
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
	public boolean keyPressed(int pKeyCode, int pScanCode, int pModifiers)
	{
		InputConstants.Key mouseKey = InputConstants.getKey(pKeyCode, pScanCode);
		if(super.keyPressed(pKeyCode, pScanCode, pModifiers))
		{
			return true;
		} else if(this.minecraft.options.keyInventory.isActiveAndMatches(mouseKey))
		{
			this.onClose();
			return true;
		}
		return false;
	}
	
	@Override
	public boolean mouseScrolled(double pMouseX, double pMouseY, double pScrollX, double pScrollY)
	{
		if(pScrollY > 0)
		{
			if(canTurnLeft())
			{
				turnLeft();
				if(soundCooldown <= 0)
				{
					minecraft.getSoundManager().play(SimpleSoundInstance.forUI(TTSounds.PAGETURN.get(), 1.0F));
					soundCooldown = 3;
				}
			}
		} else if(pScrollY < 0)
		{
			if(canTurnRight())
			{
				turnRight();
				if(soundCooldown <= 0)
				{
					minecraft.getSoundManager().play(SimpleSoundInstance.forUI(TTSounds.PAGETURN.get(), 1.0F));
					soundCooldown = 3;
				}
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
		public static final TomePage EMPTY = new TomePage(AspectList.EMPTY, AspectList.EMPTY, AspectList.EMPTY, 0, Component.empty());
		
		public final AspectList first;
		public final AspectList second;
		public final AspectList third;
		public final int count;
		public final Component description;
		
		public TomePage(AspectList first, AspectList second, AspectList third, int count, Component description)
		{
			this.first = first;
			this.second = second;
			this.third = third;
			this.count = count;
			this.description = description;
		}
		
		public static TomePage create(Level level, ExpandedSealCombination combo, long scroll)
		{
			var syms = combo.symbols();
//			FakeSeal fs = new FakeSeal(syms.size(), level);
			AspectList[] list = {AspectList.EMPTY, AspectList.EMPTY, AspectList.EMPTY};
			int count = 0;
			for(int i = 0; i < syms.size(); i++)
			{
				List<Holder<IAspect>> options = syms.get(i);
				var aspect = options.get((int) (scroll % options.size()));
//				fs.setSymbol(i, aspect);
				list[i] = list[i].add(aspect, 1);
				++count;
			}
//			fs.lastCombination = Holder.direct(combo.combo());
//			fs.refreshRuntime();
//			SealRuntime rt = fs.getRuntime();
			return new TomePage(list[0], list[1], list[2], count, Component.translatable(combo.combo().tomeDescription()));
		}
	}
}