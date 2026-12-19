package dev.zeith.thaumadds.util;

import com.google.common.base.Suppliers;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import dev.zeith.lzvm.exception.LzVMOperationNotSupportedException;
import dev.zeith.lzvm.jvm.LzMath;
import dev.zeith.lzvm.op.*;
import dev.zeith.lzvm.program.LzCallInsn;
import dev.zeith.thaumadds.api.seal.*;
import dev.zeith.thaumadds.api.utils.funcs.IFunctionRegistry;
import dev.zeith.thaumadds.init.RegistriesTA;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammeranims.api.animation.interp.Query;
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
						log.warn("Tried accessing {} too early in seal @ {}", l, seal != null ? seal.getGlobalPos() : null);
						return ReadonlyLzVarOp.ofBool(false);
					}
					return savedVariables.computeIfAbsent(l, StoredReadWriteVar::new);
				}
		);
	}
	
	@Override
	public LzCallOp findCall(String name, String descriptor)
	{
		final String desc = name + descriptor;
		return new LzCallOp()
		{
			final Supplier<LzCallOp> delegate = Suppliers.memoize(() -> functions.getOrDefault(desc, LzCallOp.NO_OP));
			
			@Override
			public double call(Object[] args)
			{
				return delegate.get().call(args);
			}
		};
	}
	
	public void register(Level level)
	{
		var pos = seal.getSealPos();
		var center = seal.getSealBB().getCenter();
		var normal = seal.getSealNormald();
		setVariable("query.is_working", ReadonlyLzVarOp.ofBool(seal::isWorking));
		setVariable("query.is_client_side", ReadonlyLzVarOp.ofBool(seal::isClientSide));
		setVariable("query.age", LzVarOp.readOnly(seal::tickCount));
		setVariable("query.x", LzVarOp.readOnly(center::x));
		setVariable("query.y", LzVarOp.readOnly(center::y));
		setVariable("query.z", LzVarOp.readOnly(center::z));
		setVariable("query.normal_x", LzVarOp.readOnly(normal::x));
		setVariable("query.normal_y", LzVarOp.readOnly(normal::y));
		setVariable("query.normal_z", LzVarOp.readOnly(normal::z));
		setVariable("query.aura.base", LzVarOp.readOnly(() -> AuraHelper.getAuraBase(level, pos)));
		setVariable("query.aura.vis", LzVarOp.readOnly(() -> AuraHelper.getVis(level, pos)));
		setVariable("query.aura.flux", LzVarOp.readOnly(() -> AuraHelper.getFlux(level, pos)));
		setVariable("query.aura.total", LzVarOp.readOnly(() -> AuraHelper.getTotalAura(level, pos)));
		setVariable("query.aura.flux_saturation", LzVarOp.readOnly(() -> AuraHelper.getFluxSaturation(level, pos)));
		setVariable("query.aura.remaining_capacity", LzVarOp.readOnly(() -> AuraHelper.capacityRemaining(level, pos)));
	}
	
	public IFunctionRegistry registerAllFunctions()
	{
		unregisterFunctions();
		IFunctionRegistry reg = (name, function) ->
		{
			if(name == null)
			{
				log.warn("Silently not adding unnamed function {}", function);
				return;
			}
			LzCallInsn call = new LzCallInsn(name, function.getReturnType(), function.getArgs());
			registerFunction(call, function);
		};
		
		for(ISealFunction func : RegistriesTA.SEAL_FUNCTIONS)
			reg.accept(func.molangName(), func.function(seal));
		
		return reg;
	}
	
	public void unregisterFunctions()
	{
		functions.clear();
	}
	
	public void registerFunction(LzCallInsn insn, LzCallOp op)
	{
		final String descriptor = insn.name + insn.descriptor;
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
			if(findVar(key) instanceof StoredReadWriteVar rw)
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