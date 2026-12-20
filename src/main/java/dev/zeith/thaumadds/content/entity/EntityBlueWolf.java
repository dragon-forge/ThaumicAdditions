package dev.zeith.thaumadds.content.entity;

import com.leclowndu93150.thaumaturge.content.effect.Effects;
import dev.zeith.thaumadds.init.EntitiesTA;
import dev.zeith.thaumadds.net.S2CPacketTransformWolf;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.animal.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.zeith.hammerlib.abstractions.actions.impl.MethodHandleLevelAction;
import org.zeith.hammerlib.annotations.ExposedToLevelAction;
import org.zeith.hammerlib.net.Network;
import org.zeith.hammerlib.util.java.reflection.SerializableMethodHandle;
import org.zeith.hammerlib.util.mcf.LogicalSidePredictor;

import java.util.UUID;

public class EntityBlueWolf
		extends Wolf
{
	public EntityBlueWolf(EntityType<? extends EntityBlueWolf> type, Level level)
	{
		super(type, level);
	}
	
	@ExposedToLevelAction
	public static void doTransform(ResourceLocation dimension, UUID wolfId)
	{
		ServerLevel level = LogicalSidePredictor.getLevel(ResourceKey.create(Registries.DIMENSION, dimension));
		if(level == null || !(level.getEntity(wolfId) instanceof Wolf wolf)) return;
		
		var blue = EntitiesTA.BLUE_WOLF.create(level);
		blue.moveTo(wolf.getX(), wolf.getY(), wolf.getZ(), wolf.getYRot(), wolf.getXRot());
		level.addFreshEntity(blue);
		Effects.bamf(level, wolf.position()).withSound().fancy().send();
		wolf.discard();
	}
	
	public static AttributeSupplier.Builder createAttributes()
	{
		return Wolf.createAttributes()
		           .add(Attributes.MOVEMENT_SPEED, 0.3F)
		           .add(Attributes.MAX_HEALTH, 20.0)
		           .add(Attributes.ATTACK_DAMAGE, 5.0);
	}
	
	public static void transform(Wolf wolf)
	{
		if(wolf.level() instanceof ServerLevel sl && !(wolf instanceof EntityBlueWolf))
		{
			wolf.setNoAi(true);
			Network.sendToTracking(wolf, new S2CPacketTransformWolf(wolf.getId()));
			new MethodHandleLevelAction(SerializableMethodHandle.create(
					EntityBlueWolf.class,
					"doTransform",
					null,
					sl.dimension().location(),
					wolf.getUUID()
			)).delay(60).enqueue(sl);
		}
	}
	
	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand)
	{
		return InteractionResult.PASS;
	}
	
	@Override
	public boolean canMate(Animal otherAnimal)
	{
		return false;
	}
	
	@Override
	public boolean removeWhenFarAway(double distanceToPlayer)
	{
		return false;
	}
}