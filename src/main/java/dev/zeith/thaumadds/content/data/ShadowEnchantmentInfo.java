package dev.zeith.thaumadds.content.data;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.capability.PlayerResearchAccess;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.lzvm.jvm.LzMath;
import dev.zeith.thaumadds.InfoTA;
import dev.zeith.thaumadds.util.molang.MoExpression;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.*;
import org.zeith.hammeranims.api.animation.interp.Query;

import java.util.Optional;

public record ShadowEnchantmentInfo(
		ScalableAspectList cost,
		MoExpression condition,
		ResourceLocation icon,
		Optional<ResourceLocation> requiredKnowledge
)
{
	public static final ResourceLocation UNKNOWN_ICON = InfoTA.id("unknown");
	public static Codec<ShadowEnchantmentInfo> CODEC = RecordCodecBuilder.create(inst -> inst
			.group(
					ScalableAspectList.CODEC.fieldOf("cost").forGetter(ShadowEnchantmentInfo::cost),
					MoExpression.CODEC.optionalFieldOf("condition", MoExpression.ONE).forGetter(ShadowEnchantmentInfo::condition),
					ResourceLocation.CODEC.optionalFieldOf("icon", UNKNOWN_ICON).forGetter(ShadowEnchantmentInfo::icon),
					ResourceLocation.CODEC.optionalFieldOf("required_knowledge").forGetter(ShadowEnchantmentInfo::requiredKnowledge)
			).apply(inst, ShadowEnchantmentInfo::new)
	);
	
	public AspectList getAspects(@Nullable Query query, int lvl)
	{
		return cost.create(query, lvl);
	}
	
	public boolean canBeAppliedBy(@NotNull Query query, Player player)
	{
		return requiredKnowledge.map(id ->
		{
			var acc = PlayerResearchAccess.of(player);
			return acc.knows(id) || acc.hasCompleted(id);
		}).orElse(true) && LzMath.isNotZero(condition.factory().get().instantiate(query).get());
	}
}