package dev.zeith.thaumadds.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.ColorParticleOption;

public class ParticleAuraDisperser
		extends TextureSheetParticle
{
	protected final SpriteSet sprites;
	
	protected ParticleAuraDisperser(ClientLevel level, double x, double y, double z, SpriteSet sprites, float f5, float f, float f1)
	{
		super(level, x, y, z, 0.5 - level.random.nextDouble(), 0.0, 0.5 - level.random.nextDouble());
		
		this.friction = 0.96F;
		this.gravity = -0.1F;
		this.speedUpWhenYMotionIsBlocked = true;
		
		double scale = level.random.nextDouble() * 8.0;
		this.xd *= 0.1 * scale;
		this.yd *= 0.2 * scale;
		this.zd *= 0.1 * scale;
		
		float bright = 0.75F + level.random.nextFloat() * 0.25F;
		this.setColor(f5 * bright, f * bright, f1 * bright);
		
		this.quadSize *= 0.75F;
		this.lifetime = (int) (8.0 / (level.random.nextDouble() * 0.8 + 0.2));
		this.hasPhysics = false;
		this.setSpriteFromAge(this.sprites = sprites);
	}
	
	@Override
	public void tick()
	{
		super.tick();
		this.setSpriteFromAge(sprites);
	}
	
	@Override
	public ParticleRenderType getRenderType()
	{
		return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
	}
	
	public static class Provider
			implements ParticleProvider<ColorParticleOption>
	{
		private final SpriteSet sprites;
		
		public Provider(SpriteSet sprites)
		{
			this.sprites = sprites;
		}
		
		@Override
		public Particle createParticle(ColorParticleOption options, ClientLevel level, double x, double y, double z, double xs, double ys, double zs)
		{
			return new ParticleAuraDisperser(level, x, y, z, this.sprites, options.getRed(), options.getGreen(), options.getBlue());
		}
	}
}