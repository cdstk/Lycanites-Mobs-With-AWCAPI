package lmwawcapi;

import lmwawcapi.handlers.ForgeConfigProvider;
import lmwawcapi.proxy.CommonProxy;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(
        modid = LycanitesMobsWithAWCAPI.MODID,
        version = LycanitesMobsWithAWCAPI.VERSION,
        name = LycanitesMobsWithAWCAPI.NAME,
        dependencies =
                "required-after:fermiumbooter;" +
                "required-after:lycanitesmobs;" +
                "required-after:awcapi;"
)
public class LycanitesMobsWithAWCAPI {
    public static final String MODID = "lmwawcapi";
    public static final String VERSION = "0.0.0";
    public static final String NAME = "Lycanites Mobs With AWCAPI";
    public static final Logger LOGGER = LogManager.getLogger();
    public static boolean completedLoading = false;
	
    @SidedProxy(clientSide = "lmwawcapi.proxy.ClientProxy", serverSide = "lmwawcapi.proxy.CommonProxy")
    public static CommonProxy PROXY;
	
	@Instance(MODID)
	public static LycanitesMobsWithAWCAPI instance;
	
	@Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        LycanitesMobsWithAWCAPI.PROXY.preInit();
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        ForgeConfigProvider.init();
        completedLoading = true;
    }
}