package dev.zeith.thaumadds.client.screen;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.zeith.lzvm.molang.compiler.libs.MoLangEasing;
import dev.zeith.thaumadds.client.render.hud.SealGlobeHudOverlay;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;
import org.zeith.hammerlib.util.colors.ColorHelper;

import java.util.List;

public class GuiSealGlobe
		extends Screen
{
	public static final int TRANSITION_TIME = 5;
	public List<Holder<IAspect>> shownAspects = List.of();
	public int maxVisible = 0;
	public Component description = Component.empty();
	
	protected int openTicks;
	protected boolean isClosing;
	protected float bgAlpha;
	
	public GuiSealGlobe()
	{
		super(Component.empty());
	}
	
	public GuiSealGlobe setup(List<Holder<IAspect>> shownAspects, int maxVisible, Component description)
	{
		this.shownAspects = shownAspects;
		this.maxVisible = maxVisible;
		this.description = description;
		return this;
	}
	
	public Holder<IAspect> getAspect(int index)
	{
		return index >= 0 && index < this.shownAspects.size() ? this.shownAspects.get(index) : null;
	}
	
	@Override
	public void tick()
	{
		if(isClosing)
		{
			if(openTicks > 0)
			{
				openTicks--;
			} else this.onClose();
		} else if(openTicks < TRANSITION_TIME) ++openTicks;
	}
	
	@Override
	public void render(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick)
	{
		pPartialTick = minecraft.getTimer().getGameTimeDeltaPartialTick(true);
		float interp = Math.clamp(openTicks + (isClosing ? -pPartialTick : pPartialTick), 0, TRANSITION_TIME) / TRANSITION_TIME;
		interp = (float) MoLangEasing.easeInOutCirc(0, 1, interp);
		bgAlpha = interp;
		super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
		
		var pose = pGuiGraphics.pose();
		pose.pushPose();
		
		var lines = font.split(description, width / 2);
		
		int contentHeight = 4 * 16 + lines.size() * font.lineHeight + 7;
		pose.translate(width / 2, (height - contentHeight) / 2, 0);
//		pGuiGraphics.fill(-100, 0, 100, contentHeight, 0xFFFFFFFF);
		
		int y = -font.lineHeight;
		int color = ColorHelper.packARGB(Math.clamp(interp, 0.1F, 1.0F), 1.0F, 1.0F, 1.0F);
		
		var prev = pose.last().pose();
		pose.pushPose();
		{
			var lp = SealGlobeHudOverlay.lastPose;
			if(lp != null)
			{
				pose.setIdentity();
				if(lp != null)
				{
					lp = lp.scale(0.01F, new Matrix4f());
					pose.mulPose(lp.lerp(prev, interp, new Matrix4f()));
				}
			}
			for(FormattedCharSequence ln : lines)
				pGuiGraphics.drawString(font, ln, font.width(ln) / -2, y += font.lineHeight, color);
		}
		pose.popPose();
		
		pose.translate(0, y + 16, 0);
		pose.scale(4, 4, 4);
		prev = pose.last().pose();
		pose.pushPose();
		{
			var lp = SealGlobeHudOverlay.lastPose;
			if(lp != null)
			{
				pose.setIdentity();
				pose.mulPose(lp.lerp(prev, interp, new Matrix4f()));
			}
			SealGlobeHudOverlay.drawSealSymbols(pGuiGraphics, maxVisible, this::getAspect, 1.0F);
		}
		pose.popPose();
		
		pose.popPose();
	}
	
	@Override
	protected void renderBlurredBackground(float pPartialTick)
	{
	}
	
	@Override
	protected void renderMenuBackground(GuiGraphics pGuiGraphics, int pX, int pY, int pWidth, int pHeight)
	{
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, bgAlpha);
		super.renderMenuBackground(pGuiGraphics, pX, pY, pWidth, pHeight);
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
	}
	
	@Override
	public boolean isPauseScreen()
	{
		return false;
	}
	
	@Override
	public boolean keyPressed(int pKeyCode, int pScanCode, int pModifiers)
	{
		InputConstants.Key key = InputConstants.getKey(pKeyCode, pScanCode);
		if(this.minecraft.options.keyInventory.isActiveAndMatches(key) || (pKeyCode == 256 && this.shouldCloseOnEsc()))
		{
			isClosing = true;
			return true;
		}
		return super.keyPressed(pKeyCode, pScanCode, pModifiers);
	}
}