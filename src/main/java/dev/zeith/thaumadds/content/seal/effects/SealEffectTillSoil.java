package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.*;
import dev.zeith.thaumadds.init.SealEffectsTA;
import dev.zeith.thaumadds.util.world.PosCursor;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.ItemAbilities;
import org.zeith.hammerlib.api.io.NBTSerializable;

public class SealEffectTillSoil
		implements ISealEffectInstance
{
	protected final ISealEntity seal;
	protected final SealEffectTillSoilConfigured config;
	
	@NBTSerializable
	public final PosCursor cursor = new PosCursor();
	
	public SealEffectTillSoil(ISealEntity seal, SealEffectTillSoilConfigured config)
	{
		this.seal = seal;
		this.config = config;
		this.cursor.setAxes(Direction.Axis.Y, Direction.Axis.X);
	}
	
	@Override
	public void updateServer(ServerLevel level)
	{
		if(seal.tickCount() % 5 != 0) return;
		defineWorkingArea();
		
		for(int i = 0; i < 8; i++)
		{
			var pos = cursor.next().immutable();
			var state = level.getBlockState(pos);
			
			BlockHitResult bhr = new BlockHitResult(Vec3.atLowerCornerWithOffset(pos, 0.5, 1.0, 0.5), Direction.UP, pos, false);
			UseOnContext ctx = new UseOnContext(level, null, InteractionHand.MAIN_HAND, Items.IRON_HOE.getDefaultInstance(), bhr);
			
			BlockState toolModifiedState = state.getToolModifiedState(ctx, ItemAbilities.HOE_TILL, false);
			if(toolModifiedState == null) continue;
			
			level.playSound(null, pos, SoundEvents.HOE_TILL, SoundSource.BLOCKS, 1.0F, 1.0F);
			level.setBlock(pos, toolModifiedState, 11);
			level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(null, toolModifiedState));
			break;
		}
	}
	
	protected void defineWorkingArea()
	{
		int radius = config.radius();
		ISealEffectInstance.fromSealAndRange(cursor, seal, radius);
	}
	
	public record SealEffectTillSoilConfigured(int radius, float pollution, int pollutionChance)
			implements ISealEffect
	{
		public static final MapCodec<SealEffectTillSoilConfigured> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
				.group(
						Codec.intRange(1, 32).fieldOf("radius").forGetter(SealEffectTillSoilConfigured::radius),
						Codec.floatRange(0F, 1000F).fieldOf("pollution").forGetter(SealEffectTillSoilConfigured::pollution),
						Codec.intRange(0, Integer.MAX_VALUE).fieldOf("pollution_chance").forGetter(SealEffectTillSoilConfigured::pollutionChance)
				).apply(inst, SealEffectTillSoilConfigured::new)
		);
		
		@Override
		public ISealEffectType type()
		{
			return SealEffectsTA.TILL_SOIL;
		}
		
		@Override
		public ISealEffectInstance createInstance(ISealEntity seal)
		{
			return new SealEffectTillSoil(seal, this);
		}
	}
}