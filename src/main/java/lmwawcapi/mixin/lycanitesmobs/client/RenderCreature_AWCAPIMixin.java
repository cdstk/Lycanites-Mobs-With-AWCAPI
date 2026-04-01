package lmwawcapi.mixin.lycanitesmobs.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.lycanitesmobs.client.renderer.RenderCreature;
import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.nyfaria.awcapi.ClientClimberHelper;
import com.nyfaria.awcapi.entity.IAdvancedClimber;
import lmwawcapi.handlers.ForgeConfigProvider;
import net.minecraft.client.renderer.GlStateManager;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(RenderCreature.class)
public abstract class RenderCreature_AWCAPIMixin {

    @WrapMethod(
            method = "doRender(Lcom/lycanitesmobs/core/entity/BaseCreatureEntity;DDDFF)V",
            remap = false
    )
    private void lmwawcapi_lycanitesMobsRenderCreature_doRenderAdvancedClimber(BaseCreatureEntity entity, double x, double y, double z, float entityYaw, float partialTicks, Operation<Void> original){
        if (ForgeConfigProvider.isAdvancedClimber(entity) && entity instanceof IAdvancedClimber) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(x, y, z);
            ClientClimberHelper.preRenderClimber((IAdvancedClimber)entity, partialTicks);
            GlStateManager.translate(-x, -y, -z);
            original.call(entity, x, y, z, entityYaw, partialTicks);
            ClientClimberHelper.postRenderClimber((IAdvancedClimber)entity, partialTicks);
            GlStateManager.popMatrix();
        }
        else {
            original.call(entity, x, y, z, entityYaw, partialTicks);
        }
    }
}
