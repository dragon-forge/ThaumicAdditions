package dev.zeith.thaumadds.content.block;

import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.content.particle.WispyMoteParticleOptions;
import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.compat.hammerlib.block.BlockLightContainer;
import lombok.experimental.Delegate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.zeith.hammerlib.api.lighting.impl.IGlowingBlock;

public class BlockPuriflower
		extends BushBlock
		implements IGlowingBlock
{
	public static final MapCodec<BlockPuriflower> CODEC = simpleCodec(BlockPuriflower::new);
	
	@Delegate(types = IGlowingBlock.class)
	protected BlockLightContainer lightContainer = new BlockLightContainer(this);
	
	public BlockPuriflower(Properties properties)
	{
		super(properties);
	}
	
	@Override
	protected MapCodec<? extends BushBlock> codec()
	{
		return CODEC;
	}
	
	@Override
	protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston)
	{
		if(!level.isClientSide())
			level.scheduleTick(pos, this, 400 + level.random.nextInt(1000));
	}
	
	@Override
	protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random)
	{
		if(!state.canSurvive(level, pos))
		{
			level.destroyBlock(pos, true);
			return;
		}
		
		level.scheduleTick(pos, this, 400 + random.nextInt(1000));
		
		float flux = AuraHelper.getFlux(level, pos);
		float rem = Math.min(flux, 0.5F);
		
		if(rem > 0.0F)
			AuraHelper.drainFlux(level, pos, rem, false);
	}
	
	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random)
	{
		if(random.nextInt(5) == 0)
		{
			double xr = pos.getX() + 0.5 + (random.nextDouble() - random.nextDouble()) * 0.5;
			double yr = pos.getY() + 0.3;
			double zr = pos.getZ() + 0.5 + (random.nextDouble() - random.nextDouble()) * 0.5;
			
			level.addParticle(new WispyMoteParticleOptions(0xFF00CCFF, 10, 0.001F, WispyMoteParticleOptions.NO_ENTITY), xr, yr, zr, 0.0, 0.0, 0.0);
		}
	}
}