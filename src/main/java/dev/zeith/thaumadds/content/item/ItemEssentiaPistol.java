package dev.zeith.thaumadds.content.item;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.api.essentia.EssentiaList;
import com.leclowndu93150.thaumaturge.content.essentia.jar.JarItem;
import com.leclowndu93150.thaumaturge.registry.TTDataComponents;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.api.aspect.effect.IAspectEffect;
import dev.zeith.thaumadds.content.entity.EntityEssentiaShot;
import dev.zeith.thaumadds.init.*;
import dev.zeith.thaumadds.util.world.*;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import org.zeith.hammerlib.util.java.DirectStorage;

import java.util.List;

public final class ItemEssentiaPistol
		extends Item
{
	public ItemEssentiaPistol(Properties pProperties)
	{
		super(pProperties.stacksTo(1));
	}
	
	public static void setJar(ItemStack pistol, ItemStack jar)
	{
		if(jar.isEmpty() || jar.getItem() instanceof JarItem)
			pistol.set(DataComponentsTA.STORED, new StoredItem(jar));
	}
	
	public static ItemStack getJar(ItemStack pistol)
	{
		return pistol.getOrDefault(DataComponentsTA.STORED, StoredItem.EMPTY).stack();
	}
	
	public static boolean isValidJar(ItemStack jar)
	{
		return getEffectFromJar(jar) != null;
	}
	
	public static IAspectEffect getEffectFromJar(ItemStack jar)
	{
		AspectList contents = jar.getOrDefault(TTDataComponents.ESSENTIA_CONTENTS, EssentiaList.EMPTY).contents();
		var e = contents.entries();
		if(e.size() != 1) return null;
		return e.getFirst().aspect().getData(DataMapsTA.ASPECT_EFFECTS);
	}
	
	@Override
	public void appendHoverText(ItemStack pStack, TooltipContext pContext, List<Component> pTooltipComponents, TooltipFlag pTooltipFlag)
	{
		int i = pStack.getOrDefault(DataComponentsTA.VIS_PAYLOAD, 1);
		pTooltipComponents.add(Component.translatable("tooltip." + InfoTA.MOD_ID + ".essentia_pistol.shoot", i).withStyle(ChatFormatting.GRAY));
		var jar = getJar(pStack);
		if(!jar.isEmpty() && jar.getItem() instanceof JarItem)
		{
			pTooltipComponents.add(Component.literal("  ").append(jar.getHoverName()).withStyle(ChatFormatting.GRAY));
			
			for(AspectInstance inst : jar.getOrDefault(TTDataComponents.ESSENTIA_CONTENTS, EssentiaList.EMPTY).contents().entries())
			{
				pTooltipComponents.add(Component
						.literal("  ")
						.append(AspectComponents.name(inst.aspect()))
						.append(" x" + inst.amount())
						.withColor(inst.aspect().value().color())
				);
			}
		}
	}
	
	@Override
	public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand)
	{
		if(pPlayer.isShiftKeyDown())
		{
			var item = pPlayer.getItemInHand(pUsedHand);
			if(pUsedHand != InteractionHand.MAIN_HAND)
				return InteractionResultHolder.pass(item);
			
			if(pPlayer instanceof ServerPlayer sp)
			{
				final int slot = pPlayer.getInventory().selected;
				if(!pPlayer.getInventory().getItem(slot).is(this))
					return InteractionResultHolder.pass(item);
				ContainerTypesTA.ESSENTIA_PISTOL.open(sp, getDescription(), new OpenedPistolInfo(slot));
			}
			return InteractionResultHolder.sidedSuccess(pPlayer.getItemInHand(pUsedHand), pLevel.isClientSide());
		}

		if(!pLevel.isClientSide())
			shoot(pLevel, pPlayer, pUsedHand);

		return super.use(pLevel, pPlayer, pUsedHand);
	}
	
	private void shoot(Level pLevel, Player pPlayer, InteractionHand handIn)
	{
		var stack = pPlayer.getItemInHand(handIn);
		var jarStack = getJar(stack);
		AspectList contents = jarStack.getOrDefault(TTDataComponents.ESSENTIA_CONTENTS, EssentiaList.EMPTY).contents();

		if(contents.entries().isEmpty() || contents.totalAmount() <= 0) return;

		var entry = contents.entries().getFirst();
		int amt = Math.min(stack.getOrDefault(DataComponentsTA.VIS_PAYLOAD, 1), entry.amount());

		EntityEssentiaShot shot = new EntityEssentiaShot(EntitiesTA.ESSENTIA_SHOT, pLevel).setup(pPlayer);
		shot.setPayload(entry.aspect(), amt);

		var hs = pPlayer.getMainArm();
		int shift = (hs == HumanoidArm.RIGHT && handIn == InteractionHand.MAIN_HAND) || (hs == HumanoidArm.LEFT && handIn == InteractionHand.OFF_HAND) ? -90 : 90;

		float yaw = pPlayer.getYRot() + shift, pitch = pPlayer.getXRot();
		float zd = Mth.cos(-yaw * Mth.DEG_TO_RAD);
		float xd = Mth.sin(-yaw * Mth.DEG_TO_RAD);
		float pd = -Mth.cos(-pitch * Mth.DEG_TO_RAD);
		float yd = Mth.sin(-pitch * Mth.DEG_TO_RAD);
		Vec3 look = new Vec3(xd * pd, yd, zd * pd);
		Vec3 actualLook = pPlayer.getLookAngle().scale(0.4);

		shot.setPos(shot.getX() + look.x * 0.45 + actualLook.x, shot.getY() + actualLook.y, shot.getZ() + look.z * 0.45 + actualLook.z);
		shot.shoot(actualLook.x, actualLook.y, actualLook.z, 1.5F, 0.0F);

		pLevel.addFreshEntity(shot);

		if(!pPlayer.hasInfiniteMaterials())
		{
			jarStack.set(TTDataComponents.ESSENTIA_CONTENTS, new EssentiaList(contents.remove(entry.aspect(), amt)));
			setJar(stack, jarStack);
		}

		pLevel.playSound(null, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(), SoundsTA.ESSENTIA_PISTOL_SHOOT, SoundSource.PLAYERS, 1.0F, 1.0F);
		pPlayer.getCooldowns().addCooldown(this, 10);
	}

	@Override
	public void onDestroyed(ItemEntity pItemEntity)
	{
		var jar = getJar(pItemEntity.getItem());
		if(!jar.isEmpty()) ItemUtils.onContainerDestroyed(pItemEntity, List.of(jar));
	}
	
	public record OpenedPistolInfo(int inventorySlot)
	{
		public static final StreamCodec<RegistryFriendlyByteBuf, OpenedPistolInfo> STREAM_CODEC = StreamCodec.composite(
				ByteBufCodecs.INT, OpenedPistolInfo::inventorySlot,
				OpenedPistolInfo::new
		);
		
		public IItemHandlerModifiable createHandler(Inventory inventory, Runnable onChanged)
		{
			return ItemHandlerWrapper.oneSlot(DirectStorage.create(st ->
							{
								setJar(inventory, st);
								onChanged.run();
							}, () -> getJar(inventory)
					), 1, ItemEssentiaPistol::isValidJar
			);
		}
		
		public int getVisPayload(Inventory inventory)
		{
			return get(inventory).getOrDefault(DataComponentsTA.VIS_PAYLOAD, 1);
		}
		
		public boolean setVisPayload(Inventory inventory, int size)
		{
			if(size < 0 || size > 32)
				return false;
			var pistol = get(inventory).copy();
			if(pistol.isEmpty()) return false;
			pistol.set(DataComponentsTA.VIS_PAYLOAD, size);
			inventory.setItem(inventorySlot, pistol);
			return true;
		}
		
		public boolean setJar(Inventory inventory, ItemStack jar)
		{
			var pistol = get(inventory).copy();
			if(pistol.isEmpty()) return false;
			ItemEssentiaPistol.setJar(pistol, jar);
			inventory.setItem(inventorySlot, pistol);
			return true;
		}
		
		public ItemStack getJar(Inventory inventory)
		{
			return ItemEssentiaPistol.getJar(get(inventory));
		}
		
		public ItemStack get(Inventory inventory)
		{
			var st = inventory.getItem(inventorySlot);
			if(!(st.getItem() instanceof ItemEssentiaPistol)) return ItemStack.EMPTY;
			return st;
		}
	}
}