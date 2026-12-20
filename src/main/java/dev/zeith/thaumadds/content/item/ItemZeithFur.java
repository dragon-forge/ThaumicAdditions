package dev.zeith.thaumadds.content.item;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.api.research.pool.AspectPoolAccess;
import com.leclowndu93150.thaumaturge.registry.TTSounds;
import dev.zeith.lzvm.molang.compiler.libs.MoLangEasing;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import java.util.*;

public class ItemZeithFur
		extends Item
{
	protected static final UUID ZEITH = new UUID(0x63fa4c485b564080L, 0x9727d5d59663e603L);
	
	public ItemZeithFur(Properties pProperties)
	{
		super(pProperties);
	}
	
	@Override
	public void appendHoverText(ItemStack pStack, TooltipContext pContext, List<Component> pTooltipComponents, TooltipFlag pTooltipFlag)
	{
		pTooltipComponents.add(Component.translatable("tooltip.thaumaturge.curio.read").withStyle(ChatFormatting.GRAY));
		pTooltipComponents.add(Component.translatable(getDescriptionId() + ".tip").withStyle(ChatFormatting.GRAY));
	}
	
	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand)
	{
		if(!(player instanceof ServerPlayer sp))
			return InteractionResultHolder.success(player.getItemInHand(hand));
		RandomSource random = sp.getRandom();
		float pitch = 0.45F + (random.nextFloat() - random.nextFloat()) * 0.1F;
		level.playSound(null, sp.getX(), sp.getY(), sp.getZ(), TTSounds.LEARN.get(), SoundSource.PLAYERS, 0.5F, pitch);
		
		var item = player.getItemInHand(hand);
		List<Holder<IAspect>> available = new ArrayList<>();
		for(var loc : level.registryAccess().registryOrThrow(IAspect.REGISTRY_KEY).asHolderIdMap())
			if(AspectPoolAccess.isDiscovered(player, loc))
				available.add(loc);
		if(available.isEmpty()) return InteractionResultHolder.fail(item);
		
		var rng = player.getRandom();
		int distinctTypes = 10 + rng.nextInt(12);
		int minAmount = 8;
		int maxAmount = 18;
		
		for(int i = 0; i < 2; i++)
		{
			List<Holder<IAspect>> aspectList = new LinkedList<>(available);
			var aspects = AspectList.EMPTY;
			for(int j = 0; j < distinctTypes && !aspectList.isEmpty(); j++)
			{
				Holder<IAspect> aspectToGive = aspectList.remove(rng.nextInt(aspectList.size()));
				int count = (int) Math.round(MoLangEasing.easeOutQuint(minAmount, maxAmount, rng.nextDouble()));
				aspects = aspects.add(aspectToGive, count);
			}
			
			if(!aspects.isEmpty())
				AspectPoolAccess.grantAll(sp, aspects);
		}
		
		if(!player.getUUID().equals(ZEITH)) item.consume(1, player);
		return InteractionResultHolder.sidedSuccess(item, level.isClientSide());
	}
}