package dev.zeith.thaumadds.api.seal.effect;

import dev.zeith.thaumadds.api.seal.ISealEntity;

public abstract class BaseSealEffectInstance
		implements ISealEffectInstance
{
	protected final ISealEntity seal;
	
	public BaseSealEffectInstance(ISealEntity seal)
	{
		this.seal = seal;
	}
	
	@Override
	public ISealEntity getSeal()
	{
		return seal;
	}
}
