package dev.zeith.thaumadds.util;

public class StackHelper
{
	public static boolean isPackageInStack(String packageName)
	{
		class Ok
				extends RuntimeException {}
		
		try
		{
			StackWalker.getInstance().forEach(sf ->
			{
				if(sf.getClassName().startsWith(packageName))
					throw new Ok();
			});
		} catch(Ok s)
		{
			return true;
		}
		
		return false;
	}
}