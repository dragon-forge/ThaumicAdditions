package dev.zeith.thaumadds.content.block;

import com.leclowndu93150.thaumaturge.content.essentia.smeltery.BlockSmelter;
import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.init.TilesTA;
import lombok.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammerlib.api.forge.BlockAPI;
import org.zeith.hammerlib.core.adapter.BlockHarvestAdapter;

@Getter
public class BlockSmelterTA
		extends BlockSmelter
{
	public static final MapCodec<BlockSmelterTA> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					propertiesCodec(),
					SmelterPropertiesTA.CODEC.fieldOf("properties").forGetter(BlockSmelterTA::getSmelterProps)
			).apply(inst, BlockSmelterTA::new)
	);
	
	private final SmelterPropertiesTA smelterProps;
	
	public BlockSmelterTA(Properties props, SmelterPropertiesTA smelterProps)
	{
		super(props);
		this.smelterProps = smelterProps;
		BlockHarvestAdapter.bindTool(BlockHarvestAdapter.MineableType.PICKAXE, Tiers.IRON);
	}
	
	@Override
	protected MapCodec<? extends BaseEntityBlock> codec()
	{
		return CODEC;
	}
	
	@Override
	@Nullable
	public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState)
	{
		return TilesTA.SMELTER.create(blockPos, blockState);
	}
	
	@Override
	public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type)
	{
		return BlockAPI.ticker(level);
	}
	
	@Builder
	public record SmelterPropertiesTA(float efficiency, float vitiumRetentionFactor, float handOverIntervalMultiplier, int capacity)
	{
		public static final SmelterPropertiesTA DEFAULT = builder().build();
		
		public static final MapCodec<SmelterPropertiesTA> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
				.group(
						Codec.FLOAT.fieldOf("efficiency").forGetter(SmelterPropertiesTA::efficiency),
						Codec.FLOAT.fieldOf("vitium_retention_factor").forGetter(SmelterPropertiesTA::vitiumRetentionFactor),
						Codec.FLOAT.fieldOf("hand_over_interval_multiplier").forGetter(SmelterPropertiesTA::handOverIntervalMultiplier),
						Codec.INT.fieldOf("capacity").forGetter(SmelterPropertiesTA::capacity)
				).apply(inst, SmelterPropertiesTA::new)
		);
		
		public static class SmelterPropertiesTABuilder
		{
			{
				efficiency(0.8F);
				vitiumRetentionFactor(0.66F);
				handOverIntervalMultiplier(1.0F);
				capacity(256);
			}
		}
	}
}