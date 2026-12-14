package dev.zeith.thaumadds.content.data;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;
import com.leclowndu93150.thaumaturge.api.capability.PlayerResearchAccess;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.InfoTA;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import java.util.Optional;

public record ShadowEnchantmentInfo(
		ScalableAspectList cost,
		ResourceLocation icon,
		Optional<ResourceLocation> requiredKnowledge
)
{
	public static Codec<ShadowEnchantmentInfo> CODEC = RecordCodecBuilder.create(inst -> inst
			.group(
					ScalableAspectList.CODEC.fieldOf("cost").forGetter(ShadowEnchantmentInfo::cost),
					ResourceLocation.CODEC.optionalFieldOf("icon", InfoTA.id("unknown")).forGetter(ShadowEnchantmentInfo::icon),
					ResourceLocation.CODEC.optionalFieldOf("required_knowledge").forGetter(ShadowEnchantmentInfo::requiredKnowledge)
			).apply(inst, ShadowEnchantmentInfo::new)
	);
	
	public AspectList getAspects(int lvl)
	{
		return cost.create(lvl);
	}
	
	public boolean canBeAppliedBy(Player player)
	{
		return requiredKnowledge.map(id ->
		{
			var acc = PlayerResearchAccess.of(player);
			return acc.knows(id) || acc.hasCompleted(id);
		}).orElse(true);
	}
}