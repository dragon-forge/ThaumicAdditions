package dev.zeith.thaumadds.content.seal.instances;

import dev.zeith.lzvm.jvm.LzExpression;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.funcs.IFunctionRegistry;
import dev.zeith.thaumadds.content.seal.effects.SealEffectHarvestCrops;
import dev.zeith.thaumadds.util.ThaumicHelper;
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
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import org.zeith.hammeranims.api.animation.interp.Query;

import static dev.zeith.lzvm.op.LzVarOp.readOnly;

public class SealInstHarvestCrops
		extends SealEffectInstance<SealEffectHarvestCrops>
		implements IServerTickingSealInstance
{
	public final PosCursor cursor = new PosCursor();
	
	protected BlockPos lastPos = BlockPos.ZERO;
	public final LzExpression onWork;
	
	public SealInstHarvestCrops(ISealEntity seal, SealEffectHarvestCrops config)
	{
		super(seal, config);
		cursor.setAxes(Direction.Axis.Y, Direction.Axis.X);
		onWork = createExpression(config.onWork());
	}
	
	@Override
	public void registerScoped(Query q, IFunctionRegistry registry)
	{
		super.registerScoped(q, registry);
		q.setVariable("seal.target.x", readOnly(() -> lastPos.getX()));
		q.setVariable("seal.target.y", readOnly(() -> lastPos.getY()));
		q.setVariable("seal.target.z", readOnly(() -> lastPos.getZ()));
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
			
			pos = pos.immutable();
			harvest(level, pos);
			
			lastPos = pos;
			onWork.get();
			stayWorking();
			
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
		
		var player = FakePlayerFactory.get(level, ThaumicHelper.AUTOMATIONS);
		level.destroyBlock(pos, false, player, 0);
		
		if(config.replant())
			for(ItemStack it : drops)
				if(tryReplant(level, it, pos))
					break;
		
		for(var drop : drops)
			if(!drop.isEmpty())
				level.addFreshEntity(new ItemEntity(level, pos.getX() + 0.5D, pos.getY() + 0.2D, pos.getZ() + 0.5D, drop));
	}
	
	public boolean tryReplant(ServerLevel level, ItemStack it, BlockPos cropPos)
	{
		if(it.is(Tags.Items.SEEDS) || (it.getItem() instanceof BlockItem bi && bi.getBlock() instanceof CropBlock))
		{
			var soilPos = cropPos.immutable().below();
			return ThaumicHelper.useItem(level, it, soilPos, Vec3.atLowerCornerWithOffset(soilPos.below(), 0.5, 1, 0.5), Direction.UP).consumesAction();
		}
		return false;
	}
	
	protected void defineWorkingArea()
	{
		int radius = config.radius();
		SealEffectInstance.fromSealAndRange(cursor, seal, radius, -2, 1);
	}
}