package dev.zeith.thaumadds.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.*;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.util.colors.ColorHelper;

public class ParticleProviderTintedItem
		implements ParticleProvider<ItemParticleOption>
{
	@Override
	public @Nullable Particle createParticle(ItemParticleOption pType, ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed)
	{
		return new TintedItemParticle(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, pType.getItem());
	}
	
	public static class TintedItemParticle
			extends BreakingItemParticle
	{
		protected final ItemStack stack;
		
		protected TintedItemParticle(ClientLevel pLevel, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, ItemStack pStack)
		{
			super(pLevel, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed, pStack);
			this.stack = pStack;
			applyColor();
		}
		
		protected void applyColor()
		{
			int color = Minecraft.getInstance().getItemColors().getColor(stack, 0);
			rCol = ColorHelper.getRed(color);
			gCol = ColorHelper.getGreen(color);
			bCol = ColorHelper.getBlue(color);
			alpha = ColorHelper.getAlpha(color);
		}
		
		@Override
		public void render(VertexConsumer pBuffer, Camera pRenderInfo, float pPartialTicks)
		{
			applyColor();
			super.render(pBuffer, pRenderInfo, pPartialTicks);
		}
	}
}
