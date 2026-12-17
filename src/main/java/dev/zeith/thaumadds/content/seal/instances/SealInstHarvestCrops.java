package dev.zeith.thaumadds.content.seal.instances;

import dev.zeith.lzvm.jvm.LzExpression;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.SealEffectInstance;
import dev.zeith.thaumadds.content.seal.effects.SealEffectHarvestCrops;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammeranims.api.animation.interp.Query;

public class SealInstHarvestCrops
		extends SealEffectInstance<SealEffectHarvestCrops>
{
	public final PosCursor cursor = new PosCursor();
	
	protected LzExpression onWork;
	
	public SealInstHarvestCrops(ISealEntity seal, SealEffectHarvestCrops config)
	{
		super(seal, config);
		this.cursor.setAxes(Direction.Axis.Y, Direction.Axis.X);
	}
	
	@Override
	protected void initExpressions(@NotNull Query query, SealEffectHarvestCrops config)
	{
		onWork = createExpression(query, config.onWork(), 1.0);
	}
	
	@Override
	public void updateServer(ServerLevel level)
	{
		if(seal.tickCount() % config.interval() != 0 || seal.isReceivingRedstone()) return;
		defineWorkingArea();
		
		for(int i = 0; i < 8; i++)
		{
			var pos = cursor.next();
			if(!level.isLoaded(pos)) continue;
			
			var state = level.getBlockState(pos);
			if(!(state.getBlock() instanceof BonemealableBlock grow) || grow.getType() != BonemealableBlock.Type.GROWER) continue;
			if(grow.isValidBonemealTarget(level, pos, state)) continue;
			
			harvest(level, pos);
			
			onWork.get();
			
			break;
		}
	}
	
	protected void harvest(ServerLevel level, BlockPos pos)
	{
		var state = level.getBlockState(pos);
		
		var params = new LootParams.Builder(level)
				.withParameter(LootContextParams.BLOCK_STATE, state)
				.withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
				.withParameter(LootContextParams.TOOL, Items.IRON_HOE.getDefaultInstance())
				.withOptionalParameter(LootContextParams.BLOCK_ENTITY, level.getBlockEntity(pos));
		var drops = state.getDrops(params);
		
		level.destroyBlock(pos, false, null, 0);
		
		if(config.replant() && state.getBlock() instanceof CropBlock cb)
		{
			level.setBlock(pos, cb.getStateForAge(0), Block.UPDATE_ALL);
			
			// Consume a logical seed item
			for(ItemStack it : drops)
				if(it.is(Tags.Items.SEEDS))
				{
					it.shrink(1);
					break;
				}
		}
		
		for(var drop : drops)
			if(!drop.isEmpty())
				level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5D, pos.getY() + 0.2D, pos.getZ() + 0.5D, drop));
	}
	
	protected void defineWorkingArea()
	{
		int radius = config.radius();
		SealEffectInstance.fromSealAndRange(cursor, seal, radius, -2, 1);
	}
}