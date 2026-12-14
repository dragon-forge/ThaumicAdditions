package dev.zeith.thaumadds.util;

import com.leclowndu93150.thaumaturge.api.aspect.AspectList;

public enum AspectSortRule
{
	BY_NAME_ASC
			{
				@Override
				public AspectList sort(AspectList list)
				{
					return AspectList.ofEntries(list.sortedByTag());
				}
			},
	BY_QUANTITY_DESC
			{
				@Override
				public AspectList sort(AspectList list)
				{
					return AspectList.ofEntries(list.sortedByAmount());
				}
			},
	BY_NAME_DESC
			{
				@Override
				public AspectList sort(AspectList list)
				{
					return AspectList.ofEntries(list.sortedByTag().reversed());
				}
			},
	BY_QUANTITY_ASC
			{
				@Override
				public AspectList sort(AspectList list)
				{
					return AspectList.ofEntries(list.sortedByAmount().reversed());
				}
			},
	;
	
	public abstract AspectList sort(AspectList list);
	
	public int id()
	{
		return ordinal();
	}
	
	public static AspectSortRule byId(int ordinal)
	{
		return switch(ordinal)
		{
			case 1 -> BY_QUANTITY_DESC;
			case 2 -> BY_NAME_DESC;
			case 3 -> BY_QUANTITY_ASC;
			default -> BY_NAME_ASC;
		};
	}
}