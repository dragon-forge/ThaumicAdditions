package dev.zeith.thaumadds.api.utils;

import java.util.*;

public class FixedSizeList<T>
		extends AbstractList<T>
		implements RandomAccess
{
	private final Object[] elements;
	
	public FixedSizeList(int size)
	{
		this.elements = new Object[size];
	}
	
	@Override
	public void clear()
	{
		Arrays.fill(elements, null);
	}
	
	@Override
	@SuppressWarnings("unchecked")
	public T get(int index)
	{
		return (T) elements[index];
	}
	
	@Override
	public T set(int index, T element)
	{
		T old = get(index);
		elements[index] = element;
		return old;
	}
	
	@Override
	public int size()
	{
		return elements.length;
	}
}