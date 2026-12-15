package dev.zeith.thaumadds.content.seal.effects;

import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.content.particle.VisSparkleParticleOptions;
import com.leclowndu93150.thaumaturge.registry.TTBlocks;
import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.init.SealEffectsTA;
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
import org.zeith.hammerlib.abstractions.actions.impl.MethodHandleLevelAction;
import org.zeith.hammerlib.annotations.ExposedToLevelAction;
import org.zeith.hammerlib.api.io.NBTSerializable;
import org.zeith.hammerlib.util.java.reflection.SerializableMethodHandle;
import org.zeith.hammerlib.util.mcf.LogicalSidePredictor;

public class SealEffectTillSoil
		extends SealEffectInstance<SealEffectTillSoil.SealEffectTillSoilConfigured>
{
	@NBTSerializable
	public final PosCursor cursor = new PosCursor();
	
	public SealEffectTillSoil(ISealEntity seal, SealEffectTillSoilConfigured config)
	{
		super(seal, config);
		this.cursor.setAxes(Direction.Axis.Y, Direction.Axis.X);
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
		if(seal.tickCount() % 10 != 0) return;
		defineWorkingArea();
		
		var random = level.random;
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
					SerializableMethodHandle.create(SealEffectTillSoil.class, "doTill", null, GlobalPos.of(level.dimension(), pos))
			).delay(20 + (int) Mth.sqrt((float) pos.distSqr(sealPos))).enqueue(level);
			
			if(config.pollutionChance > 0 && random.nextInt(config.pollutionChance) == 0)
				AuraHelper.polluteAura(level, pos, config.pollution, true);
			
			break;
		}
	}
	
	protected void defineWorkingArea()
	{
		int radius = config.radius();
		SealEffectInstance.fromSealAndRange(cursor, seal, radius, -2, 1);
	}
	
	public record SealEffectTillSoilConfigured(int radius, float pollution, int pollutionChance)
			implements ISealEffect<SealEffectTillSoil>
	{
		public static final MapCodec<SealEffectTillSoilConfigured> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
				.group(
						Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectTillSoilConfigured::radius),
						Codec.floatRange(0F, 1000F).fieldOf("pollution").forGetter(SealEffectTillSoilConfigured::pollution),
						Codec.intRange(0, Integer.MAX_VALUE).fieldOf("pollution_chance").forGetter(SealEffectTillSoilConfigured::pollutionChance)
				).apply(inst, SealEffectTillSoilConfigured::new)
		);
		
		@Override
		public SealEffectType<SealEffectTillSoilConfigured, SealEffectTillSoil> type()
		{
			return SealEffectsTA.TILL_SOIL;
		}
		
		@Override
		public SealEffectTillSoil createInstance(ISealEntity seal)
		{
			return new SealEffectTillSoil(seal, this);
		}
	}
}