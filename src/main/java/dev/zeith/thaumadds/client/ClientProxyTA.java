package dev.zeith.thaumadds.client;

import com.leclowndu93150.thaumaturge.client.model.JarItemSpecialRenderer;
import dev.zeith.thaumadds.*;
import dev.zeith.thaumadds.api.tile.ITintedTile;
import dev.zeith.thaumadds.client.color.*;
import dev.zeith.thaumadds.client.dev.DevResourcePack;
import dev.zeith.thaumadds.client.particle.*;
import dev.zeith.thaumadds.client.render.entity.RendererChester;
import dev.zeith.thaumadds.client.render.item.*;
import dev.zeith.thaumadds.client.screen.tooltip.ClientTooltipAspectGrid;
import dev.zeith.thaumadds.client.screen.*;
import dev.zeith.thaumadds.compat.hammerlib.block.BlockLightContainer;
import dev.zeith.thaumadds.content.block.BlockArcaneCake;
import dev.zeith.thaumadds.content.item.ItemVisSalt;
import dev.zeith.thaumadds.content.tooltip.TooltipAspectGrid;
import dev.zeith.thaumadds.init.*;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import org.zeith.hammerlib.api.proxy.IClientProxy;
import org.zeith.hammerlib.client.adapter.ResourcePackAdapter;
import org.zeith.hammerlib.util.mcf.ModHelper;

public class ClientProxyTA
		extends CommonProxyTA
		implements IClientProxy
{
	@Override
	public void setup(IEventBus modBus)
	{
		super.setup(modBus);
		
		modBus.addListener(this::itemColors);
		modBus.addListener(this::blockColors);
		modBus.addListener(this::registerItemExts);
		modBus.addListener(this::registerGuis);
		modBus.addListener(this::registerTooltip);
		modBus.addListener(this::registerEntityRenderers);
		modBus.addListener(this::registerParticleProviders);
		modBus.addListener(this::registerAtlases);
		NeoForge.EVENT_BUS.addListener(this::reloadTags);
		
		if(ModHelper.inDev())
		{
			var devPack = DevResourcePack.create();
			if(devPack != null)
			{
				ResourcePackAdapter.registerResourcePack(devPack);
				ThaumicAdditions.log.info("ThaumicAdditions dev resource pack has been registered.");
			} else
				ThaumicAdditions.log.error("Failed to locate src/main/resources/");
		}
	}
	
	private void registerAtlases(RegisterMaterialAtlasesEvent e)
	{
		e.register(SheetsTA.SHADOW_ENCHANTMENT_ATLAS, InfoTA.id("shadow_enchantments"));
	}
	
	private void registerParticleProviders(RegisterParticleProvidersEvent e)
	{
		e.registerSpriteSet(ParticlesTA.AURA_DISPERSER, ParticleAuraDisperser.Provider::new);
		e.registerSpriteSet(ParticlesTA.ESSENTIA_SHOT, ParticleEssentiaShot.Provider::new);
		e.registerSpecial(ParticlesTA.TINTED_ITEM_CRACK, new ParticleProviderTintedItem());
	}
	
	private void registerTooltip(RegisterClientTooltipComponentFactoriesEvent e)
	{
		e.register(TooltipAspectGrid.class, ClientTooltipAspectGrid::of);
	}
	
	private void registerGuis(RegisterMenuScreensEvent e)
	{
		e.register(ContainerTypesTA.CRYSTAL_BAG, GuiCrystalBag::new);
		e.register(ContainerTypesTA.ESSENTIA_PISTOL, GuiEssentiaPistol::new);
		e.register(ContainerTypesTA.VOID_ANVIL, GuiVoidAnvil::new);
		e.register(ContainerTypesTA.CHESTER, GuiChester::new);
	}
	
	private void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers e)
	{
		e.registerEntityRenderer(EntitiesTA.CHESTER, RendererChester::new);
		e.registerEntityRenderer(EntitiesTA.ESSENTIA_SHOT, NoopRenderer::new);
	}
	
	private void reloadTags(TagsUpdatedEvent e)
	{
		if(e.getUpdateCause() == TagsUpdatedEvent.UpdateCause.CLIENT_PACKET_RECEIVED)
		{
			BlockLightContainer.resetAll();
		}
	}
	
	private void registerItemExts(RegisterClientExtensionsEvent e)
	{
		e.registerItem(new ExtBEWLR(JarItemSpecialRenderer::new),
				BlocksTA.BRASS_JAR.asItem(), BlocksTA.THAUMIUM_JAR.asItem(), BlocksTA.ELDRITCH_JAR.asItem(),
				BlocksTA.MITHRILLIUM_JAR.asItem(), BlocksTA.ADAMINITE_JAR.asItem(), BlocksTA.MITHMINITE_JAR.asItem()
		);
		
		e.registerItem(new ExtBEWLR(ISTEREssentiaPistol::new), ItemsTA.ESSENTIA_PISTOL);
	}
	
	private void itemColors(RegisterColorHandlersEvent.Item e)
	{
		CrystalAspectTint aspect = new CrystalAspectTint();
		e.register(aspect, BlocksTA.CRYSTAL_BLOCK, BlocksTA.CRYSTAL_LAMP, ItemsTA.VIS_POD);
		e.register(new SecondLayerAspectTint(), ItemsTA.VIS_SEEDS);
		
		e.register(ItemVisSalt::getItemColor, ItemsTA.VIS_SALT);
		e.register(BlockArcaneCake::getCakeColor, BlocksTA.ARCANE_CAKE);
	}
	
	private void blockColors(RegisterColorHandlersEvent.Block e)
	{
		BlockColor tintedTile = (pState, pLevel, pPos, pTintIndex) ->
		{
			if(pLevel.getBlockEntity(pPos) instanceof ITintedTile tcb)
				return tcb.getTint(pTintIndex);
			return 0xFFFFFFFF;
		};
		
		e.register(tintedTile, BlocksTA.CRYSTAL_BLOCK, BlocksTA.VIS_CROP, BlocksTA.ARCANE_CAKE, BlocksTA.CRYSTAL_LAMP);
	}
}