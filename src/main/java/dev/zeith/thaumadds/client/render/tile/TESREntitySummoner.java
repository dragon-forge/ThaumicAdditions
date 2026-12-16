package dev.zeith.thaumadds.client.render.tile;

import com.leclowndu93150.thaumaturge.client.render.TTRenderTypes;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.client.render.HypercubeRenderer;
import dev.zeith.thaumadds.content.tile.TileEntitySummoner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.SpawnerRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.zeith.hammerlib.client.render.tile.IBESR;

public class TESREntitySummoner
		implements IBESR<TileEntitySummoner>
{
	private static final ResourceLocation HYPERCUBE_TEXTURE = InfoTA.tx("gui/gui_research_back_over");
	protected final EntityRenderDispatcher entityRenderer;
	
	public TESREntitySummoner()
	{
		this.entityRenderer = Minecraft.getInstance().getEntityRenderDispatcher();
	}
	
	@Override
	public void render(TileEntitySummoner entity, float partial, PoseStack pose, MultiBufferSource buf, int lighting, int overlay)
	{
		Entity displayEntity = entity.getCachedEntity();
		if(displayEntity != null)
		{
			var spin = entity.getSpin(partial);
			SpawnerRenderer.renderEntityInSpawner(0.0F, pose, buf, lighting, displayEntity, entityRenderer, spin, spin);
		}
		
		pose.translate(0.5F, 0.5F, 0.5F);
		pose.scale(0.45F, 0.45F, 0.45F);
		
		float time = (entity.ticksExisted + partial) / 10.0F;
		
		var buffer = buf.getBuffer(TTRenderTypes.fxAlphaAdditiveBlurred(HYPERCUBE_TEXTURE));
		HypercubeRenderer.render(
				buffer,
				pose,
				0.5F,
				new float[] {
						time * 0.3F,  // XY
						time * 0.2F,  // XZ
						time * 0.4F,  // XW
						time * 0.15F, // YZ
						time * 0.25F, // YW
						time * 0.1F   // ZW
				},
				2.0F,
				0, 0, 1, 1,
				0xFFFFFFFF,
				lighting,
				overlay
		);
	}
}