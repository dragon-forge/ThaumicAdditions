package dev.zeith.thaumadds.content.tile;

import com.leclowndu93150.thaumaturge.api.aspect.*;
import com.leclowndu93150.thaumaturge.content.infusion.EssentiaSources;
import com.leclowndu93150.thaumaturge.content.taint.item.ItemEssentiaCrystal;
import com.leclowndu93150.thaumaturge.registry.TTItems;
import dev.zeith.lzvm.op.LzVarOp;
import dev.zeith.thaumadds.content.container.ContainerCrystalCrusher;
import dev.zeith.thaumadds.init.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.zeith.hammeranims.api.animation.interp.Query;
import org.zeith.hammeranims.api.animsys.*;
import org.zeith.hammeranims.api.animsys.layer.AnimationLayer;
import org.zeith.hammeranims.api.tile.IAnimatedTile;
import org.zeith.hammerlib.api.inv.SimpleInventory;
import org.zeith.hammerlib.api.io.NBTSerializable;
import org.zeith.hammerlib.api.tiles.IContainerTile;
import org.zeith.hammerlib.net.properties.PropertyBool;
import org.zeith.hammerlib.tiles.TileSyncableTickable;
import org.zeith.hammerlib.util.java.DirectStorage;
import org.zeith.hammerlib.util.physics.FrictionRotator;

