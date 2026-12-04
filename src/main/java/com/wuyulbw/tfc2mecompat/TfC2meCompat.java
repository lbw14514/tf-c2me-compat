package com.wuyulbw.tfc2mecompat;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public class TfC2meCompat implements ModInitializer {

	@Override
	public void onInitialize() {
		CompatInit.init(FabricLoader.getInstance().getConfigDir());
	}
}
