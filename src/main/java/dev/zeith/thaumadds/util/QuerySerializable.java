package dev.zeith.thaumadds.util;

import com.google.common.collect.*;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import dev.zeith.lzvm.exception.LzVMOperationNotSupportedException;
import dev.zeith.lzvm.jvm.LzMath;
import dev.zeith.lzvm.op.*;
import dev.zeith.lzvm.program.*;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammeranims.api.animation.interp.*;
import org.zeith.hammerlib.api.io.ICompoundSerializable;

import java.util.*;
import java.util.function.Supplier;

@Slf4j
public class QuerySerializable
		extends Query
		implements ICompoundSerializable
{
	@Setter
	@Getter
	protected boolean loaded;
	
	protected final ISealEntity seal;
	protected final Runnable onChanged;
	
	protected final Map<String, StoredReadWriteVar> savedVariables = new HashMap<>();
	protected final Map<String, LzCallOp> functions = new HashMap<>();
	protected final SetMultimap<String, String> functionsPerModule = MultimapBuilder.hashKeys().hashSetValues().build();
	
	public QuerySerializable(ISealEntity seal, Runnable onChanged)
	{
		this.seal = seal;
		this.onChanged = onChanged;
	}
	
	@Override
	public LzVarOp findVar(String name)
	{
		return vars.computeIfAbsent(name, l ->
				{
					if(l.startsWith("query."))
					{
						log.warn("Tried accessing {} too early in seal @ {}", l, seal.getGlobalPos());
						return ReadonlyLzVarOp.ofBool(false);
					}
					return savedVariables.computeIfAbsent(l, StoredReadWriteVar::new);
				}
		);
	}
	
	@Override
	public LzCallOp findCall(String name, String descriptor)
	{
		return functions.get(name + descriptor);
	}
	
	public void register(Level level, Supplier<BlockPos> position)
	{
		setVariable("query.is_working", ReadonlyLzVarOp.ofBool(seal::isWorking));
		setVariable("query.x", LzVarOp.readOnly(() -> position.get().getX()));
		setVariable("query.y", LzVarOp.readOnly(() -> position.get().getY()));
		setVariable("query.z", LzVarOp.readOnly(() -> position.get().getZ()));
		setVariable("query.aura.base", LzVarOp.readOnly(() -> AuraHelper.getAuraBase(level, position.get())));
		setVariable("query.aura.vis", LzVarOp.readOnly(() -> AuraHelper.getVis(level, position.get())));
		setVariable("query.aura.flux", LzVarOp.readOnly(() -> AuraHelper.getFlux(level, position.get())));
		setVariable("query.aura.total", LzVarOp.readOnly(() -> AuraHelper.getTotalAura(level, position.get())));
		setVariable("query.aura.flux)saturation", LzVarOp.readOnly(() -> AuraHelper.getFluxSaturation(level, position.get())));
		setVariable("query.aura.remaining_capacity", LzVarOp.readOnly(() -> AuraHelper.capacityRemaining(level, position.get())));
	}
	
	public void purgeModules()
	{
		functions.keySet().removeAll(functionsPerModule.values());
	}
	
	public void registerFunction(String module, String name, ArgType returnType, LzCallOp op, ArgType... argTypes)
	{
		var insn = new LzCallInsn(name, returnType, argTypes);
		final String descriptor = insn.name + insn.descriptor;
		if(module != null) functionsPerModule.put(module, descriptor);
		functions.put(descriptor, op);
	}
	
	@Override
	public CompoundTag serializeNBT(@Nullable HolderLookup.Provider provider)
	{
		CompoundTag tag = new CompoundTag();
		for(var e : savedVariables.entrySet())
		{
			double d = e.getValue().get();
			if(LzMath.isNotZero(d)) tag.putDouble(e.getKey(), d);
		}
		return tag;
	}
	
	@Override
	public void deserializeNBT(@Nullable HolderLookup.Provider provider, CompoundTag nbt)
	{
		for(String key : nbt.getAllKeys())
			if(findVar(key) instanceof ReadWriteVariable rw)
				rw.set(nbt.getDouble(key));
	}
	
	public class StoredReadWriteVar
			implements LzVarOp
	{
		protected double val;
		protected final String name;
		
		public StoredReadWriteVar(String name)
		{
			this.name = name;
		}
		
		@Override
		public double get()
				throws LzVMOperationNotSupportedException
		{
			return val;
		}
		
		@Override
		public void set(double value)
				throws LzVMOperationNotSupportedException
		{
			double prev = val;
			val = value;
			if(val != prev)
				onChanged.run();
		}
		
		@Override
		public void reset()
		{
			set(0.0);
		}
		
		@Override
		public String toString()
		{
			return name + "=" + get();
		}
	}
}