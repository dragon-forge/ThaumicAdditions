package dev.zeith.thaumadds.content.item;

import com.google.common.base.MoreObjects;
import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.api.essentia.IItemEssentia;
import dev.zeith.thaumadds.api.item.*;
import dev.zeith.thaumadds.client.render.ShadowBeamRenderer;
import dev.zeith.thaumadds.init.*;
import dev.zeith.thaumadds.net.S2CPacketShadowBeam;
import it.unimi.dsi.fastutil.objects.*;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.util.strategy.IdentityStrategy;
import org.zeith.hammerlib.event.listeners.TagsUpdateListener;
import org.zeith.hammerlib.net.*;

import java.util.*;

public class ItemShadowBeamStaff
		extends Item
		implements IAspectChargableItem, ILeftClickItem
{
	public static final int MAX_CHARGE = 500;
	private static final double RANGE = 80.0;
	private static final int SEGMENT_DAMAGE = 5;
	private static final int COOLDOWN = 20;
	
	public ItemShadowBeamStaff(Properties properties)
	{
		super(properties.stacksTo(1));
	}
	
	public static int chargeAmount(ItemStack stack)
	{
		return stack.getOrDefault(DataComponentsTA.SHADOW_BEAM_CHARGE, 0);
	}
	
	public static void spawnBeam(Level level, List<Vec3> points, int color, int lifespan)
	{
		if(level.isClientSide())
			ShadowBeamRenderer.add(level, points, color, lifespan);
		else
		{
			Vec3 center = points.stream().reduce(Vec3.ZERO, Vec3::add).scale(1.0 / points.size());
			Network.sendToArea(new HLTargetPoint(BlockPos.containing(center), 256, level), new S2CPacketShadowBeam(points, color, lifespan));
		}
	}
	
	@Override
	public AspectList getHeldAspects(ItemStack stack, HolderLookup.Provider registryAccess)
	{
		return heldAspects(stack, registryAccess);
	}
	
	private static AspectList heldAspects(ItemStack stack, HolderLookup.Provider registryAccess)
	{
		Holder<IAspect> alienis = registryAccess.holder(TTAspects.ALIENIS).orElse(null);
		int amount = chargeAmount(stack);
		return alienis != null && amount > 0
		       ? AspectList.EMPTY.add(alienis, amount)
		       : AspectList.EMPTY;
	}
	
	@Override
	public boolean canAcceptAspect(ItemStack stack, Holder<IAspect> aspect, HolderLookup.Provider registryAccess)
	{
		return aspect.is(TTAspects.ALIENIS);
	}
	
	@Override
	public int getMaxAspectCount(ItemStack stack, Holder<IAspect> aspect, HolderLookup.Provider registryAccess)
	{
		return canAcceptAspect(stack, aspect, registryAccess) ? MAX_CHARGE : 0;
	}
	
	@Override
	public int acceptAspect(ItemStack stack, Holder<IAspect> aspect, int amount, HolderLookup.Provider registryAccess)
	{
		if(!canAcceptAspect(stack, aspect, registryAccess) || amount <= 0)
			return 0;
		
		int accepted = Math.min(amount, MAX_CHARGE - chargeAmount(stack));
		if(accepted > 0)
			stack.set(DataComponentsTA.SHADOW_BEAM_CHARGE, chargeAmount(stack) + accepted);
		
		return accepted;
	}
	
	@Override
	public int extractAspect(ItemStack stack, Holder<IAspect> aspect, int amount, HolderLookup.Provider registryAccess)
	{
		if(!canAcceptAspect(stack, aspect, registryAccess) || amount <= 0)
			return 0;
		
		int extracted = Math.min(amount, chargeAmount(stack));
		if(extracted > 0)
		{
			int remaining = chargeAmount(stack) - extracted;
			if(remaining <= 0) stack.remove(DataComponentsTA.SHADOW_BEAM_CHARGE.get());
			else stack.set(DataComponentsTA.SHADOW_BEAM_CHARGE, remaining);
		}
		
		return extracted;
	}
	
	@Override
	public Holder<IAspect> getCurrentRequest(ItemStack stack, HolderLookup.Provider registryAccess)
	{
		return registryAccess.holder(TTAspects.ALIENIS).orElse(null);
	}
	
	public static IItemEssentia essentiaContainer(ItemStack stack, Void ignored)
	{
		return new IItemEssentia()
		{
			@Override
			public AspectList getAspects()
			{
				return heldAspects(stack, TagsUpdateListener.getRegistryAccess());
			}
			
			@Override
			public void setAspects(AspectList aspects)
			{
				int amount = aspects.entries().stream().filter(e -> e.aspect().is(TTAspects.ALIENIS)).mapToInt(AspectInstance::amount).sum();
				if(amount <= 0) stack.remove(DataComponentsTA.SHADOW_BEAM_CHARGE.get());
				else stack.set(DataComponentsTA.SHADOW_BEAM_CHARGE, Math.min(MAX_CHARGE, amount));
			}
			
			@Override
			public boolean countsTowardItemAspects()
			{
				return false;
			}
		};
	}
	
	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag)
	{
		var ref = MoreObjects.firstNonNull(context.registries(), TagsUpdateListener.getRegistryAccess()).holder(TTAspects.ALIENIS).orElse(null);
		if(ref != null)
			tooltip.add(AspectComponents.name(ref).append(": " + chargeAmount(stack) + " / " + MAX_CHARGE).withColor(ref.value().color()));
	}
	
	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
	{
		var it = player.getItemInHand(hand);
		int stored = chargeAmount(it);
		if(stored <= 0 && !player.hasInfiniteMaterials()) return InteractionResultHolder.pass(it);
		
		if(!level.isClientSide()) fire(level, player, it, RANGE);
		return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
	}
	
	@Override
	public void onLeftClick(ItemStack stack, ServerPlayer player, boolean isDown)
	{
		if(isDown)
		{
			int stored = chargeAmount(stack);
			if(stored <= 0 && !player.hasInfiniteMaterials() || player.getCooldowns().isOnCooldown(this)) return;
			fire(player.level(), player, stack, RANGE);
		}
	}
	
	public void fire(Level level, Player player, ItemStack stack, double range)
	{
		player.getCooldowns().addCooldown(this, COOLDOWN);
		int stored = chargeAmount(stack);
		if(stored <= 0 && !player.hasInfiniteMaterials()) return;
		
		List<Vec3> points = trace(player, range);
		if(points.size() < 2) return;
		points.set(0, points.getFirst().add(0, -0.5, 0));
		
		Object2IntMap<LivingEntity> strikes = new Object2IntOpenCustomHashMap<>(IdentityStrategy.IDENTITY);
		for(int i = 0; i < points.size() - 1; i++)
		{
			Vec3 start = points.get(i), end = points.get(i + 1);
			AABB bounds = new AABB(start, end).inflate(0.35);
			for(LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, bounds, e -> e != player && e.isAlive()))
				if(target.getBoundingBox().inflate(0.15).clip(start, end).isPresent())
					strikes.mergeInt(target, 1, Integer::sum);
		}
		strikes.forEach((target, count) -> target.hurt(level.damageSources().playerAttack(player), SEGMENT_DAMAGE * count));
		
		Vec3 center = Vec3.ZERO;
		for(Vec3 point : points) center = center.add(point);
		center = center.scale(1.0 / points.size());
		spawnBeam(level, points, 0xBE_12DFFF, 10);
		level.playSound(null, center.x, center.y, center.z, SoundsTA.SHADOW_BEAM, SoundSource.PLAYERS, 5.0F, 1.0F);
		
		if(!player.hasInfiniteMaterials())
		{
			if(stored <= 1) stack.remove(DataComponentsTA.SHADOW_BEAM_CHARGE.get());
			else stack.set(DataComponentsTA.SHADOW_BEAM_CHARGE, stored - 1);
		}
	}
	
	public static List<Vec3> trace(Player player, double remaining)
	{
		Level level = player.level();
		Vec3 start = player.getEyePosition();
		Vec3 direction = player.getLookAngle().normalize();
		List<Vec3> points = new ArrayList<>();
		points.add(start);
		for(int bounce = 0; bounce < 32 && remaining > 0.05; bounce++)
		{
			Vec3 end = start.add(direction.scale(remaining));
			BlockHitResult hit = level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
			if(hit.getType() != BlockHitResult.Type.BLOCK)
			{
				points.add(end);
				break;
			}
			
			Vec3 hitPos = hit.getLocation();
			points.add(hitPos);
			remaining -= start.distanceTo(hitPos);
			if(remaining <= 0.05) break;
			direction = switch(hit.getDirection().getAxis())
			{
				case X -> new Vec3(-direction.x, direction.y, direction.z);
				case Y -> new Vec3(direction.x, -direction.y, direction.z);
				case Z -> new Vec3(direction.x, direction.y, -direction.z);
			};
			start = hitPos.add(direction.scale(0.01));
		}
		return points;
	}
	
	@Override
	public boolean isEnchantable(ItemStack stack)
	{
		return true;
	}
	
	@Override
	public boolean isBookEnchantable(ItemStack stack, ItemStack book)
	{
		return false;
	}
}