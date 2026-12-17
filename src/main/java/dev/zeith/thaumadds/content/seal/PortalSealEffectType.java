package dev.zeith.thaumadds.content.seal;

import com.mojang.serialization.MapCodec;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.SealEffectType;
import dev.zeith.thaumadds.api.seal.effect.client.IClientSealRenderer;
import dev.zeith.thaumadds.client.render.seal.PortalSealRenderer;
import dev.zeith.thaumadds.content.seal.effects.SealEffectPortalConfigured;
import dev.zeith.thaumadds.content.seal.instances.SealInstPortal;

public class PortalSealEffectType
		extends SealEffectType<SealEffectPortalConfigured, SealInstPortal>
{
	@Override
	public MapCodec<SealEffectPortalConfigured> codec()
	{
		return SealEffectPortalConfigured.CODEC;
	}
	
	@Override
	public SealInstPortal createInstance(ISealEntity seal, SealEffectPortalConfigured effect)
	{
		return new SealInstPortal(seal, effect);
	}
	
	@Override
	protected IClientSealRenderer<SealInstPortal> createRenderer()
	{
		return new PortalSealRenderer();
	}
}