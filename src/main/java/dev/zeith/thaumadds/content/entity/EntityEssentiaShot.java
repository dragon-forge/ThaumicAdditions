package dev.zeith.thaumadds.content.entity;

import com.google.common.base.MoreObjects;
import com.leclowndu93150.thaumaturge.api.aspect.*;
import dev.zeith.thaumadds.init.*;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.sounds.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;

public class EntityEssentiaShot
		extends ThrowableProjectile
{
	public static final EntityDataAccessor<Holder<IAspect>> ASPECT = SynchedEntityData.defineId(EntityEssentiaShot.class, EntityDataSerializersTA.ASPECT);
	
	private int amount;
	
	public EntityEssentiaShot(EntityType<? extends EntityEssentiaShot> type, Level level)
	{
		super(type, level);
	}
	
	public EntityEssentiaShot setup(LivingEntity shooter)
	{
		setOwner(shooter);
		moveTo(shooter.getX(), shooter.getEyeY() - 0.1F, shooter.getZ(), getYRot(), getXRot());
		return this;
	}
	
	public void setPayload(Holder<IAspect> aspect, int amount)
	{
		this.entityData.set(ASPECT, aspect);
		this.amount = amount;
	}
	
	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder)
	{
		builder.define(ASPECT, registryAccess().holderOrThrow(TTAspects.AER));
	}
	
	@Override
	public void addAdditionalSaveData(CompoundTag tag)
	{
		super.addAdditionalSaveData(tag);
		AspectUtil.writeAspect(tag, "Aspect", entityData.get(ASPECT));
		tag.putInt("Amount", amount);
	}
	
	@Override
	public void readAdditionalSaveData(CompoundTag tag)
	{
		super.readAdditionalSaveData(tag);
		amount = tag.getInt("Amount");
		entityData.set(ASPECT, MoreObjects.firstNonNull(
				AspectUtil.readAspect(tag, "Aspect", registryAccess()),
				registryAccess().holderOrThrow(TTAspects.AER)
		));
	}
	
	@Override
	public void tick()
	{
		super.tick();
		
		if(level().isClientSide())
			particleTrail();
	}
	
	private void particleTrail()
	{
		int color = entityData.get(ASPECT).value().color();
		if(color == -1) return;
		
		var vel = getDeltaMovement();
		
		int seg = 4;
		for(int i = 0; i <= seg; i++)
		{
			float slide = i / (float) seg;
			level().addParticle(ColorParticleOption.create(ParticlesTA.ESSENTIA_SHOT, color),
					Mth.lerp(slide, xOld, getX()),
					Mth.lerp(slide, yOld, getY()),
					Mth.lerp(slide, zOld, getZ()),
					vel.x, vel.y, vel.z
			);
		}
	}
	
	@Override
	protected void onHit(HitResult pResult)
	{
		if(tickCount < 2) return;
		
		var level = level();
		
		if(!level.isClientSide())
		{
			if(pResult instanceof EntityHitResult ehr && ehr.getEntity() instanceof LivingEntity le)
				AspectUtil.applyAspectEffects(le, ItemStack.EMPTY, AspectList.of(new AspectInstance(entityData.get(ASPECT), amount)));
			level.playSound(null, getX(), getY(), getZ(), SoundEvents.SLIME_SQUISH, SoundSource.PLAYERS, 1.0F, 1.0F);
		}
		
		discard();
	}
}