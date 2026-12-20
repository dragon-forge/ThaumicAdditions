package dev.zeith.thaumadds.client.model;

import com.google.gson.*;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.*;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.RenderTypeGroup;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import org.joml.Vector3f;
import org.zeith.hammerlib.client.model.*;

import java.util.*;
import java.util.function.Function;

@LoadUnbakedGeometry(path = "transforming")
public class UnbakedTransformingModel
		implements IUnbakedGeometry<UnbakedTransformingModel>
{
	protected BlockModel model;
	protected float scale = 1.0F;
	protected Vector3f origin = new Vector3f(0.5F, 0.0F, 0.5F);
	protected Set<Direction> cullFaces = EnumSet.noneOf(Direction.class);
	
	public UnbakedTransformingModel(JsonObject obj, JsonDeserializationContext context)
	{
		model = Objects.requireNonNull(context.deserialize(obj.get("model"), BlockModel.class), "model");
		if(obj.has("scale")) scale = obj.get("scale").getAsFloat();
		if(obj.has("origin"))
		{
			JsonArray pivot = obj.getAsJsonArray("origin");
			if(pivot.size() != 3) throw new JsonParseException("'origin' must be a three-number array [x, y, z]");
			origin = new Vector3f(pivot.get(0).getAsFloat(), pivot.get(1).getAsFloat(), pivot.get(2).getAsFloat());
		}
		if(obj.has("cull_faces"))
		{
			for(JsonElement entry : obj.getAsJsonArray("cull_faces"))
			{
				Direction direction = Direction.byName(entry.getAsString());
				if(direction == null) throw new JsonParseException("Unknown direction in 'cull_faces': " + entry.getAsString());
				cullFaces.add(direction);
			}
		}
	}
	
	@Override
	public void resolveParents(Function<ResourceLocation, UnbakedModel> modelGetter, IGeometryBakingContext context)
	{
		model.resolveParents(modelGetter);
	}
	
	@Override
	public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState, ItemOverrides overrides)
	{
		BakedModel baked = model.bake(baker, model, spriteGetter, modelState, context.isGui3d());
		ResourceLocation renderTypeHint = context.getRenderTypeHint();
		RenderTypeGroup renderTypes = renderTypeHint != null ? context.getRenderType(renderTypeHint) : null;
		Set<Direction> transformedCullFaces = EnumSet.noneOf(Direction.class);
		for(Direction face : cullFaces)
		{
			var rot = Direction.rotate(modelState.getRotation().getMatrix(), face);
			if(rot.getAxis().isVertical()) rot = rot.getOpposite();
			transformedCullFaces.add(rot);
		}
		return new ScaledBakedModel(baked, scale, origin, renderTypes, transformedCullFaces);
	}
}