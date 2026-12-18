package dev.zeith.thaumadds.util;

import com.google.common.base.Suppliers;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import com.mojang.brigadier.StringReader;
import dev.zeith.lzvm.exception.LzVMOperationNotSupportedException;
import dev.zeith.lzvm.jvm.LzMath;
import dev.zeith.lzvm.op.*;
import dev.zeith.lzvm.program.LzCallInsn;
import dev.zeith.thaumadds.api.seal.ISealEntity;
import dev.zeith.thaumadds.api.seal.effect.funcs.IFunctionRegistry;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.zeith.hammeranims.api.animation.interp.*;
import org.zeith.hammerlib.api.io.ICompoundSerializable;
import org.zeith.hammerlib.util.mcf.Resources;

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
			LzCallInsn call = new LzCallInsn(name, function.getReturnType(), function.getArgs());
			registerFunction(call, function);
		};
		
		reg.register("seal.play_sound", (String sound, double volume, double pitch) ->
				{
					var parsed = Resources.locationOrNull(sound);
					if(parsed == null) return 0;
					Level level = seal.getSealLevel();
					var ref = level.registryAccess().holder(ResourceKey.create(Registries.SOUND_EVENT, parsed)).orElse(null);
					if(ref == null || volume <= 0.0) return 0;
					seal.playSound(ref.value(), (float) volume, (float) pitch);
					return 1;
				}
		);
		
		reg.register("seal.spawn_particle", (String particle, double x, double y, double z, double count, double spreadX, double spreadY, double spreadZ, double speed) ->
				{
					Level level = seal.getSealLevel();
					
					try
					{
						ParticleOptions options = ParticleArgument.readParticle(new StringReader(particle), level.registryAccess());
						if(options == null) return 0;
						
						if(level instanceof ServerLevel sl)
						{
							int spawn = (int) Math.round(count);
							sl.sendParticles(options, x, y, z, spawn, spreadX, spreadY, spreadZ, speed);
							return spawn;
						}
					} catch(Exception e)
					{
						return 0;
					}
					
					return 1;
				}
		);
		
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