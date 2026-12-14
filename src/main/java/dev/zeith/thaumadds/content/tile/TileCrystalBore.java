package dev.zeith.thaumadds.content.tile;

import com.leclowndu93150.thaumaturge.api.aspect.AspectInstance;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.content.particle.CurlyWispParticleOptions;
import com.leclowndu93150.thaumaturge.content.world.crystal.BlockCrystal;
import com.leclowndu93150.thaumaturge.registry.*;
import dev.zeith.lzvm.op.LzVarOp;
import dev.zeith.thaumadds.init.*;
import net.minecraft.core.*;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3d;
import org.zeith.hammeranims.api.animation.interp.Query;
import org.zeith.hammeranims.api.animsys.*;
import org.zeith.hammeranims.api.animsys.layer.AnimationLayer;
import org.zeith.hammeranims.api.tile.IAnimatedTile;
import org.zeith.hammerlib.net.properties.PropertyBool;
import org.zeith.hammerlib.tiles.TileSyncableTickable;
import org.zeith.hammerlib.util.java.DirectStorage;
import org.zeith.hammerlib.util.physics.FrictionRotator;

import java.util.Random;

public class TileCrystalBore
		extends TileSyncableTickable
		implements IAnimatedTile
{
	private static final int TICKS_PER_BORE = 100;
	private static final float VIS_PER_TICK = 0.02F;
	
	protected final AnimationSystem animations = AnimationSystem.create(this);
	
	public final FrictionRotator rotator = new FrictionRotator();
	protected int work;
	protected boolean boring;
	
	public final PropertyBool isWorking = new PropertyBool(DirectStorage.create(v -> boring = v, () -> boring));
	
	public TileCrystalBore(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
		rotator.rotation = new Random().nextFloat() * 360.0F;
		rotator.friction = 0.25F;
		dispatcher.registerProperty("working", isWorking);
	}
	
	@Override
	public void clientTick()
	{
		rotator.update();
		animations.tick();
		if(boring)
		{
			rotator.speedup(0.5F);
			if(atTickRate(3))
			{
				Direction facing = getBlockState().getValue(BlockStateProperties.FACING);
				var random = level.random;
				Vector3d direction = new Vector3d(facing.getStepX(), facing.getStepY(), facing.getStepZ());
				double x = worldPosition.getX() + 0.5 + direction.x * 0.55;
				double y = worldPosition.getY() + 0.5 + direction.y * 0.55;
				double z = worldPosition.getZ() + 0.5 + direction.z * 0.55;
				
				for(int i = 0; i < 4; ++i)
					level.addParticle(new CurlyWispParticleOptions(0x8040BF, 1.0F, 0.25F, 0, i % 3 * 2), x, y, z,
							direction.x * 0.032 + random.nextGaussian() * 0.0033,
							direction.y * 0.032 + random.nextGaussian() * 0.0033,
							direction.z * 0.032 + random.nextGaussian() * 0.0033
					);
				
				level.playLocalSound(worldPosition, TTSounds.GRIND.get(), SoundSource.BLOCKS, 0.5F, 1.0F, false);
			}
		}
	}
	
	@Override
	public void serverTick()
	{
		animations.tick();
		rotator.friction = 0.25F;
		rotator.update();
		
		if(level == null || level.getBestNeighborSignal(worldPosition) > 0)
		{
			setWorking(false);
			return;
		}
		
		Direction facing = getBlockState().getValue(BlockStateProperties.FACING);
		BlockPos target = worldPosition.relative(facing);
		BlockState targetState = level.getBlockState(target);
		
		if(!(targetState.getBlock() instanceof BlockCrystal crystal)
				|| targetState.getValue(BlockCrystal.SIZE) < 1
				|| AuraHelper.drainVis(level, worldPosition, 1.0F, true) < VIS_PER_TICK)
		{
			setWorking(false);
			return;
		}
		
		setWorking(true);
		AuraHelper.drainVis(level, worldPosition, VIS_PER_TICK, false);
		rotator.speedup(0.5F);
		if(++work < TICKS_PER_BORE)
			return;
		work = 0;
		
		var stack = new ItemStack(TTItems.ESSENTIA_CRYSTAL.get());
		stack.set(TTDataComponents.CRYSTAL_ASPECT.get(), new AspectInstance(registryAccess().holderOrThrow(crystal.aspect()), 1));
		var output = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(facing.getOpposite()), facing);
		if(output != null)
		{
			for(int slot = 0; slot < output.getSlots() && !stack.isEmpty(); ++slot)
				stack = output.insertItem(slot, stack, false);
		}
		if(!stack.isEmpty())
		{
			Direction back = facing.getOpposite();
			var item = new ItemEntity(level,
					worldPosition.getX() + 0.5 + back.getStepX() * 0.6,
					worldPosition.getY() + 0.5 + back.getStepY() * 0.6,
					worldPosition.getZ() + 0.5 + back.getStepZ() * 0.6,
					stack
			);
			item.setDeltaMovement(back.getStepX() * level.random.nextDouble() * 0.35,
					back.getStepY() * level.random.nextDouble() * 0.35,
					back.getStepZ() * level.random.nextDouble() * 0.35
			);
			level.addFreshEntity(item);
		}
		
		level.setBlock(target, targetState.setValue(BlockCrystal.SIZE, targetState.getValue(BlockCrystal.SIZE) - 1), 3);
		level.playSound(null, worldPosition, TTSounds.CRYSTAL.get(), SoundSource.BLOCKS, 0.3F, 0.8F);
	}
	
	protected void setWorking(boolean value)
	{
		if(boring != value)
		{
			isWorking.setBool(value);
		}
	}
	
	@Override
	public @NotNull Query createQuery()
	{
		var q = IAnimatedTile.super.createQuery();
		
		Direction facing = getBlockState().getValue(BlockStateProperties.FACING);
		double xRot = facing == Direction.UP ? 90.0 : facing == Direction.DOWN ? -90.0 : 0.0;
		double yRot = facing.getAxis().isVertical() ? 0.0 : facing.toYRot();
		
		q.setVariable("query.x_rot", LzVarOp.readOnly(() -> xRot));
		q.setVariable("query.y_rot", LzVarOp.readOnly(() -> yRot));
		q.setVariable("query.working", LzVarOp.readOnly(() -> boring ? 1.0 : 0.0));
		q.setVariable("query.spin", LzVarOp.readOnly(() -> rotator.getActualRotation(q.partialTicks)));
		
		return q;
	}
	
	@Override
	public void setupSystem(AnimationSystem.Builder builder)
	{
		builder.geometry(GeometryTA.CRYSTAL_BORE);
		builder.addLayers(AnimationLayer.builder(CommonLayerNames.AMBIENT).initialAnimation(AnimationsTA.CRYSTAL_BORE.holder("spinner")));
	}
	
	@Override
	public AnimationSystem getAnimationSystem()
	{
		return animations;
	}
}
