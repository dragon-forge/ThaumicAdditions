package dev.zeith.thaumadds.client.screen.flowgui;

import com.leclowndu93150.thaumaturge.registry.TTSounds;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.content.container.ContainerEssentiaPistol;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.zeith.hammerlib.client.flowgui.*;
import org.zeith.hammerlib.util.colors.ColorHelper;
import org.zeith.hammerlib.util.math.Point;

public class GuiEssentiaMeterObject
		extends GuiObject
{
	public static final int MAX_PAYLOAD = 32;
	
	private static final ResourceLocation TEX = InfoTA.tx("gui/essentia_pistol");
	
	private final ContainerEssentiaPistol menu;
	
	public int hoverAmount = -1;
	public float hoverFraction = -1.0F;
	
	public GuiEssentiaMeterObject(String name, ContainerEssentiaPistol menu)
	{
		super(name);
		this.menu = menu;
	}
	
	private static int colorFor(float fraction, int alphaShift)
	{
		return (alphaShift << 24) | Mth.hsvToRgb(fraction / 3.0F, 1.0F, 1.0F);
	}
	
	@Override
	protected void render(Graphics gfx, MousePos pos)
	{
		int height = Math.round(this.height);
		float fill = Mth.clamp(menu.getVisPayload() / (float) MAX_PAYLOAD, 0.0F, 1.0F);
		
		if(pos.isMouseWithin(this))
		{
			hoverFraction = Mth.clamp(1.0F - pos.relY() / height, 0.0F, 1.0F);
			hoverAmount = Math.clamp(Math.round(MAX_PAYLOAD * hoverFraction), 1, 32);
		} else
		{
			hoverFraction = -1.0F;
			hoverAmount = -1;
		}
		
		float time = (System.currentTimeMillis() % 12800L / 12800.0F) * 256.0F;
		
		int fh = Math.round(fill * height);
		if(fh > 0)
		{
			RenderSystem.enableBlend();
			int f = colorFor(fill, 255);
			float r = ColorHelper.getRed(f), g = ColorHelper.getGreen(f), b = ColorHelper.getBlue(f);
			gfx.setColor(r, g, b, 1.0F);
			gfx.blit(TEX, 2, height - fh, 176, height - fh, 8, fh);
			gfx.blit(TEX, 2, height - fh, 0, 248, time, 8, fh, 256, 256);
		}
		
		int hh = Math.round(Math.max(0.0F, hoverFraction) * height);
		if(hoverAmount >= 0 && hh > 0)
		{
			RenderSystem.enableBlend();
			int f = colorFor(Math.max(0.0F, hoverFraction), 30);
			float r = ColorHelper.getRed(f), g = ColorHelper.getGreen(f), b = ColorHelper.getBlue(f);
			gfx.setColor(r, g, b, 30.0F / 255.0F);
			gfx.blit(TEX, 2, height - hh, 176, height - hh, 8, hh);
			gfx.blit(TEX, 2, height - hh, 0, 248, time, 8, hh, 256, 256);
		}
		
		gfx.setColor(1.0F, 1.0F, 1.0F, 1.0F);
	}
	
	@Override
	protected boolean onMouseClicked(Point globalMousePos, MousePos pos, int button, boolean fake)
	{
		if(button == 0 && pos.isMouseWithin(this))
		{
			float hov = Mth.clamp(1.0F - pos.relY() / height, 0.0F, 1.0F);
			int amt = Math.clamp(Math.round(MAX_PAYLOAD * hov), 1, 32);
			
			Minecraft.getInstance().gameMode.handleInventoryButtonClick(menu.containerId, amt);
			Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(TTSounds.TOOL, 1.0F));
			
			return true;
		}
		
		return false;
	}
}