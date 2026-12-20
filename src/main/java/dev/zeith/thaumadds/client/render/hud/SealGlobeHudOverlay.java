package dev.zeith.thaumadds.client.render.hud;

import com.leclowndu93150.thaumaturge.api.aspect.IAspect;
import com.leclowndu93150.thaumaturge.client.render.aspect.AspectTagRenderer;
import dev.zeith.lzvm.molang.compiler.libs.MoLangEasing;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.client.screen.GuiSealGlobe;
import dev.zeith.thaumadds.content.item.armor.effect.base.ArmorEffectManager;
import dev.zeith.thaumadds.init.*;
import it.unimi.dsi.fastutil.ints.Int2ObjectFunction;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4fc;
import org.zeith.hammerlib.annotations.RequireStencil;
import org.zeith.hammerlib.client.utils.GLStencil;

import java.lang.ref.WeakReference;

@RequireStencil
public class SealGlobeHudOverlay
		implements LayeredDraw.Layer
{
	public static final Material SEAL_GLOBE_ICON = new Material(InventoryMenu.BLOCK_ATLAS, InfoTA.id("item/misc/seal_globe"));
	public static final int APPEAR_DURATION = 10;
	public static Matrix4fc lastPose;
	
	static final WeakReference<ISealEntity> EMPTY = new WeakReference<>(null);
	
	boolean isVisible;
	int visTickDir, visibilityTicks;
	WeakReference<ISealEntity> lastGoodSeal = EMPTY;
	
	public SealGlobeHudOverlay()
	{
		NeoForge.EVENT_BUS.register(this);
	}
	
	public static boolean isVisibleTo(Player player)
	{
		return isGlobe(player.getMainHandItem())
				|| isGlobe(player.getOffhandItem())
				|| ArmorEffectManager.isWearingAny(player, ArmorEffectsTA.SEAL_GLOBE_UPGRADE);
	}
	
	public static boolean isGlobe(ItemStack stack)
	{
		return stack.is(ItemsTA.SEAL_GLOBE);
	}
	
	@SubscribeEvent
	public void clientTick(ClientTickEvent.Pre e)
	{
		var mc = Minecraft.getInstance();
		var pl = mc.player;
		if(pl != null && isVisibleTo(pl))
			isVisible = mc.hitResult instanceof BlockHitResult bhr && mc.level != null && mc.level.getBlockEntity(bhr.getBlockPos()) instanceof ISealEntity;
		else
		{
			isVisible = false;
			visibilityTicks = 0;
		}
		visTickDir = isVisible ? 1 : -1;
		visibilityTicks = Math.clamp(visibilityTicks + visTickDir, 0, APPEAR_DURATION);
	}
	
	@Override
	public void render(GuiGraphics gfx, DeltaTracker pDeltaTracker)
	{
		float appear = Math.clamp(visibilityTicks + visTickDir * pDeltaTracker.getGameTimeDeltaPartialTick(true), 0, APPEAR_DURATION) / APPEAR_DURATION;
		
		if(!isVisible && appear <= 0)
			return;
		
		var mc = Minecraft.getInstance();
		if(mc.hitResult instanceof BlockHitResult bhr && mc.level.getBlockEntity(bhr.getBlockPos()) instanceof ISealEntity seal)
			lastGoodSeal = new WeakReference<>(seal);
		
		var gui = mc.gui;
		
		var pose = gfx.pose();
		pose.pushPose();
		
		appear = (float) MoLangEasing.easeInOutElastic(0, 1, appear);
		float offset = (1.0F - appear) * 12.0F;
		gui.rightHeight += 16 - Math.round(offset);
		
		pose.translate(gfx.guiWidth() / 2 + 50, gfx.guiHeight() - gui.rightHeight + 9, -350);
		lastPose = pose.last().pose();
		
		if(mc.level != null && appear > 0.0F && !(mc.screen instanceof GuiSealGlobe))
		{
			ISealEntity seal = lastGoodSeal.get();
			if(seal != null)
			{
//				gfx.fill(0, 0, ourWidth, 16, FastColor.ARGB32.color(Math.round(appear * 255.0F), 0xFFFFFF));
				drawSealSymbols(gfx, seal.maxSymbols(), i -> seal.getSymbol(i).orElse(null), appear);
			}
		} else lastGoodSeal = EMPTY;
		
		pose.popPose();
	}
	
	public static void drawSealSymbols(GuiGraphics gui, final int symbols, Int2ObjectFunction<Holder<IAspect>> aspects, float appear)
	{
		var pose = gui.pose();
		
		int ourWidth = symbols * 17;
		pose.pushPose();
		pose.translate(-ourWidth / 2, 0, 0);
		
		try(var stencil = GLStencil.of())
		{
			var sprite = SEAL_GLOBE_ICON.sprite();
			
			gui.setColor(1.0F, 1.0F, 1.0F, appear);
			for(int i = 0; i < symbols; i++)
				gui.blit(i * 17, 0, 0, 16, 16, sprite);
			gui.setColor(1.0F, 1.0F, 1.0F, 1.0F);
			
			stencil.populateStencil(gui, gfx ->
					{
						for(int i = 0; i < symbols; i++)
							gfx.blit(i * 17, 0, 0, 16, 16, sprite);
					}
			);
			
			var font = Minecraft.getInstance().font;
			stencil.renderWithStencil(() ->
			{
				for(int i = 0; i < symbols; i++)
				{
					var h = aspects.get(i);
					if(h != null)
						AspectTagRenderer.render(gui, font, i * 17, 0, h, 0, 0, 0, AspectTagRenderer.BlendMode.ALPHA, appear, false);
//					else AspectTagRenderer.renderMissingChip(gui, i * 20, 1);
				}
				gui.flush();
			});
		} finally
		{
			pose.popPose();
		}
	}
}