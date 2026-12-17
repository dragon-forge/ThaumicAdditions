package dev.zeith.thaumadds.content.seal.instances;

import com.leclowndu93150.thaumaturge.content.particle.VisSparkleParticleOptions;
import dev.zeith.lzvm.jvm.*;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.content.seal.effects.SealEffectWisp;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import org.joml.Vector3d;

public class SealInstWisp
		extends SealEffectInstance<SealEffectWisp>
		implements IClientTickingSealInstance
{
	public final LzExpression condition;
	public final LzExpression count;
	public final LzExpression x;
	public final LzExpression y;
	public final LzExpression z;
	
	protected int animateTickLast;
	
	public SealInstWisp(ISealEntity seal, SealEffectWisp config)
	{
		super(seal, config);
		condition = createExpression(config.condition());
		count = createExpression(config.count());
		x = createExpression(config.x());
		y = createExpression(config.y());
		z = createExpression(config.z());
	}
	
	@Override
	public void updateClient(Level level)
	{
		if(seal.tickCount() < animateTickLast) animateTickLast = 0;
		if(seal.tickCount() - animateTickLast > 40) return;
		if(LzMath.isNotZero(condition.get()))
			effects(level);
	}
	
	public void effects(Level level)
	{
		var random = level.random;
		if(random.nextInt(config.interval()) != 0) return;
		
		var outward = seal.getLocalTransform();
		
		int count = Math.round((float) this.count.get());
		int color = config.color();
		
		for(int i = 0; i < count; i++)
		{
			double dx = x.get();
			double dz = z.get();
			
			Vector3d direction = new Vector3d(dx, y.get(), dz);
			
			Vector3d start = new Vector3d(
					dx,
					0,
					dz
			).normalize().mul(0.046875 + random.nextDouble() * 0.171875).add(0, 0.03125, 0);
			
			outward.transformPosition(start);
			
			Vector3d target = outward.transformPosition(
					direction,
					new Vector3d()
			);
			
			level.addParticle(new VisSparkleParticleOptions(target.x, target.y, target.z, color), start.x, start.y, start.z, 0, 0, 0);
		}
	}
	
	@Override
	public void animateTick(Level level, BlockPos pos, RandomSource random)
	{
		animateTickLast = seal.tickCount();
	}
}