public class TileCrystalCrusher
		extends TileSyncableTickable
		implements IContainerTile, IAnimatedTile
{
	public static final int MAX_CRAFT_TIME = 100;
	private static final int CRUSHES_PER_ESSENTIA = 3;
	
	protected final AnimationSystem animations = AnimationSystem.create(this);
	
	@NBTSerializable("Items")
	public final SimpleInventory inventory = new SimpleInventory(2);
	
	@NBTSerializable("Fuel")
	public int crushes;
	
	@NBTSerializable("CraftTime")
	public int craftTime;
	
	@NBTSerializable("Spinner")
	public final FrictionRotator spinner = new FrictionRotator();
	
	protected boolean crafting;
	
	protected final PropertyBool isCrafting = new PropertyBool(DirectStorage.create(v -> crafting = v, () -> crafting));
	
	private final EssentiaSources essentiaSources;
	
	public TileCrystalCrusher(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
		essentiaSources = new EssentiaSources(worldPosition).drainEffectTarget(Vec3.atCenterOf(pos));
		dispatcher.registerProperty("crafting", isCrafting);
		inventory.isStackValid = (i, stack) -> i == 0 && stack.is(TTItems.ESSENTIA_CRYSTAL) && ItemEssentiaCrystal.aspectOf(stack).getData(DataMapsTA.ASPECT_EFFECTS) != null;
		spinner.friction = 0.5F;
	}
	
	@Override
	public void clientTick()
	{
		spinner.update();
		animations.tick();
		
		if(crafting)
		{
			spinner.speedupTo(20.0F, 1.0F);
			if(craftTime < MAX_CRAFT_TIME) ++craftTime;
			
			var rng = level.random;
			var pos = worldPosition;
			var it = inventory.getItem(0).copy();
			if(!it.isEmpty()) level.addParticle(new ItemParticleOption(ParticlesTA.TINTED_ITEM_CRACK, it),
					pos.getX() + 0.1 + rng.nextFloat() * 0.8, pos.getY() + 0.25, pos.getZ() + 0.1 + rng.nextFloat() * 0.8,
					(rng.nextFloat() - rng.nextFloat()) * 0.3, 0, (rng.nextFloat() - rng.nextFloat()) * 0.3
			);
		} else if(craftTime > 0)
			--craftTime;
	}
	
	@Override
	public void serverTick()
	{
		spinner.update();
		animations.tick();
		
		if(level.getBestNeighborSignal(worldPosition) > 0)
			return;
		
		pullFuel();
		
		boolean isCrafting = false;
		
		if(canCraft())
		{
			isCrafting = true;
			++craftTime;
			spinner.speedupTo(20.0F, 1.0F);
			
			if(craftTime >= MAX_CRAFT_TIME)
				craft();
		} else if(craftTime > 0)
			--craftTime;
		
		if(this.crafting != isCrafting)
		{
			this.isCrafting.setBool(isCrafting);
			sync();
		}
	}
	
	protected void pullFuel()
	{
		if(crushes > 0) return;
		
		var wanted = Aspects.resolve(level, TTAspects.MACHINA);
		if(wanted == null || !(level instanceof ServerLevel sl))
			return;
		
		if(essentiaSources.drain(sl, wanted, 0))
		{
			crushes += CRUSHES_PER_ESSENTIA;
			setChanged();
			sync();
		}
	}
	
	public boolean canCraft()
	{
		if(crushes <= 0) return false;
		
		var in = inventory.getItem(0);
		if(in.isEmpty() || !in.is(TTItems.ESSENTIA_CRYSTAL)) return false;
		
		var aspect = ItemEssentiaCrystal.aspectOf(in);
		if(aspect == null || !aspect.isBound() || aspect.getData(DataMapsTA.ASPECT_EFFECTS) == null) return false;
		
		var out = inventory.getItem(1);
		return out.isEmpty() || ItemStack.isSameItemSameComponents(out, ItemsTA.VIS_SALT.salt(aspect)) && out.getCount() < out.getMaxStackSize();
	}
	
	public void craft()
	{
		var in = inventory.getItem(0);
		var aspect = ItemEssentiaCrystal.aspectOf(in);
		if(aspect == null)
			return;
		
		var expected = ItemsTA.VIS_SALT.salt(aspect);
		var out = inventory.getItem(1);
		
		if(out.isEmpty())
		{
			in.shrink(1);
			inventory.setItem(1, expected);
		} else if(ItemStack.isSameItemSameComponents(out, expected) && out.getCount() < out.getMaxStackSize())
		{
			in.shrink(1);
			out.setCount(out.getCount() + 1);
		} else return;
		
		--crushes;
		craftTime = 0;
		setChanged();
		sync();
	}
	
	public void dropContents(Level lvl)
	{
		for(int i = 0, len = inventory.getContainerSize(); i < len; ++i)
		{
			var stack = inventory.getItem(i);
			
			if(!stack.isEmpty())
				Block.popResource(lvl, worldPosition, stack.copy());
			
			inventory.setItem(i, ItemStack.EMPTY);
		}
		
		setChanged();
	}
	
	@Override
	public AbstractContainerMenu openContainer(Player player, int windowId)
	{
		return new ContainerCrystalCrusher(windowId, player.getInventory(), this);
	}
	
	protected boolean hasReceivedUpdate = false;
	
	@Override
	public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider provider)
	{
		if(hasReceivedUpdate)
		{
			float pRotation = spinner.rotation;
			float pSpeed = spinner.speed;
			float pCurrentSpeed = spinner.currentSpeed;
			
			super.handleUpdateTag(tag, provider);
			
			spinner.rotation = pRotation;
			spinner.speed = pSpeed;
			spinner.currentSpeed = pCurrentSpeed;
		} else
			super.handleUpdateTag(tag, provider);
		hasReceivedUpdate = true;
	}
	
	@Override
	public @NotNull Query createQuery()
	{
		var q = IAnimatedTile.super.createQuery();
		q.setVariable("query.spin", LzVarOp.readOnly(() -> spinner.getActualRotation(q.partialTicks)));
		q.setVariable("query.craft_progress", LzVarOp.readOnly(() ->
				crafting
				? Math.min((craftTime + q.partialTicks) / MAX_CRAFT_TIME, 1.0)
				: Math.max((craftTime - q.partialTicks) / MAX_CRAFT_TIME, 0.0))
		);
		return q;
	}
	
	@Override
	public void setupSystem(AnimationSystem.Builder builder)
	{
		builder.geometry(GeometryTA.CRYSTAL_CRUSHER);
		builder.addLayers(AnimationLayer.builder(CommonLayerNames.AMBIENT).initialAnimation(AnimationsTA.CRYSTAL_CRUSHER.holder("spinner")));
	}
	
	@Override
	public AnimationSystem getAnimationSystem()
	{
		return animations;
	}
}