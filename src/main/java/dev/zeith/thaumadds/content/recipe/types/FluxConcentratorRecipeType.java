package dev.zeith.thaumadds.content.recipe.types;

import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.content.recipe.FluxConcentratorRecipe;
import dev.zeith.thaumadds.init.BlocksTA;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.api.distmarker.*;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.abstractions.recipes.*;
import org.zeith.hammerlib.abstractions.recipes.layout.*;
import org.zeith.hammerlib.api.registrars.SerializableRecipeType;
import org.zeith.hammerlib.client.render.IGuiDrawable;

import java.util.function.Consumer;

public class FluxConcentratorRecipeType
		extends SerializableRecipeType<FluxConcentratorRecipe>
{
	@Override
	public void toNetwork(RegistryFriendlyByteBuf buf, FluxConcentratorRecipe recipe)
	{
		recipe.toNetwork(buf);
	}
	
	@Override
	public @Nullable FluxConcentratorRecipe fromNetwork(RegistryFriendlyByteBuf buf)
	{
		return new FluxConcentratorRecipe(buf);
	}
	
	@Override
	public MapCodec<FluxConcentratorRecipe> codec()
	{
		return FluxConcentratorRecipe.CODEC;
	}
	
	@Override
	public void initVisuals(Consumer<IRecipeVisualizer<FluxConcentratorRecipe, ?>> viualizerConsumer)
	{
		IRecipeVisualizer.VisualizedRecipeGroup group = IRecipeVisualizer
				.groupBuilder()
				.title(BlocksTA.FLUX_CONCENTRATOR.getName())
				.catalyst(new ItemStack(BlocksTA.FLUX_CONCENTRATOR))
				.icon(IGuiDrawable.ofItem(new ItemStack(BlocksTA.FLUX_CONCENTRATOR)))
				.size(100, 46)
				.build();
		
		viualizerConsumer.accept(IRecipeVisualizer.simple(VisualizedConcentratorRecipe.class, group, holder ->
				{
					if(holder.value().getInputIngredient().isEmpty())
						return null;
					if(holder.value().getOutputItem().isEmpty())
						return null;
					return new VisualizedConcentratorRecipe(holder);
				}
		));
	}
	
	@OnlyIn(Dist.CLIENT)
	public record VisualizedConcentratorRecipe(RecipeHolder<FluxConcentratorRecipe> holder)
			implements IVisualizedRecipe<FluxConcentratorRecipe>
	{
		private static final ResourceLocation JEI_TEX = InfoTA.tx("gui/jei");
		
		@Override
		public RecipeHolder<FluxConcentratorRecipe> getRecipe()
		{
			return holder;
		}
		
		@Override
		public void setupLayout(IVisualizerBuilder builder)
		{
			builder.addSlot(ISlotBuilder.SlotRole.INPUT, 24, 15)
			       .addIngredients(holder.value().getInputIngredient())
			       .build();
			
			builder.addSlot(ISlotBuilder.SlotRole.OUTPUT, 60, 15)
			       .addItemStack(holder.value().getOutputItem())
			       .build();
		}
		
		@Override
		public void drawBackground(GuiGraphics gfx, double mouseX, double mouseY)
		{
			gfx.blit(JEI_TEX, 22, 0, 0, 0, 56, 46, 256, 256);
		}
	}
}
