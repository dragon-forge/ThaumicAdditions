package dev.zeith.thaumadds.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;

public class ParticleEssentiaShot
		extends TextureSheetParticle
{
	protected ParticleEssentiaShot(ClientLevel level, double x, double y, double z, SpriteSet sprites)
	{
		super(level, x, y, z, level.random.nextGaussian() * 0.004, 0.0, level.random.nextGaussian() * 0.004);
		
		this.friction = 0.98F;
		this.gravity = 0.06F;
		
		this.lifetime = (int) (8.0 / (level.random.nextDouble() * 0.8 + 0.2));
		
		this.setSprite(sprites.get(level.random));
	}
	
	@Override
	public void tick()
	{
		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;
		
		this.yd -= this.gravity;
		this.move(this.xd, this.yd, this.zd);
		
		if(this.age++ >= this.lifetime)
		{
			remove();
			return;
		}
		
		this.xd *= this.friction;
		this.yd *= this.friction;
		this.zd *= this.friction;
		
		if(this.onGround)
		{
			if(random.nextBoolean())
			{
				remove();
				return;
			}
			
			this.xd *= 0.7F;
			this.zd *= 0.7F;
		}
		
		if(!this.level.getFluidState(BlockPos.containing(this.x, this.y, this.z)).isEmpty())
			this.remove();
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
			var p = new ParticleEssentiaShot(level, x, y, z, this.sprites);
			p.setColor(options.getRed(), options.getGreen(), options.getBlue());
			return p;
		}
	}
}