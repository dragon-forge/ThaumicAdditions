package dev.zeith.thaumadds.content.item;

import com.leclowndu93150.thaumaturge.registry.TTSounds;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.content.data.*;
import dev.zeith.thaumadds.init.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.FastColor;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.AABB;

import java.util.*;

public class ItemEntityCell
		extends Item
{
	public ItemEntityCell(Properties pProperties)
	{
		super(pProperties.stacksTo(1));
	}
	
	public int getColor(ItemStack stack, int tintLayer)
	{
		if(tintLayer == 1 || tintLayer == 2)
		{
			CapturedEntity ce = stack.get(DataComponentsTA.CAPTURED_ENTITY);
			Holder<EntityType<?>> holder;
			EntityDualColorInfo info = ce == null || (holder = ce.type()) == null || !holder.isBound() ? EntityDualColorInfo.FALLBACK : EntityDualColorInfo.getInfo(holder);
			return FastColor.ARGB32.opaque(tintLayer == 1 ? info.primary() : info.secondary());
		}
		return 0xFFFFFFFF;
	}
	
	@Override
	public void appendHoverText(ItemStack pStack, TooltipContext pContext, List<Component> pTooltipComponents, TooltipFlag pTooltipFlag)
	{
		CapturedEntity ce = pStack.get(DataComponentsTA.CAPTURED_ENTITY);
		if(ce == null) return;
		pTooltipComponents.add(InfoTA.tooltip("captured_entity.name", ce.name()).withStyle(ChatFormatting.GRAY));
		pTooltipComponents.add(InfoTA.tooltip("captured_entity.health", Math.round(ce.health()), Math.round(ce.maxHealth())).withStyle(ChatFormatting.GRAY));
	}
	
	@Override
	public InteractionResult useOn(UseOnContext pContext)
	{
		var it = pContext.getItemInHand();
		var entity = it.get(DataComponentsTA.CAPTURED_ENTITY);
		if(entity == null) return InteractionResult.PASS;
		var level = pContext.getLevel();
		
		if(level instanceof ServerLevel sl)
		{
			boolean created = false;
			
			var pos = pContext.getClickLocation();
			
			var recreated = entity.create(sl, false);
			creation:
			if(recreated != null)
			{
				var face = pContext.getClickedFace();
				if(face.getAxis().isHorizontal())
				{
					float halfBb = recreated.getBbWidth() * 0.5F;
					pos = pos.add(
							face.getStepX() * halfBb,
							0,
							face.getStepZ() * halfBb
					);
				} else if(face == Direction.DOWN)
				{
					pos = pos.add(0, -recreated.getBbHeight(), 0);
				}
				
				recreated.moveTo(pos);
				
				AABB bb = recreated.getBoundingBox();
				
				if(!level.noCollision(bb))
					break creation;
				
				if(level.addFreshEntity(recreated))
				{
					it.remove(DataComponentsTA.CAPTURED_ENTITY);
					created = true;
				}
			}
			
			level.playSound(null, pos.x, pos.y, pos.z, created ? TTSounds.POOF.get() : TTSounds.WANDFAIL.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
		}
		
		return InteractionResult.sidedSuccess(level.isClientSide());
	}
	
	@Override
	public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity)
	{
		if(!(entity instanceof LivingEntity le)) return false;
		if(!(player instanceof ServerPlayer pl)) return true;
		
		var pos = entity.getBoundingBox().getCenter();
		if(pickUp(stack, le, pl))
			pl.level().playSound(null, pos.x, pos.y, pos.z, TTSounds.POOF.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
		else
			pl.level().playSound(null, pos.x, pos.y, pos.z, TTSounds.WANDFAIL.get(), SoundSource.PLAYERS, 0.5F, 1.0F);
		
		return true;
	}
	
	public boolean pickUp(ItemStack stack, LivingEntity entity, ServerPlayer player)
	{
		if(entity instanceof Player || entity == null || !entity.isAlive()) return false;
		if(entity.getType().is(TagsTA.EntityTypes.PICKUP_BLOCKLIST)) return false;
		boolean canCapture = !(entity instanceof OwnableEntity own) || Objects.equals(own.getOwnerUUID(), player.getUUID());
		if(!canCapture) return false;
		stack.set(DataComponentsTA.CAPTURED_ENTITY, CapturedEntity.of(entity));
		entity.discard();
		return true;
	}
}