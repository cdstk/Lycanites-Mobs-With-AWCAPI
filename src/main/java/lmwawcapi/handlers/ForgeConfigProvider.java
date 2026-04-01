package lmwawcapi.handlers;

import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import net.minecraft.world.World;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class ForgeConfigProvider {

    private static final Set<String> ADVANCED_CLIMBER_CREATURES = new HashSet<>();

    public static void init(){
        ForgeConfigProvider.initClimberCreatureConfig();
    }

    public static boolean isAdvancedClimber(BaseCreatureEntity creatureEntity) {
        if(!creatureEntity.getEntityWorld().isRemote) {
            if(creatureEntity.hasRiderTarget() && !ForgeConfigHandler.server.mountAWC) {
                return false;
            }
            if(creatureEntity.isCurrentlyFlying()) {
                return false;
            }
        }


        if(ADVANCED_CLIMBER_CREATURES.contains(creatureEntity.creatureInfo.getName())) {
            return true;
        }

        return ForgeConfigHandler.server.automaticTrueClimbers && creatureEntity.canClimb();
    }

    public static void initClimberCreatureConfig(){
        ForgeConfigProvider.ADVANCED_CLIMBER_CREATURES.clear();
        ForgeConfigProvider.ADVANCED_CLIMBER_CREATURES.addAll(Arrays.stream(ForgeConfigHandler.server.climberCreatureNames).collect(Collectors.toSet()));
    }
}
