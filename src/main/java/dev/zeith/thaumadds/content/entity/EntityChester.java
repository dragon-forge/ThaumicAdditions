package dev.zeith.thaumadds.content.entity;

import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import dev.zeith.lzvm.op.LzVarOp;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.content.container.ContainerChester;
import dev.zeith.thaumadds.init.*;
import dev.zeith.thaumadds.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.*;
import org.jetbrains.annotations.*;
import org.zeith.hammeranims.api.animation.interp.Query;
import org.zeith.hammeranims.api.animsys.*;
import org.zeith.hammeranims.api.animsys.layer.AnimationLayer;
import org.zeith.hammeranims.api.tile.IAnimatedEntity;
import org.zeith.hammerlib.api.inv.SimpleInventory;

import java.util.*;

public class EntityChester
		extends PathfinderMob
		implements IAnimatedEntity
{
	public static final int INVENTORY_SIZE = 36;
	
	private static final EntityDataAccessor<Boolean> DATA_IS_OPEN = SynchedEntityData.defineId(EntityChester.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> DATA_IS_HOPPING = SynchedEntityData.defineId(EntityChester.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> DATA_IS_EATING = SynchedEntityData.defineId(EntityChester.class, EntityDataSerializers.BOOLEAN);
	
	public final AnimationSystem animations = AnimationSystem.create(this);
	public final SimpleInventory inventory = new SimpleInventory(INVENTORY_SIZE);
	
	@Nullable
	public UUID owner;
	public boolean staying;
	
	protected int eatAnimCooldown;
	
	private int eatDelay;
	private int hopCooldown;
	
	public final LerpController lidController = new LerpController();
	public final LerpController hopController = new LerpController();
	public final LerpController eatController = new LerpController();
	
	public EntityChester(EntityType<? extends EntityChester> type, Level level)
	{
		super(type, level);
		setPersistenceRequired();
		hopController.decrement = 0.25F;
		eatController.decrement = 0.25F;
		eatController.increment = 0.15F;
		this.lookControl = new LookControl(this)
		{
			@Override
			protected boolean resetXRotOnTick()
			{
				return false;
			}
		};
	}
	
	@Override
	public void tick()
	{
		lidController.tick();
		hopController.tick();
		eatController.tick();
		
		boolean flag = onGround();
		
		super.tick();
		
		yBodyRot = yHeadRot;
		
		lidController.setIncremental(entityData.get(DATA_IS_OPEN));
		hopController.setIncremental(entityData.get(DATA_IS_HOPPING));
		eatController.setIncremental(entityData.get(DATA_IS_EATING));
	}
	
	public static AttributeSupplier.Builder createAttributes()
	{
		return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 50.0);
	}
	
	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder)
	{
		super.defineSynchedData(builder);
		builder.define(DATA_IS_OPEN, false);
		builder.define(DATA_IS_HOPPING, false);
		builder.define(DATA_IS_EATING, false);
	}
	
	@Override
	public boolean removeWhenFarAway(double distance)
	{
		return false;
	}
	
	@Override
	public void addAdditionalSaveData(CompoundTag tag)
	{
		super.addAdditionalSaveData(tag);
		
		tag.putBoolean("Stay", staying);
		if(owner != null)
			tag.putUUID("Owner", owner);
		
		tag.put("Items", inventory.serializeNBT(registryAccess()));
	}
	
	@Override
	public void readAdditionalSaveData(CompoundTag tag)
	{
		super.readAdditionalSaveData(tag);
		
		staying = tag.getBoolean("Stay");
		if(tag.hasUUID("Owner"))
			owner = tag.getUUID("Owner");
		
		inventory.deserializeNBT(registryAccess(), tag.getList("Items", Tag.TAG_COMPOUND));
	}
	
	@Override
	public boolean isInvulnerableTo(DamageSource source)
	{
		if(source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
		return source.is(DamageTypeTags.IS_DROWNING)
				|| source.is(DamageTypeTags.IS_FREEZING)
				|| source.is(DamageTypeTags.IS_LIGHTNING)
				|| source.is(DamageTypeTags.IS_FALL)
				|| (source.getDirectEntity() instanceof Player pl && Objects.equals(pl.getUUID(), owner));
	}
	
	@Override
	protected void dropCustomDeathLoot(ServerLevel pLevel, DamageSource pDamageSource, boolean pRecentlyHit)
	{
		for(int i = 0; i < INVENTORY_SIZE; ++i)
		{
			var stack = inventory.getItem(i);
			if(!stack.isEmpty())
			{
				inventory.setItem(i, ItemStack.EMPTY);
				spawnAtLocation(stack);
			}
		}
		
		spawnAtLocation(ItemsTA.CHESTER);
		
		super.dropCustomDeathLoot(pLevel, pDamageSource, pRecentlyHit);
	}
	
	private void playEatFX(boolean burp)
	{
		entityData.set(DATA_IS_EATING, true);
		eatAnimCooldown = 5;
		level().playSound(null, blockPosition(), burp ? SoundEvents.PLAYER_BURP : SoundEvents.GENERIC_EAT, SoundSource.AMBIENT, 0.5F, random.nextFloat() * 0.5F + 0.5F);
	}
	
	private void showHeartsOrSmokeFX(boolean hearts)
	{
		if(!(level() instanceof ServerLevel sl)) return;
		
		if(hearts)
			sl.sendParticles(ParticleTypes.HEART, getX(), getY() + getBbHeight() * 0.75, getZ(), 5, 0.4, 0.3, 0.4, 0.0);
		else
			sl.sendParticles(ParticleTypes.POOF, getX(), getY() + getBbHeight() * 0.5, getZ(), 8, 0.3, 0.3, 0.3, 0.0);
	}
	
	private void eatItems()
	{
		if(eatDelay > 0) return;
		
		eatDelay = 10 + random.nextInt(15);
		
		for(ItemEntity ie : level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(0.2F)))
		{
			if(ie.hasPickUpDelay()) continue;
			playEatFX(false);
			var item = ie.getItem();
			int count = item.getCount();
			var it = InventoryHelper.pushItemC(inventory, item);
			if(it.getCount() != count)
			{
				take(ie, it.getCount() - count);
				ie.setItem(it);
				if(it.isEmpty())
					ie.discard();
				break;
			}
		}
		
		if(getHealth() < getMaxHealth() * 0.5F)
			for(int i = 0; i < INVENTORY_SIZE; ++i)
			{
				var stack = inventory.getItem(i);
				if(stack.isEmpty() || !stack.has(DataComponents.FOOD)) continue;
				if(consumeFood(stack)) break;
			}
	}
	
	protected boolean consumeFood(ItemStack stack)
	{
		var food = stack.get(DataComponents.FOOD);
		if(food != null)
		{
			showHeartsOrSmokeFX(true);
			heal(food.nutrition());
			playEatFX(getHealth() >= getMaxHealth());
			eat(level(), stack);
			return true;
		}
		return false;
	}
	
	@Override
	public void aiStep()
	{
		super.aiStep();
		
		if(level().isClientSide() || isDeadOrDying()) return;
		
		if(eatAnimCooldown > 0 && --eatAnimCooldown <= 0)
			entityData.set(DATA_IS_EATING, false);
		
		if(eatDelay > 0) --eatDelay;
		eatItems();
		
		if(getY() < level().getMinBuildHeight() - 32.0)
		{
			discard();
			return;
		}
		
		ServerPlayer owner = this.owner == null || level().getServer() == null ? null : level().getServer().getPlayerList().getPlayer(this.owner);
		if(owner == null) return;
		
		if(entityData.get(DATA_IS_OPEN) && !(owner.containerMenu instanceof ContainerChester))
		{
			entityData.set(DATA_IS_OPEN, false);
			level().playSound(null, blockPosition(), SoundEvents.CHEST_CLOSE, SoundSource.AMBIENT, 0.1F, random.nextFloat() * 0.1F + 0.9F);
		}
		
		double dist = distanceTo(owner);
		
		if(!staying)
		{
			if(dist < 32)
				getLookControl().setLookAt(owner);
			
			if(dist > 20 || (isUnderWater() && dist > 8 && !owner.isUnderWater()))
				teleportToOwner(owner);
		}
		
		boolean moving = dist > 4;
		
		if(onGround())
		{
			if(moving && !staying && --hopCooldown <= 0)
			{
				hopCooldown = random.nextInt(10) + 5;
				
				double dx = (owner.getX() - getX()) / 16.0;
				double dz = (owner.getZ() - getZ()) / 16.0;
				var motion = getDeltaMovement();
				setDeltaMovement(Mth.clamp(dx, -0.2, 0.2), Math.max(motion.y, 0.5), Mth.clamp(dz, -0.2, 0.2));
				
				level().playSound(null, blockPosition(), SoundEvents.CHEST_CLOSE, SoundSource.AMBIENT, 0.1F, random.nextFloat() * 0.1F + 0.9F);
				
				entityData.set(DATA_IS_HOPPING, true);
			} else
				entityData.set(DATA_IS_HOPPING, false);
		}
	}
	
	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand)
	{
		var held = player.getItemInHand(hand);
		
		if(owner != null && !owner.equals(player.getUUID()))
		{
			if(!level().isClientSide() && player instanceof ServerPlayer sp)
				sp.displayClientMessage(Component.translatable("chat." + InfoTA.MOD_ID + ".chester.not_master"), false);
			return InteractionResult.SUCCESS;
		}
		
		if(owner == null && !level().isClientSide())
			owner = player.getUUID(); // claim unowned Chesters
		
		if(getHealth() < getMaxHealth() && consumeFood(held))
			return InteractionResult.CONSUME;
		
		if(!held.isEmpty() && held.is(ItemsTA.BONE_EYE))
		{
			player.swing(hand);
			
			if(level().isClientSide()) return InteractionResult.SUCCESS;
			
			if(player.isShiftKeyDown())
			{
				if(player instanceof ServerPlayer sp)
				{
					dropAllDeathLoot(sp.serverLevel(), level().damageSources().playerAttack(sp));
					discard();
				}
				level().playSound(null, blockPosition(), TTSounds.ZAP.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
			} else
			{
				staying = !staying;
				level().playSound(null, blockPosition(), TTSounds.KEY.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
				if(player instanceof ServerPlayer sp)
					sp.displayClientMessage(Component.translatable("chat." + InfoTA.MOD_ID + ".chester." + (staying ? "stay" : "follow")), true);
			}
			
			return InteractionResult.CONSUME;
		}
		
		if(!level().isClientSide())
		{
			level().playSound(null, blockPosition(), SoundEvents.CHEST_OPEN, SoundSource.AMBIENT, 0.1F, random.nextFloat() * 0.1F + 0.9F);
			
			if(player instanceof ServerPlayer sp)
			{
				ContainerTypesTA.CHESTER.open(sp, ItemsTA.CHESTER.getDescription(), getId());
				entityData.set(DATA_IS_OPEN, true);
			}
		}
		
		return InteractionResult.CONSUME;
	}
	
	@Override
	public void checkDespawn()
	{
	}
	
	@Override
	public @NotNull Query createQuery()
	{
		var q = IAnimatedEntity.super.createQuery();
		q.setVariable("query.open", LzVarOp.readOnly(() -> Math.min(
						1.0F,
						Math.max(lidController.getOpenness(q.partialTicks),
								Math.max(
										hopController.getOpenness(q.partialTicks) * 0.1F,
										eatController.getOpenness(q.partialTicks) * 0.25F
								)
						)
				))
		);
		q.setVariable("query.hop", LzVarOp.readOnly(() -> hopController.getOpenness(q.partialTicks)));
		return q;
	}
	
	@Override
	public void setupSystem(AnimationSystem.Builder builder)
	{
		builder.geometry(GeometryTA.CHESTER);
		builder.addLayers(AnimationLayer.builder(CommonLayerNames.AMBIENT).initialAnimation(AnimationsTA.CHESTER.holder("ambient")));
	}
	
	@Override
	public AnimationSystem getAnimationSystem()
	{
		return animations;
	}
	
	private void teleportToOwner(ServerPlayer owner)
	{
		BlockPos center = owner.blockPosition();
		
		if(teleportToAroundBlockPos(center))
		{
			var pos = blockPosition();
			
			level().playSound(null, pos, SoundEvents.ENDERMAN_TELEPORT, SoundSource.AMBIENT, 0.5F, 1.0F);
			showHeartsOrSmokeFX(false);
			
			AuraHelper.polluteAura(level(), pos, 0.25F, true);
		}
	}
	
	private boolean teleportToAroundBlockPos(BlockPos pPos)
	{
		for(int i = 0; i < 10; i++)
		{
			int j = this.random.nextIntBetweenInclusive(-3, 3);
			int k = this.random.nextIntBetweenInclusive(-3, 3);
			if(Math.abs(j) >= 2 || Math.abs(k) >= 2)
			{
				int l = this.random.nextIntBetweenInclusive(-1, 1);
				if(this.maybeTeleportTo(pPos.getX() + j, pPos.getY() + l, pPos.getZ() + k))
				{
					return true;
				}
			}
		}
		return false;
	}
	
	private boolean maybeTeleportTo(int pX, int pY, int pZ)
	{
		if(!this.canTeleportTo(new BlockPos(pX, pY, pZ)))
		{
			return false;
		} else
		{
			this.moveTo((double) pX + 0.5, pY, (double) pZ + 0.5, this.getYRot(), this.getXRot());
			this.navigation.stop();
			return true;
		}
	}
	
	private boolean canTeleportTo(BlockPos pPos)
	{
		PathType pathtype = WalkNodeEvaluator.getPathTypeStatic(this, pPos);
		if(pathtype != PathType.WALKABLE)
		{
			return false;
		} else
		{
			BlockState blockstate = this.level().getBlockState(pPos.below());
			if(blockstate.getBlock() instanceof LeavesBlock)
			{
				return false;
			} else
			{
				BlockPos blockpos = pPos.subtract(this.blockPosition());
				return this.level().noCollision(this, this.getBoundingBox().move(blockpos));
			}
		}
	}
}