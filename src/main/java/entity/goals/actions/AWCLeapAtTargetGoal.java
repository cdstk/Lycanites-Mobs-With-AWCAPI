package entity.goals.actions;

import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.nyfaria.awcapi.entity.IAdvancedClimber;
import com.nyfaria.awcapi.entity.Orientation;
import lmwawcapi.handlers.ForgeConfigProvider;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.apache.commons.lang3.tuple.Triple;

public class AWCLeapAtTargetGoal<T extends EntityLiving & IAdvancedClimber> extends EntityAIBase {
    private final T leaper;
    private final float leapMotionY;

    private EntityLivingBase leapTarget;
    private Vec3d forwardJumpDirection;
    private Vec3d upwardJumpDirection;

    public AWCLeapAtTargetGoal(T leapingEntity, float leapMotionYIn) {
        this.leaper = leapingEntity;
        this.leapMotionY = leapMotionYIn;
        this.setMutexBits(5);
    }

    @Override
    public boolean shouldExecute() {
        if(this.leaper instanceof BaseCreatureEntity && !ForgeConfigProvider.isAdvancedClimber((BaseCreatureEntity) this.leaper)) return false;

        if(!this.leaper.isBeingRidden()) {
            this.leapTarget = this.leaper.getAttackTarget();

            if(this.leapTarget != null && this.leaper.onGround) {
                Triple<Vec3d, Vec3d, Vec3d> projectedVector = this.getProjectedVector(this.leapTarget.getPositionVector());

                double dstSq = projectedVector.getLeft().lengthSquared();
                double dstSqDot = projectedVector.getMiddle().lengthSquared();

                if(dstSq >= 4.0D && dstSq <= 16.0D && dstSqDot <= 1.2f && this.leaper.getRNG().nextInt(5) == 0) {
                    this.forwardJumpDirection = projectedVector.getLeft().normalize();
                    this.upwardJumpDirection = projectedVector.getRight().normalize();
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean shouldContinueExecuting() {
        if(this.leaper instanceof BaseCreatureEntity && !ForgeConfigProvider.isAdvancedClimber((BaseCreatureEntity) this.leaper)) {
            return false;
        }
        return !this.leaper.onGround;
    }

    @Override
    public void startExecuting() {
        Vec3d motion = new Vec3d(this.leaper.motionX, this.leaper.motionY, this.leaper.motionZ);

        Vec3d jumpVector = this.forwardJumpDirection;

        if(jumpVector.lengthSquared() > 1.0E-7D) {
            jumpVector = jumpVector.normalize().scale(0.4D).add(motion.scale(0.2D));
        }

        jumpVector = jumpVector.add(this.upwardJumpDirection.scale(this.leapMotionY));
        jumpVector = new Vec3d(jumpVector.x * (1 - Math.abs(this.upwardJumpDirection.x)), jumpVector.y, jumpVector.z * (1 - Math.abs(this.upwardJumpDirection.z)));

        this.leaper.motionX = jumpVector.x;
        this.leaper.motionY = jumpVector.y;
        this.leaper.motionZ = jumpVector.z;

        Orientation orientation = this.leaper.getOrientation();

        float rx = (float) orientation.localZ.dotProduct(jumpVector);
        float ry = (float) orientation.localX.dotProduct(jumpVector);

        this.leaper.rotationYaw = 270.0f - (float) Math.toDegrees(MathHelper.atan2(rx, ry));
    }

    protected Triple<Vec3d, Vec3d, Vec3d> getProjectedVector(Vec3d target) {
        Orientation orientation = this.leaper.getOrientation();
        Vec3d up = orientation.getGlobal(this.leaper.rotationYaw, -90.0f);
        Vec3d diff = target.subtract(this.leaper.getPositionVector());
        Vec3d dot = up.scale(up.dotProduct(diff));
        return Triple.of(diff.subtract(dot), dot, up);
    }
}
