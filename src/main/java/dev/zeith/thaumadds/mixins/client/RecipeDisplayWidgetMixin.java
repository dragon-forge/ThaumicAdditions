package dev.zeith.thaumadds.mixins.client;

import com.leclowndu93150.thaumaturge.api.recipe.Blueprint;
import com.leclowndu93150.thaumaturge.client.render.research.RecipeDisplayWidget;
import dev.zeith.thaumadds.content.recipe.BlueprintRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

import java.util.List;

@Mixin(RecipeDisplayWidget.class)
public class RecipeDisplayWidgetMixin
{
	@Shadow
	@Final
	private static int OUTPUT_OFFSET_X;
	
	@Shadow
	@Final
	private static int OUTPUT_OFFSET_Y;
	
	@Shadow
	@Final
	private static float CONSTRUCT_PREVIEW_CENTER_Y;
	
	@Shadow
	@Final
	private static float CONSTRUCT_PREVIEW_MAX_WIDTH;
	
	@Shadow
	@Final
	private static float CONSTRUCT_PREVIEW_MAX_HEIGHT;
	
	@Shadow
	@Final
	private static float CONSTRUCT_PREVIEW_MAX_SCALE;
	
	@Shadow
	@Final
	private static int CONSTRUCT_INGREDIENT_X;
	
	@Shadow
	@Final
	private static int CONSTRUCT_INGREDIENT_STRIDE;
	
	@Shadow
	@Final
	private static int CONSTRUCT_INGREDIENT_Y;
	
	@Shadow
	@Final
	public static int CENTER_OFFSET;
	
	@Shadow
	public static void renderDisplayItem(GuiGraphics graphics, ItemStack stack, int x, int y) {throw new UnsupportedOperationException("Implemented via mixin");}
	
	@Shadow
	private static void drawBlueprintPreview(GuiGraphics graphics, float centerX, float centerY, ResourceLocation blueprintId, float maxWidth, float maxHeight, float maxScale, float rotation) {throw new UnsupportedOperationException("Implemented via mixin");}
	
	@Shadow
	@Nullable
	private static Blueprint lookupBlueprint(ResourceLocation blueprintId) {throw new UnsupportedOperationException("Implemented via mixin");}
	
	@Shadow
	private static float rotationForPreview(float rotation) {throw new UnsupportedOperationException("Implemented via mixin");}
	
	@Shadow
	public static void renderLayerControls(GuiGraphics graphics, int cx, int cy, int visibleLayer, int layerCount) {throw new UnsupportedOperationException("Implemented via mixin");}
	
	@Shadow
	private static List<ItemStack> blueprintIngredients(ResourceLocation blueprintId) {throw new UnsupportedOperationException("Implemented via mixin");}
	
	@Shadow
	private static void drawStack(GuiGraphics graphics, ItemStack stack, int x, int y) {throw new UnsupportedOperationException("Implemented via mixin");}
	
	@Shadow
	private static void drawKindLabel(GuiGraphics graphics, Font font, int cx, int cy, String key) {throw new UnsupportedOperationException("Implemented via mixin");}
	
	@Shadow
	private static void drawSlotFrame(GuiGraphics graphics, int cx, int cy) {throw new UnsupportedOperationException("Implemented via mixin");}
	
	@Shadow
	private static void drawBlueprintPreview(GuiGraphics graphics, float centerX, float centerY, ResourceLocation blueprintId, float maxWidth, float maxHeight, float maxScale, float rotation, int visibleLayer) {throw new UnsupportedOperationException("Implemented via mixin");}
	
	@Shadow
	private static boolean hitItem(int x, int y, double mouseX, double mouseY) {throw new UnsupportedOperationException("Implemented via mixin");}
	
