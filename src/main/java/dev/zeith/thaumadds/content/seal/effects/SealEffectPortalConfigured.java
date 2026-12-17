package dev.zeith.thaumadds.content.seal.effects;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.ISealEffect;
import dev.zeith.thaumadds.content.seal.PortalSealEffectType;
import dev.zeith.thaumadds.content.seal.instances.SealInstPortal;
import dev.zeith.thaumadds.init.SealEffectsTA;
import dev.zeith.thaumadds.util.MoExpression;

public record SealEffectPortalConfigured(int channelIndex, int viewDistance, int cooldown, MoExpression onWork)
		implements ISealEffect<SealInstPortal>
{
	public static final MapCodec<SealEffectPortalConfigured> CODEC = RecordCodecBuilder.mapCodec(inst -> inst
			.group(
					Codec.intRange(-1, 32).fieldOf("channel_index").forGetter(SealEffectPortalConfigured::channelIndex),
					Codec.intRange(0, 48).fieldOf("view_distance").forGetter(SealEffectPortalConfigured::viewDistance),
					ISealEffect.COOLDOWN.forGetter(SealEffectPortalConfigured::cooldown),
					ISealEffect.ON_WORK.forGetter(SealEffectPortalConfigured::onWork)
			).apply(inst, SealEffectPortalConfigured::new)
	);
	
	@Override
	public PortalSealEffectType type()
	{
		return SealEffectsTA.PORTAL;
	}
	
	@Override
	public SealInstPortal createInstance(ISealEntity seal)
	{
		return new SealInstPortal(seal, this);
	}
}
