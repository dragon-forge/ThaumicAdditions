package dev.zeith.thaumadds.content.seal.instances;

import com.leclowndu93150.thaumaturge.content.particle.VisSparkleParticleOptions;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import dev.zeith.lzvm.jvm.LzExpression;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.api.utils.funcs.IFunctionRegistry;
import dev.zeith.thaumadds.content.seal.effects.SealEffectTillSoil;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.ItemAbilities;
import org.zeith.hammeranims.api.animation.interp.Query;
import org.zeith.hammerlib.abstractions.actions.impl.MethodHandleLevelAction;
import org.zeith.hammerlib.annotations.ExposedToLevelAction;
import org.zeith.hammerlib.api.io.NBTSerializable;
import org.zeith.hammerlib.util.java.reflection.SerializableMethodHandle;
import org.zeith.hammerlib.util.mcf.LogicalSidePredictor;

import static dev.zeith.lzvm.op.LzVarOp.readOnly;

public class SealInstTillSoil
		extends SealEffectInstance<SealEffectTillSoil>
		implements IServerTickingSealInstance
{
	@NBTSerializable
	public final PosCursor cursor = new PosCursor();
	
	protected BlockPos lastPos = BlockPos.ZERO;
	public final LzExpression onWork;
	
	public SealInstTillSoil(ISealEntity seal, SealEffectTillSoil config)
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
	
	@ExposedToLevelAction
	public static void doTill(GlobalPos gpos)
	{
		ServerLevel level = LogicalSidePredictor.getLevel(gpos.dimension());
		if(level == null) return;
		var pos = gpos.pos();
		
		var state = level.getBlockState(pos);
		if(state.is(TTBlocks.GRASS_AMBIENT)) state = Blocks.GRASS_BLOCK.defaultBlockState();
		
		BlockHitResult bhr = new BlockHitResult(Vec3.atLowerCornerWithOffset(pos, 0.5, 1.0, 0.5), Direction.UP, pos, false);
		UseOnContext ctx = new UseOnContext(level, null, InteractionHand.MAIN_HAND, Items.IRON_HOE.getDefaultInstance(), bhr);
		
		BlockState toolModifiedState = state.getToolModifiedState(ctx, ItemAbilities.HOE_TILL, false);
		if(toolModifiedState == null) return;
		
		level.playSound(null, pos, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1.0F, 1.0F);
		level.setBlock(pos, toolModifiedState, 11);
		level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(null, toolModifiedState));
	}
	
	@Override
	public void updateServer(ServerLevel level)
	{
		if(seal.tickCount() % config.interval() != 0) return;
		defineWorkingArea();
		
		var sealPos = seal.getSealPos();
		
		for(int i = 0; i < 8; i++)
		{
			var pos = cursor.next().immutable();
			if(!level.isLoaded(pos)) continue;
			
			var state = level.getBlockState(pos);
			if(state.is(TTBlocks.GRASS_AMBIENT)) state = Blocks.GRASS_BLOCK.defaultBlockState();
			
			BlockHitResult bhr = new BlockHitResult(Vec3.atLowerCornerWithOffset(pos, 0.5, 1.0, 0.5), Direction.UP, pos, false);
			UseOnContext ctx = new UseOnContext(level, null, InteractionHand.MAIN_HAND, Items.IRON_HOE.getDefaultInstance(), bhr);
			
			BlockState toolModifiedState = state.getToolModifiedState(ctx, ItemAbilities.HOE_TILL, false);
			if(toolModifiedState == null) continue;
			
			level.sendParticles(new VisSparkleParticleOptions(pos.getX() + 0.5, pos.getY() + 0.99, pos.getZ() + 0.5, 0x63FF75),
					sealPos.getX() + 0.5, sealPos.getY() + 0.5, sealPos.getZ() + 0.5, 5, 0.25, 0.25, 0.25, 0.0
			);
			new MethodHandleLevelAction(
					SerializableMethodHandle.create(SealInstTillSoil.class, "doTill", null, GlobalPos.of(level.dimension(), pos))
			).delay(20 + (int) Mth.sqrt((float) pos.distSqr(sealPos))).enqueue(level);
			
			lastPos = pos;
			onWork.get();
			stayWorking();
			
			break;
		}
	}
	
	protected void defineWorkingArea()
	{
		int radius = config.radius();
		SealEffectInstance.fromSealAndRange(cursor, seal, radius, -2, 1);
	}
}