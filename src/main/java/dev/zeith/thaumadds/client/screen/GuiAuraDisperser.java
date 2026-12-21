package dev.zeith.thaumadds.client.screen;

import dev.zeith.thaumadds.client.screen.flowgui.FlowguiHelper;
import dev.zeith.thaumadds.content.container.ContainerAuraDisperser;
import dev.zeith.thaumadds.content.tile.TileAuraDisperser;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.*;
import net.minecraft.world.entity.player.Inventory;
import org.zeith.hammerlib.client.flowgui.reader.XmlFlowgui;
import org.zeith.hammerlib.client.screen.FlowguiScreen;
import org.zeith.hammerlib.util.colors.ColorHelper;

@XmlFlowgui("aura_disperser")
public class GuiAuraDisperser
		extends FlowguiScreen<ContainerAuraDisperser>
{
	TileAuraDisperser tile;
	public float fill;
	public float shift;
	public int tint;
	
	public int prevUses;
	public int hit;
	public int prevHit;
	
	public GuiAuraDisperser(ContainerAuraDisperser ctr, Inventory playerInv, Component name)
	{
		super(ctr, playerInv, name);
		tile = ctr.getTile();
	}
	
	@Override
	protected void init()
	{
		super.init();
		FlowguiHelper.applyTags(root);
	}
	
	@Override
	protected void containerTick()
	{
		super.containerTick();
		int uses = menu.getUses();
		if(uses != prevUses)
		{
			if(uses < prevUses) prevHit = hit = 8;
			prevUses = uses;
		}
		prevHit = hit;
		if(hit > 0)
			--hit;
	}
	
	@Override
	public void render(GuiGraphics pose, int mouseX, int mouseY, float partialTime)
	{
		float usesLeft = Math.max(0.0F,
				menu.getUses() - Math.min(1.0F,
						(menu.getCooldown() - partialTime) / TileAuraDisperser.USE_INTERVAL
				)
		);
		
		fill = Mth.clamp(usesLeft / (float) TileAuraDisperser.USES_PER_SALT, 0.0F, 1.0F);
		shift = (tile.ticksExisted + partialTime) % 256;
		
		int rgb = tile.aspectColor;
		int red = ColorHelper.interpolate(rgb, 0xFF0000, 0.5F);
		float hit = prevHit + (this.hit - prevHit) * partialTime;
		if(hit > 6) rgb = ColorHelper.interpolate(rgb, red, 1 - (hit - 6) / 2.0F);
		else if(hit > 0) rgb = ColorHelper.interpolate(rgb, red, hit / 6.0F);
		tint = FastColor.ARGB32.opaque(rgb);
		
		super.render(pose, mouseX, mouseY, partialTime);
	}
}