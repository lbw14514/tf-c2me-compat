package com.wuyulbw.tfc2mecompat.neoforge;

import com.wuyulbw.tfc2mecompat.CompatInit;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

/**
 * NeoForge entrypoint. C2ME's NeoForge port exposes the same dfc registries
 * (com.ishland.c2me.opts.dfc.*), so the bindings are identical to the Fabric
 * side; only the bootstrap differs.
 */
@Mod("tfc2mecompat")
public class TfC2meCompatNeoForge {

	public TfC2meCompatNeoForge() {
		CompatInit.init(FMLPaths.CONFIGDIR.get());
	}
}
