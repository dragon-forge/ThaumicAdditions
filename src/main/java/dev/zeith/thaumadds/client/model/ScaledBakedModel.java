package dev.zeith.thaumadds.client.model;

import com.mojang.math.Transformation;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.*;
import net.neoforged.neoforge.client.model.QuadTransformers;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

public record ScaledBakedModel(
		BakedModel parent,
		float scale,
		Vector3f origin,
		RenderTypeGroup renderTypeGroup,
		Set<Direction> cullFaces,
		Map<Direction, List<BakedQuad>> quadsByDirection,
		AtomicReference<List<BakedQuad>> unculledQuads,
		AtomicReference<Map<Direction, List<BakedQuad>>> promotedQuads
)
		implements BakedModel
{
	public ScaledBakedModel(BakedModel parent, float scale, Vector3f origin, RenderTypeGroup renderTypeGroup, Set<Direction> cullFaces)
	{
		this(parent, scale, new Vector3f(origin), renderTypeGroup, Set.copyOf(cullFaces), new ConcurrentHashMap<>(), new AtomicReference<>(), new AtomicReference<>());
	}
	
	@Override
	public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction direction, RandomSource random)
	{
		if(direction == null)
		{
			ensureUnculledPartition(state, random);
			return unculledQuads.get();
		}
		return quadsByDirection.computeIfAbsent(direction, face ->
				{
					List<BakedQuad> directional = new ArrayList<>(transform(parent.getQuads(state, face, random)));
					if(cullFaces.contains(face))
					{
						ensureUnculledPartition(state, random);
						directional.addAll(promotedQuads.get().getOrDefault(face, List.of()));
					}
					return List.copyOf(directional);
				}
		);
	}
	
	private void ensureUnculledPartition(@Nullable BlockState state, RandomSource random)
	{
		if(unculledQuads.get() != null) return;
		synchronized(unculledQuads)
		{
			if(unculledQuads.get() != null) return;
			List<BakedQuad> remaining = new ArrayList<>();
			Map<Direction, List<BakedQuad>> promoted = new EnumMap<>(Direction.class);
			for(BakedQuad quad : parent.getQuads(state, null, random))
			{
				Direction face = quad.getDirection();
				if(cullFaces.contains(face)) promoted.computeIfAbsent(face, ignored -> new ArrayList<>()).add(quad);
				else remaining.add(quad);
			}
			Map<Direction, List<BakedQuad>> transformed = new EnumMap<>(Direction.class);
			promoted.forEach((face, quads) -> transformed.put(face, transform(quads)));
			promotedQuads.set(Map.copyOf(transformed));
			unculledQuads.set(transform(remaining));
		}
	}
	
	private List<BakedQuad> transform(List<BakedQuad> source)
	{
		if(scale == 1.0F) return List.copyOf(source);
		Vector3f shift = new Vector3f(origin).mul(1.0F - scale);
		Transformation transform = new Transformation(shift, null, new Vector3f(scale), null);
		return QuadTransformers.applying(transform).process(source);
	}
	
	@Override
	public boolean useAmbientOcclusion()
	{
		return parent.useAmbientOcclusion();
	}
	
	@Override
	public boolean isGui3d()
	{
		return parent.isGui3d();
	}
	
	@Override
	public boolean usesBlockLight()
	{
		return parent.usesBlockLight();
	}
	
	@Override
	public boolean isCustomRenderer()
	{
		return parent.isCustomRenderer();
	}
	
	@Override
	public TextureAtlasSprite getParticleIcon()
	{
		return parent.getParticleIcon();
	}
	
	@Override
	public ItemTransforms getTransforms()
	{
		return parent.getTransforms();
	}
	
	@Override
	public ItemOverrides getOverrides()
	{
		return parent.getOverrides();
	}
	
	@Override
	public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data)
	{
		return renderTypeGroup == null || renderTypeGroup.isEmpty()
		       ? parent.getRenderTypes(state, random, data)
		       : ChunkRenderTypeSet.of(renderTypeGroup.block());
	}
	
	@Override
	public List<RenderType> getRenderTypes(ItemStack stack, boolean fabulous)
	{
		if(renderTypeGroup == null || renderTypeGroup.isEmpty()) return parent.getRenderTypes(stack, fabulous);
		return List.of(fabulous ? renderTypeGroup.entityFabulous() : renderTypeGroup.entity());
	}
}