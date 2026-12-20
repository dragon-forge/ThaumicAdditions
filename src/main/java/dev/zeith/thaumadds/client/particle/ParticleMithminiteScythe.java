package dev.zeith.thaumadds.client.particle;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.particles.SimpleParticleType;

public class ParticleMithminiteScythe
		extends TextureSheetParticle
{
	protected final SpriteSet sprites;
	
	protected ParticleMithminiteScythe(ClientLevel level, double x, double y, double z, SpriteSet sprites)
	{
		super(level, x, y, z, 0.0, 0.0, 0.0);
		this.sprites = sprites;
		
		xd = (random.nextDouble() - random.nextDouble()) * 0.15;
		yd = (random.nextDouble() - random.nextDouble()) * 0.15;
		zd = (random.nextDouble() - random.nextDouble()) * 0.15;
		
		this.friction = 0.98F;
		this.gravity = 0.0F;
		
		this.lifetime = (int) (8.0 / (random.nextDouble() * 0.8 + 0.2));
		
		this.setSpriteFromAge(sprites);
	}
	
	@Override
	public void tick()
	{
		super.tick();
		setSpriteFromAge(sprites);
	}
	
	@Override
	protected int getLightColor(float pPartialTick)
	{
		return LightTexture.FULL_BRIGHT;
	}
	
	@Override
	public void render(VertexConsumer pBuffer, Camera pRenderInfo, float pPartialTicks)
	{
		alpha = 1.0F - Math.min(1.0F, (age + pPartialTicks) / (float) lifetime);
		roll = oRoll = (System.currentTimeMillis() + hashCode()) % (lifetime * 50L + 100L) / 1000.0F;
		super.render(pBuffer, pRenderInfo, pPartialTicks);
	}
	
	@Override
	public ParticleRenderType getRenderType()
	{
		return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
	}
	
	public static class Provider
			implements ParticleProvider<SimpleParticleType>
	{
		private final SpriteSet sprites;
		
		public Provider(SpriteSet sprites)
		{
			this.sprites = sprites;
		}
		
		@Override
		public Particle createParticle(SimpleParticleType options, ClientLevel level, double x, double y, double z, double xs, double ys, double zs)
		{
			return new ParticleMithminiteScythe(level, x, y, z, this.sprites);
		}
	}
}