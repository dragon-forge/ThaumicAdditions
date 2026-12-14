package dev.zeith.thaumadds.api.item;

import com.leclowndu93150.thaumaturge.api.items.ChargeProfile;
import org.jetbrains.annotations.NotNull;

public interface IChargeableItem
{
	@NotNull
	ChargeProfile getChargeProfile();
}