	@Inject(
			method = "renderCrafting(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/world/item/crafting/RecipeHolder;JFI)V",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/item/crafting/RecipeHolder;value()Lnet/minecraft/world/item/crafting/Recipe;"
			),
			cancellable = true
	)
	private static void TA_renderCraftingAux(GuiGraphics graphics, int x, int y, RecipeHolder<?> holder, long gameTime, float constructRotation, int visibleConstructLayer, CallbackInfo ci)
	{
		int cx = x + CENTER_OFFSET;
		int cy = y + CENTER_OFFSET;
		
		Recipe<?> recipeValue = holder.value();
		if(recipeValue instanceof BlueprintRecipe(ResourceLocation blueprintId, ItemStack result))
		{
			TA_drawConstructPage(graphics, cx, cy, blueprintId, result, constructRotation, visibleConstructLayer);
			ci.cancel();
			return;
		}
	}
	
	@Inject(
			method = "hoverItemForDisplay",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/item/crafting/RecipeHolder;value()Lnet/minecraft/world/item/crafting/Recipe;"
			),
			cancellable = true
	)
	private static void TA_hoverItemForDisplay(int x, int y, RecipeHolder<?> holder, double mouseX, double mouseY, CallbackInfoReturnable<RecipeDisplayWidget.ItemHit> cir)
	{
		int cx = x + CENTER_OFFSET;
		int cy = y + CENTER_OFFSET;
		
		Recipe<?> recipeValue = holder.value();
		if(recipeValue instanceof BlueprintRecipe(ResourceLocation blueprintId, ItemStack result))
		{
			cir.setReturnValue(TA_hoverConstructPage(cx, cy, blueprintId, result, mouseX, mouseY));
			return;
		}
	}
	
	@Inject(
			method = "isMultiblockRecipe",
			at = @At("HEAD"),
			cancellable = true
	)
	private static void TA_isMultiblockRecipe(Recipe<?> recipe, CallbackInfoReturnable<Boolean> cir)
	{
		if(recipe instanceof BlueprintRecipe)
			cir.setReturnValue(true);
	}
	
	@Inject(
			method = "multiblockLayerCount(Lnet/minecraft/world/item/crafting/Recipe;)I",
			at = @At("HEAD"),
			cancellable = true
	)
	private static void TA_multiblockLayerCount(Recipe<?> recipe, CallbackInfoReturnable<Integer> cir)
	{
		if(recipe instanceof BlueprintRecipe b)
		{
			Blueprint blueprint = lookupBlueprint(b.blueprintId());
			cir.setReturnValue(blueprint == null ? 0 : blueprint.ySize());
		}
	}
	
	private static @Nullable RecipeDisplayWidget.ItemHit TA_hoverConstructPage(
			int cx, int cy, ResourceLocation blueprintId, ItemStack result, double mouseX, double mouseY)
	{
		if(!result.isEmpty() && hitItem(cx + OUTPUT_OFFSET_X, cy + OUTPUT_OFFSET_Y, mouseX, mouseY))
		{
			return new RecipeDisplayWidget.ItemHit(result, cx + OUTPUT_OFFSET_X, cy + OUTPUT_OFFSET_Y);
		}
		List<ItemStack> ingredients = blueprintIngredients(blueprintId);
		for(int a = 0; a < ingredients.size(); a++)
		{
			if(hitItem(
					cx + CONSTRUCT_INGREDIENT_X + a * CONSTRUCT_INGREDIENT_STRIDE,
					cy + CONSTRUCT_INGREDIENT_Y,
					mouseX,
					mouseY
			))
			{
				return new RecipeDisplayWidget.ItemHit(
						ingredients.get(a),
						cx + CONSTRUCT_INGREDIENT_X + a * CONSTRUCT_INGREDIENT_STRIDE,
						cy + CONSTRUCT_INGREDIENT_Y
				);
			}
		}
		return null;
	}
	
	private static void TA_drawConstructPage(
			GuiGraphics graphics,
			int cx,
			int cy,
			ResourceLocation blueprintId,
			ItemStack result,
			float rotation,
			int visibleLayer)
	{
		Font font = Minecraft.getInstance().font;
		drawKindLabel(graphics, font, cx, cy, "gui.thaumaturge.recipe_type.construct");
		drawSlotFrame(graphics, cx, cy);
		if(!result.isEmpty())
			renderDisplayItem(graphics, result, cx + OUTPUT_OFFSET_X, cy + OUTPUT_OFFSET_Y);
		
		drawBlueprintPreview(
				graphics,
				cx,
				cy + CONSTRUCT_PREVIEW_CENTER_Y,
				blueprintId,
				CONSTRUCT_PREVIEW_MAX_WIDTH,
				CONSTRUCT_PREVIEW_MAX_HEIGHT,
				CONSTRUCT_PREVIEW_MAX_SCALE,
				rotationForPreview(rotation),
				visibleLayer
		);
		
		Blueprint blueprint = lookupBlueprint(blueprintId);
		renderLayerControls(graphics, cx, cy, visibleLayer, blueprint == null ? 0 : blueprint.ySize());
		List<ItemStack> ingredients = blueprintIngredients(blueprintId);
		for(int a = 0; a < ingredients.size(); a++)
		{
			int ix = cx + CONSTRUCT_INGREDIENT_X + a * CONSTRUCT_INGREDIENT_STRIDE;
			drawStack(graphics, ingredients.get(a), ix, cy + CONSTRUCT_INGREDIENT_Y);
		}
	}
}
