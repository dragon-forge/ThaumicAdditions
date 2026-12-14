package dev.zeith.thaumadds.util;

import net.minecraft.util.Mth;

public class LerpController
{
	public float increment = 0.1F;
	public float decrement = 0.1F;
	
	private boolean shouldIncrement;
	private float prevValue;
	private float value;
	
	public void tick()
	{
		this.prevValue = this.value;
		
		if(!this.shouldIncrement && this.value > 0.0F)
		{
			this.value = Math.max(this.value - decrement, 0.0F);
		} else if(this.shouldIncrement && this.value < 1.0F)
		{
			this.value = Math.min(this.value + increment, 1.0F);
		}
	}
	
	public float getOpenness(float pPartialTicks)
	{
		return Mth.lerp(pPartialTicks, this.prevValue, this.value);
	}
	
	public void setIncremental(boolean increment)
	{
		this.shouldIncrement = increment;
	}
}