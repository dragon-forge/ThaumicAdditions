package dev.zeith.thaumadds.content.item.tool;

import com.leclowndu93150.thaumaturge.api.items.*;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import dev.zeith.thaumadds.api.data.MirrorData;
import dev.zeith.thaumadds.content.item.base.ItemBaseRechargeable;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.*;

public class ItemWormholeMirror
		extends ItemBaseRechargeable
{
	public ItemWormholeMirror(Properties pProperties)
	{
		super(pProperties.stacksTo(1));
	}
	
	@Override
	public ChargeProfile getChargeProfile()
	{
		return new ChargeProfile(250, ChargeDisplay.ON_CHANGE);
	}
	
	@Override
	public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context)
	{
		var world = context.getLevel();
		var pos = context.getClickedPos();
		var mirror = MirrorData.get(world, pos);
		
		if(mirror != null)
		{
			if(context.getPlayer() instanceof ServerPlayer sp)
				useMirror(sp, context.getItemInHand(), mirror);
			return InteractionResult.sidedSuccess(world.isClientSide());
		}
		
		return InteractionResult.PASS;
	}
	
	private void useMirror(ServerPlayer player, ItemStack mirror, MirrorData data)
	{
		if(player == null || data == null) return;
		var level = player.serverLevel();
		
		var rand = player.getRandom();
		
		if(!data.isLinked() || data.linkPos() == null)
		{
			level.playSound(null, data.mirrorPos().pos(), TTSounds.JAR.get(), SoundSource.PLAYERS, 1.0F, 0.9F + rand.nextFloat() * 0.2F);
			return;
		}
		
		var server = level.getServer();
		var remoteWorld = server.getLevel(data.linkPos().dimension());
		if(remoteWorld == null || !(player.isCreative() || RechargeAccess.spendVis(mirror, 5)))
		{
			level.playSound(null, data.mirrorPos().pos(), TTSounds.JAR.get(), SoundSource.PLAYERS, 1.0F, 0.9F + rand.nextFloat() * 0.2F);
			return;
		}
		
		var linkPos = data.linkPos().pos();
		Vec3 targetPos = Vec3.atLowerCornerWithOffset(linkPos, 0.5, -0.8, 0.5);
		
		var cbb = remoteWorld.getBlockState(linkPos.below()).getCollisionShape(remoteWorld, linkPos.below());
		if(!cbb.isEmpty() && cbb.bounds().intersects(
				new AABB(
						targetPos.x - player.getBbWidth() / 2, targetPos.y,
						targetPos.z - player.getBbWidth() / 2, targetPos.x + player.getBbWidth() / 2, targetPos.y + player.getBbHeight(), targetPos.z + player.getBbWidth() / 2
				)
		)) targetPos = targetPos.add(0, 0.8F, 0);
		
		float yaw = player.getYHeadRot();
		float pitch = player.getXRot();
		var state = remoteWorld.getBlockState(linkPos);
		for(Property<?> prop : state.getProperties())
		{
			if(state.getValue(prop) instanceof Direction dir)
			{
				pitch = 0;
				switch(dir)
				{
					case UP ->
					{
						targetPos = targetPos.add(0, 1.0F, 0);
						pitch = player.getXRot();
					}
					case SOUTH -> yaw = 0;
					case NORTH -> yaw = 180;
					case WEST -> yaw = 90;
					case EAST -> yaw = -90;
				}
				break;
			}
		}
		
		float tpPitch = 0.8F + rand.nextFloat() * 0.4F;
		
		level.playSound(null, data.mirrorPos().pos(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, tpPitch);
		player.teleportTo(remoteWorld, targetPos.x, targetPos.y, targetPos.z, yaw, pitch);
		remoteWorld.playSound(null, data.linkPos().pos(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, tpPitch);
	}
}