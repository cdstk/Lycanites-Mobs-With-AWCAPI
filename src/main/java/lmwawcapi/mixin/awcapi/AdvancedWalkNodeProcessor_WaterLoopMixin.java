package lmwawcapi.mixin.awcapi;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.nyfaria.awcapi.entity.movement.AdvancedWalkNodeProcessor;
import net.minecraft.pathfinding.WalkNodeProcessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AdvancedWalkNodeProcessor.class)
public abstract class AdvancedWalkNodeProcessor_WaterLoopMixin extends WalkNodeProcessor {

    // https://github.com/TheCyberBrick/Spiders-2.0/blob/1.12.2/src/main/java/tcb/spiderstpo/common/entity/movement/AdvancedWalkNodeProcessor.java#L95

    @ModifyExpressionValue(
            method = "getStart",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLiving;isInWater()Z", ordinal = 2)
    )
    private boolean lmwawcapi_awcapiAdvancedWalkNodeProcessor_getStartInWaterLoop(boolean original){
        return false; // Fix infinite loop, also consistent with Original Spider 2.0
    }
}
