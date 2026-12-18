package dev.zeith.thaumadds.content.block;

import com.leclowndu93150.thaumaturge.api.aspect.TTAspects;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.api.essentia.*;
import com.leclowndu93150.thaumaturge.content.essentia.jar.*;
import com.leclowndu93150.thaumaturge.content.taint.flux.PhysicalFlux;
import com.leclowndu93150.thaumaturge.registry.*;
import com.mojang.serialization.MapCodec;
import lombok.Getter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.blocks.ICustomBlockItem;
import org.zeith.hammerlib.util.java.consumers.Consumer4;
import org.zeith.hammerlib.util.mcf.NormalizedBlockTicker;

public class BlockJarTA
		extends AbstractBlockJar
		implements ICustomBlockItem
{
	public static final MapCodec<BlockJarTA> CODEC = simpleCodec(props -> new BlockJarTA(
			props,
			IEssentiaJar.DEFAULT_CAPACITY,
			false
	));
	
	public static final IJarTicker ADAMINITE_JAR_GO_BOOM = (world, pos, state, jar) ->
	{
		long time = world.getGameTime();
		var rand = world.random;
		
		if(time % 1000 == 0 && world instanceof ServerLevel sl && rand.nextBoolean() && TTAspects.VITIUM.equals(jar.aspectKey()) && jar.amount() >= jar.capacity() * 0.9F)
		{
			sl.playSound(null, pos, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
			sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 1, 0, 0, 0, 0);
			AuraHelper.addFlux(world, pos, jar.amount());
			world.destroyBlock(pos, true);
			
			for(int i = 0; i < 12; i++)
			{
				BlockPos target = pos.offset(
						sl.random.nextInt(4) - sl.random.nextInt(4),
						sl.random.nextInt(4) - sl.random.nextInt(4),
						sl.random.nextInt(4) - sl.random.nextInt(4)
				);
				
				if(!sl.isLoaded(target) || !sl.getBlockState(target).canBeReplaced())
					continue;
				
				if(target.getY() < pos.getY())
					PhysicalFlux.placeGoo(sl, target, PhysicalFlux.MAX_QUANTA);
				else
					PhysicalFlux.placeGas(sl, target, PhysicalFlux.MAX_QUANTA);
			}
		}
	};
	
	private final int capacity;
	private final @Getter boolean voiding;
	private final IJarTicker extraTicker;
	
	public BlockJarTA(
			Properties properties,
			int capacity,
			boolean voiding
	)
	{
		this(properties, capacity, voiding, null);
	}
	
	public BlockJarTA(
			Properties properties,
			int capacity,
			boolean voiding,
			IJarTicker extraTicker
	)
	{
		super(properties);
		this.capacity = capacity;
		this.voiding = voiding;
		this.extraTicker = extraTicker;
	}
	
	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
	{
		if(extraTicker == null)
			return super.getTicker(level, state, type);
		if(level.isClientSide())
			return null;
		var ticker = createTickerHelper(type, jarType(), (world, pos, currentState, jar) ->
				{
					AbstractBlockEntityJar.serverTick(world, pos, currentState, jar);
					extraTicker.accept(world, pos, currentState, jar);
				}
		);
		if(ticker == null)
			return null;
		return NormalizedBlockTicker.wrap(ticker);
	}
	
	@Override
	protected MapCodec<BlockJarTA> codec()
	{
		return CODEC;
	}
	
	@Override
	public BlockEntityType<? extends AbstractBlockEntityJar> jarType()
	{
		return voiding ? TTBlockEntities.JAR_VOID.get() : TTBlockEntities.JAR.get();
	}
	
	@Override
	public int jarCapacity()
	{
		return capacity;
	}
	
	@Override
	public BlockItem createBlockItem()
	{
		return new JarItem(this, new Item.Properties())
		{
			@Override
			public int getBarWidth(ItemStack stack)
			{
				EssentiaList contents = stack.get(TTDataComponents.ESSENTIA_CONTENTS.get());
				int stored = contents == null ? 0 : contents.totalAmount();
				return Math.clamp(Math.round((float) stored * 13 / capacity), 0, 13);
			}
		};
	}
	
	@Override
	public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player)
	{
		var stack = super.getCloneItemStack(state, target, level, pos, player);
		if(level.getBlockEntity(pos) instanceof AbstractBlockEntityJar jar && player != null && !player.isShiftKeyDown())
			stack.applyComponents(jar.collectComponents());
		return stack;
	}
	
	@FunctionalInterface
	public interface IJarTicker
			extends Consumer4<Level, BlockPos, BlockState, AbstractBlockEntityJar>
	{
		@Override
		void accept(Level world, BlockPos pos, BlockState state, AbstractBlockEntityJar jar);
	}
}