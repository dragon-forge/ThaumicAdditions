package dev.zeith.thaumadds.compat.hammerlib.recipe;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import dev.zeith.thaumadds.util.AspectUtil;
import net.minecraft.resources.ResourceKey;
import org.zeith.hammerlib.event.recipe.RegisterRecipesEvent;

public abstract class BaseArcaneRecipeBuilder<R extends BaseArcaneRecipeBuilder<R>>
		extends BaseResearchGatedRecipeBuilder<R>
{
	protected int vis;
	protected AspectList aspects = AspectList.EMPTY;
	
	public BaseArcaneRecipeBuilder(RegisterRecipesEvent event)
	{
		super(event);
	}
	
	public R vis(int vis)
	{
		this.vis = vis;
		return (R) this;
	}
	
	public R primals(int amount)
	{
		return aspects(AspectUtil.primals(registries, amount));
	}
	
	public R aspect(ResourceKey<IAspect> aspect, int amount)
	{
		aspects = aspects.add(registries.holderOrThrow(aspect), amount);
		return (R) this;
	}
	
	public R aspects(AspectList aspects)
	{
		this.aspects = this.aspects.add(aspects);
		return (R) this;
	}
}
