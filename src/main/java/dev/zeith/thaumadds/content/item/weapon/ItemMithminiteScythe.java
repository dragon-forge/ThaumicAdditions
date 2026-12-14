package dev.zeith.thaumadds.content.item.weapon;

import dev.zeith.thaumadds.api.item.*;
import dev.zeith.thaumadds.content.entity.EntityMithminiteScythe;
import dev.zeith.thaumadds.init.*;
import dev.zeith.thaumadds.net.C2SPacketLeftClickState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.zeith.hammerlib.core.adapter.TagAdapter;
import org.zeith.hammerlib.net.Network;

public class ItemMithminiteScythe
		extends SwordItem
		implements IRemoveDurabilityComponents, ILeftClickItem
{
	public ItemMithminiteScythe()
	{
		super(TiersTA.MITHRILIUM, new Item.Properties()
				.stacksTo(1)
				.attributes(SwordItem.createAttributes(TiersTA.MITHRILIUM, 6.0F, -2.8F))
				.component(DataComponents.UNBREAKABLE, new Unbreakable(true))
		);
		TagAdapter.bind(ItemTags.SWORDS, this);
	}
	
	@Override
	public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected)
	{
		if(pEntity instanceof ServerPlayer player && pStack.getOrDefault(DataComponentsTA.SWINGING, false))
		{
			// Stop swinging
			if(!pIsSelected || player.getMainHandItem() != pStack || !C2SPacketLeftClickState.isHoldingLeftClick(player))
			{
				pStack.remove(DataComponentsTA.SWINGING);
				return;
			}
			
			if(player.getCooldowns().isOnCooldown(this))
				return;
			
			shoot(player);
		}
	}
	
	@Override
	public void onLeftClick(ItemStack stack, ServerPlayer player, boolean isDown)
	{
		stack.set(DataComponentsTA.SWINGING, isDown);
		if(player.getCooldowns().isOnCooldown(this)) return;
		shoot(player);
	}
	
	protected boolean shoot(Player player)
	{
		if(player.getCooldowns().isOnCooldown(this))
			return false;
		
		player.getCooldowns().addCooldown(this, 7);
		EntityMithminiteScythe shot = new EntityMithminiteScythe(EntitiesTA.MITHMINITE_SCYTHE_PROJECTILE, player.level());
		shot.setOwner(player);
		
		int shift = player.getMainArm() == HumanoidArm.RIGHT ? -90 : 90;
		float yaw = player.getYRot() + shift, pitch = player.getXRot();
		float zd = Mth.cos(-yaw * Mth.DEG_TO_RAD);
		float xd = Mth.sin(-yaw * Mth.DEG_TO_RAD);
		float pd = -Mth.cos(-pitch * Mth.DEG_TO_RAD);
		float yd = Mth.sin(-pitch * Mth.DEG_TO_RAD);
		Vec3 sideOffset = new Vec3(xd * pd, yd, zd * pd).scale(0.145);
		Vec3 actualLook = player.getLookAngle().scale(0.4);
		
		shot.moveTo(player.getX(), player.getEyeY() - 0.25, player.getZ(), player.getYRot(), player.getXRot());
		shot.setPos(shot.getX() + sideOffset.x + actualLook.x, shot.getY() + actualLook.y, shot.getZ() + sideOffset.z + actualLook.z);
		shot.shoot(actualLook.x, actualLook.y, actualLook.z, 1.0F, 0.0F);
		
		shot.setShootAngles(player.getYRot(), player.getXRot());
		player.level().addFreshEntity(shot);
		player.level().playSound(null, player.blockPosition(), SoundsTA.MITHMINITE_SCYTHE, SoundSource.PLAYERS, 1.0F, 0.9F + player.getRandom().nextFloat() * 0.2F);
		Network.swingHand(player, InteractionHand.MAIN_HAND);
		
		return false;
	}
	
	@Override
	public boolean isEnchantable(ItemStack stack)
	{
		return true;
	}
}