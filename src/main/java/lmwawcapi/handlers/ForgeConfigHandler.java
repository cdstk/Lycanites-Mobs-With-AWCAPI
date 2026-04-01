package lmwawcapi.handlers;

import fermiumbooter.annotations.MixinConfig;
import lmwawcapi.LycanitesMobsWithAWCAPI;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Config(modid = LycanitesMobsWithAWCAPI.MODID)
public class ForgeConfigHandler {

	@Config.Comment("Debug Options")
	@Config.Name("Debug Options")
	public static final DebugConfig debug = new DebugConfig();
	
	@Config.Comment("Server-Side Options")
	@Config.Name("Server Options")
	public static final ServerConfig server = new ServerConfig();

	@Config.Comment("Mixin Toggles")
	@Config.Name("Mixin Toggles")
	public static final MixinToggleConfig mixinToggle = new MixinToggleConfig();

	public static class DebugConfig {

		@Config.Comment("Whether the path finder debug preview should be enabled.")
		@Config.Name("Path Finder Debug Preview")
		public boolean pathFinderDebugPreview = false;
	}

	public static class ServerConfig {

		@Config.Comment("Lycanites Mobs with natural climbing will become Advanced Wall Climbers")
		@Config.Name("Automatically Assign Base Climbers")
		public boolean automaticTrueClimbers = true;

		@Config.Comment("Lycanites Mobs with natural climbing will become Advanced Wall Climbers")
		@Config.Name("Keep Base Climbing")
		public boolean baseClimbing = true;

		@Config.Comment("Lycanites Mobs with natural climbing will become Advanced Wall Climbers")
		@Config.Name("Mounting Advanced Wall Climbing")
		public boolean mountAWC = true;

		@Config.Comment("Gives +8.0 additional follow range to match Nyf's Spiders")
		@Config.Name("Give Additional Follow Range")
		@Config.RequiresWorldRestart
		public boolean additionalFollow = false;

		@Config.Comment("")
		@Config.Name("Use Advanced Wall Climbing Pathfinding")
		@Config.RequiresWorldRestart
		public boolean awcPathfinding = false;

		@Config.Comment("Specify other Lycanites Creature Names that will become Advanced Wall Climbers. Vanilla Climbing abilities will NOT be given.")
		@Config.Name("Additional Advanced Climbers")
		public String[] climberCreatureNames = {

		};
	}

	@MixinConfig(name = LycanitesMobsWithAWCAPI.MODID) //Needed on config classes that contain MixinToggles for those mixins to be added
	public static class MixinToggleConfig {

		@Config.Comment("Fixes AWCAPI pathfinding freezing the game when the entity is in water due to an infinite loop")
		@Config.Name("Fix Pathfinding Game Freeze (AWCAPI)")
		@MixinConfig.MixinToggle(lateMixin = "mixins.lmwawcapi.awcapi.json", defaultValue = true)
		public boolean enableJeiMixin = true;
	}

	@Mod.EventBusSubscriber(modid = LycanitesMobsWithAWCAPI.MODID)
	private static class EventHandler{

		@SubscribeEvent
		public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
			if(event.getModID().equals(LycanitesMobsWithAWCAPI.MODID)) {
				ConfigManager.sync(LycanitesMobsWithAWCAPI.MODID, Config.Type.INSTANCE);

				ForgeConfigProvider.init();
			}
		}
	}
}