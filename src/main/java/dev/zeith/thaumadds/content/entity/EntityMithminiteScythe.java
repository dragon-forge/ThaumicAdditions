package dev.zeith.thaumadds.content.entity;

import dev.zeith.lzvm.op.LzVarOp;
import dev.zeith.thaumadds.init.*;
import net.minecraft.network.syncher.*;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammeranims.api.animation.interp.Query;
import org.zeith.hammeranims.api.animsys.*;
import org.zeith.hammeranims.api.animsys.layer.AnimationLayer;
import org.zeith.hammeranims.api.tile.IAnimatedEntity;

public class EntityMithminiteScythe
		extends ThrowableProjectile
		implements IAnimatedEntity
{
	public static final EntityDataAccessor<Float> SHOOT_YAW = SynchedEntityData.defineId(EntityMithminiteScythe.class, EntityDataSerializers.FLOAT);
	public static final EntityDataAccessor<Float> SHOOT_PITCH = SynchedEntityData.defineId(EntityMithminiteScythe.class, EntityDataSerializers.FLOAT);
	public static final EntityDataAccessor<Integer> MAX_AGE = SynchedEntityData.defineId(EntityMithminiteScythe.class, EntityDataSerializers.INT);
	
	protected final AnimationSystem animations = AnimationSystem.create(this);
	
	private boolean hasHit;
	
	public EntityMithminiteScythe(EntityType<? extends EntityMithminiteScythe> type, Level level)
	{
		super(type, level);
		setNoGravity(true);
		noPhysics = true;
	}
	
	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder)
	{
		builder.define(SHOOT_YAW, 0.0F);
		builder.define(SHOOT_PITCH, 0.0F);
		builder.define(MAX_AGE, 120);
	}
	
	public void setShootAngles(float yaw, float pitch)
	{
		entityData.set(SHOOT_YAW, yaw);
		entityData.set(SHOOT_PITCH, pitch);
	}
	
	public void setMaxAge(int age)
	{
		entityData.set(MAX_AGE, age);
	}
	
	public float getShootYaw()
	{
		return entityData.get(SHOOT_YAW);
	}
	
	public float getShootPitch()
	{
		return entityData.get(SHOOT_PITCH);
	}
	
	public int getMaxAge()
	{
		return entityData.get(MAX_AGE);
	}
	
	@Override
	public void tick()
	{
		super.tick();
		if(level().isClientSide())
			fx();
		if(tickCount >= getMaxAge())
			discard();
	}
	
	@Override
	protected double getDefaultGravity()
	{
		return 0.0;
	}
	
	@Override
	protected boolean canHitEntity(Entity entity)
	{
		return super.canHitEntity(entity) && entity != getOwner() && !hasHit;
	}
	
	@Override
	protected void onHitEntity(EntityHitResult result)
	{
		super.onHitEntity(result);
		if(level().isClientSide() || hasHit)
			return;
		
		Entity target = result.getEntity();
		if(target instanceof LivingEntity living && living.isAlive())
		{
			Entity owner = getOwner();
			DamageSource source = owner instanceof Player attacker
			                      ? level().damageSources().playerAttack(attacker)
			                      : level().damageSources().magic();
			living.hurt(source, 14.0F);
		}
		stopAndFade();
	}
	
	@Override
	protected void onHit(HitResult result)
	{
		super.onHit(result);
		if(!level().isClientSide())
			stopAndFade();
	}
	
	private void stopAndFade()
	{
		hasHit = true;
		setMaxAge(tickCount + 15);
		setDeltaMovement(0, 0, 0);
		setNoGravity(true);
	}
	
	public float getAlpha(float partialTime)
	{
		int maxAge = getMaxAge();
		if(maxAge == 0) return 0.0F;
		return Mth.clamp((maxAge - tickCount - partialTime) / 15.0F, 0.0F, 1.0F);
	}
	
	@Override
	public @NotNull Query createQuery()
	{
		var q = IAnimatedEntity.super.createQuery();
		q.setVariable("query.x_rot", LzVarOp.readOnly(this::getShootPitch));
		q.setVariable("query.y_rot", LzVarOp.readOnly(this::getShootYaw));
		q.setVariable("query.spin", LzVarOp.readOnly(() -> (tickCount + q.partialTicks) * 40.0));
		return q;
	}
	
	@Override
	public void setupSystem(AnimationSystem.Builder builder)
	{
		builder.geometry(GeometryTA.MITHMINITE_SCYTHE);
		builder.addLayers(AnimationLayer.builder(CommonLayerNames.AMBIENT).initialAnimation(AnimationsTA.MITHMINITE_SCYTHE.holder("spinner")));
	}
	
	@Override
	public AnimationSystem getAnimationSystem()
	{
		return animations;
	}
	
	public void fx()
	{
		boolean disappear = getAlpha(0.0F) < 1.0F;
		
		if(disappear || tickCount % 2 == 0)
		{
			var world = level();
			var rand = random;
			
			for(int i = 0; i < (disappear ? 4 : 1); ++i)
			{
				var pos = position().add(rand.nextFloat() - rand.nextFloat(), rand.nextFloat() - rand.nextFloat(), rand.nextFloat() - rand.nextFloat());
				world.addParticle(ParticlesTA.MITHMINITE_SCYTHE, pos.x, pos.y, pos.z, 0, 0, 0);
			}
		}
	}
}