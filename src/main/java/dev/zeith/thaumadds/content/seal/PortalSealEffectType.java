package dev.zeith.thaumadds.content.seal;

import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.api.seal.effect.SealEffectType;
import dev.zeith.thaumadds.api.seal.effect.client.IClientSealRenderer;
import dev.zeith.thaumadds.client.render.seal.PortalSealRenderer;
import dev.zeith.thaumadds.content.seal.effects.SealEffectPortal;

public class PortalSealEffectType
		extends SealEffectType<SealEffectPortal.SealEffectPortalConfigured, SealEffectPortal>
{
	@Override
	public MapCodec<SealEffectPortal.SealEffectPortalConfigured> codec()
	{
		return SealEffectPortal.SealEffectPortalConfigured.CODEC;
	}
	
	@Override
	protected IClientSealRenderer<SealEffectPortal> createRenderer()
	{
		return new PortalSealRenderer();
	}
}