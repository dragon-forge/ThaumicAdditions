package dev.zeith.thaumadds.content.item.belt;

import com.leclowndu93150.thaumaturge.api.items.RechargeAccess;
import dev.zeith.thaumadds.init.DataComponentsTA;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;

public class ItemBeltMeteor
		extends ItemBeltBase
{
	public static final int MAX_CHARGE = 300;
	private static final double DIVE_SPEED = 0.15;
	private static final int METEOR_RING_TICKS = 5;
	private static final double IMPACT_RADIUS = 8.0;
	
	public ItemBeltMeteor()
	{
		super(Rarity.EPIC, MAX_CHARGE, 0.2F, 1.5F);
	}
	
	@Override
	public float updateFallDistance(LivingEntity player, ItemStack belt, float fallDistance)
	{
		if(RechargeAccess.storedVis(belt) <= 0) return fallDistance;
		return fallDistance < 18 ? fallDistance / 9.0F : fallDistance * 0.5F;
	}
	
	@Override
	protected void onServerTick(Player player, ItemStack stack, boolean active)
	{
		int meteoring = stack.getOrDefault(DataComponentsTA.VARIABLE_INT.get(), 0);
		
		if(!player.onGround())
		{
			if(player.isShiftKeyDown() && player.getPose() == Pose.CROUCHING && active)
			{
				player.addDeltaMovement(new Vec3(0.0, -DIVE_SPEED, 0.0));
				
				if(player.level() instanceof ServerLevel sl)
				{
					var box = player.getBoundingBox().inflate(0.25);
					for(int i = 0; i < 3; ++i)
					{
						double x = Mth.lerp(sl.random.nextFloat(), box.minX, box.maxX);
						double y = Mth.lerp(sl.random.nextFloat(), box.minY, box.maxY);
						double z = Mth.lerp(sl.random.nextFloat(), box.minZ, box.maxZ);
						sl.sendParticles(ParticleTypes.FLAME, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
					}
				}
				
				stack.set(DataComponentsTA.VARIABLE_INT.get(), ++meteoring);
			} else if(meteoring != 0)
			{
				stack.set(DataComponentsTA.VARIABLE_INT.get(), 0);
			}
			return;
		}
		
		if(meteoring > METEOR_RING_TICKS)
		{
			for(int i = 0; i < 10; i++)
				consumeEnergy(player, stack);
			meteorImpact(player);
		}
		if(meteoring != 0) stack.set(DataComponentsTA.VARIABLE_INT.get(), 0);
	}
	
	private void meteorImpact(Player player)
	{
		Level level = player.level();
		Vec3 pos = player.position();
		
		var rand = level.random;
		level.playSound(null, pos.x(), pos.y(), pos.z(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 1.0F, 0.8F + (1.0F + (rand.nextFloat() - rand.nextFloat()) * 0.2F) * 0.7F);
		if(level instanceof ServerLevel sl)
			sl.sendParticles(ParticleTypes.EXPLOSION, pos.x(), pos.y(), pos.z(), 1, 0.0, 0.0, 0.0, 0.0);
		
		var box = new AABB(pos, pos).inflate(IMPACT_RADIUS + 1);
		
		for(Entity entity : level.getEntities(player, box))
		{
			if(!(entity instanceof LivingEntity target) || target == player) continue;
			
			float dist = entity.distanceTo(player);
			if(dist > IMPACT_RADIUS) continue;
			
			float f = 5.0F;
			double d0 = Math.sqrt(entity.distanceToSqr(pos)) / (double)f;
			double exposure = (1.0 - d0) * (double) Explosion.getSeenPercent(pos, entity);
			double damage = (exposure * exposure + exposure) * IMPACT_RADIUS + 1.0;
			
			target.hurt(player.damageSources().source(DamageTypes.EXPLOSION, player), (float) damage);
		}
	}
}