package dev.zeith.thaumadds.init;

import org.zeith.hammeranims.api.geometry.IGeometryContainer;
import org.zeith.hammerlib.annotations.*;

@SimplyRegister
public interface GeometryTA
{
	@RegistryName("chester")
	IGeometryContainer CHESTER = IGeometryContainer.create();
	
	@RegistryName("essentia_combiner")
	IGeometryContainer ESSENTIA_COMBINER = IGeometryContainer.create();
	
	@RegistryName("aura_charger")
	IGeometryContainer AURA_CHARGER = IGeometryContainer.create();
	
	@RegistryName("crystal_crusher")
	IGeometryContainer CRYSTAL_CRUSHER = IGeometryContainer.create();
	
	@RegistryName("crystal_bore")
	IGeometryContainer CRYSTAL_BORE = IGeometryContainer.create();
	
	@RegistryName("mithminite_scythe")
	IGeometryContainer MITHMINITE_SCYTHE = IGeometryContainer.create();
}
