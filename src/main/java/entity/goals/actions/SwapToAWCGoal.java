package entity.goals.actions;

import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import lmwawcapi.handlers.ForgeConfigHandler;
import lmwawcapi.handlers.ForgeConfigProvider;
import lmwawcapi.util.IBaseCreatureEntity_AWCAPIMixin;
import net.minecraft.entity.ai.EntityAIBase;

public class SwapToAWCGoal extends EntityAIBase {

	// Targets:
    protected BaseCreatureEntity host;

    public SwapToAWCGoal(BaseCreatureEntity setHost) {
        this.host = setHost;
		this.setMutexBits(1);
    }

	@Override
    public boolean shouldExecute() {
    	if(ForgeConfigHandler.server.awcPathfinding) {
			return false;
		}
        
        return ForgeConfigProvider.isAdvancedClimber(this.host);
    }

	@Override
	public boolean shouldContinueExecuting() {
		if (!this.shouldExecute()) {
			return false;
		}
		if (!this.host.useDirectNavigator() && this.host.getNavigator().noPath()) {
			return false;
		}
		return true;
	}

	@Override
    public void startExecuting() {
		if(this.host instanceof IBaseCreatureEntity_AWCAPIMixin) {
			((IBaseCreatureEntity_AWCAPIMixin) this.host).lmwawcapi$swapPathNavigator(true);
		}
    }

	@Override
	public void resetTask() {
		if(!this.host.useDirectNavigator() && this.host instanceof IBaseCreatureEntity_AWCAPIMixin) {
			this.host.getNavigator().clearPath();
			((IBaseCreatureEntity_AWCAPIMixin) this.host).lmwawcapi$swapPathNavigator(false);
		}
	}
}
