package lmwawcapi.mixin.lycanitesmobs;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.lycanitesmobs.core.entity.BaseCreatureEntity;
import com.lycanitesmobs.core.entity.navigate.CreaturePathNavigate;
import com.nyfaria.awcapi.ClimberHelper;
import com.nyfaria.awcapi.entity.ClimberComponent;
import com.nyfaria.awcapi.entity.IAdvancedClimber;
import com.nyfaria.awcapi.entity.movement.ClimberPathNavigator;
import entity.goals.actions.AWCLeapAtTargetGoal;
import entity.goals.actions.SwapToAWCGoal;
import lmwawcapi.LycanitesMobsWithAWCAPI;
import lmwawcapi.handlers.ForgeConfigHandler;
import lmwawcapi.handlers.ForgeConfigProvider;
import lmwawcapi.util.IBaseCreatureEntity_AWCAPIMixin;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;
import java.util.UUID;
import java.util.function.Predicate;

@Mixin(BaseCreatureEntity.class)
public abstract class BaseCreatureEntity_AWCAPIMixin extends EntityLiving implements IAdvancedClimber, IBaseCreatureEntity_AWCAPIMixin {

    @Shadow(remap = false)
    public int nextCombatGoalIndex;
    @Shadow(remap = false)
    public int nextPriorityGoalIndex;
    @Shadow(remap = false)
    protected abstract PathNavigate createNavigator(World world);

    @Unique
    private ClimberComponent lmwawcapi$climberComponent;
    @Unique
    private boolean lmwawcapi$pathFinderDebugPreview;
    @Unique
    private PathNavigate lmwawcapi$inactivePathNavigator;

    @Unique
    private final static UUID CLIMBER_FOLLOW_RANGE_MODIFIER_UUID = UUID.fromString("b687058c-017a-4127-b9d8-512a71b6162c");
    @Unique
    private final static AttributeModifier CLIMBER_FOLLOW_RANGE_INCREASE = new AttributeModifier(
            CLIMBER_FOLLOW_RANGE_MODIFIER_UUID,
            LycanitesMobsWithAWCAPI.MODID + "spider_follow_range_increase",
            8.0D,
            0
    );

    public BaseCreatureEntity_AWCAPIMixin(World worldIn) {
        super(worldIn);
    }

    @Unique
    private ClimberComponent lmwawcapi$getOrCreateClimberComponent() {
        if (this.lmwawcapi$climberComponent == null) {
            this.lmwawcapi$climberComponent = new ClimberComponent(this);
        }

        return this.lmwawcapi$climberComponent;
    }

    @Inject(
            method = "<init>",
            at = @At("RETURN"),
            remap = false
    )
    private void lmwawcapi_lycanitesMobsBaseCreatureEntity_initAWC(World worldIn, CallbackInfo ci) {
        this.lmwawcapi$getOrCreateClimberComponent();
        ClimberHelper.initClimber(this);
        if (this.lmwawcapi$isAdvancedClimber()
                && this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).getModifier(CLIMBER_FOLLOW_RANGE_MODIFIER_UUID) == null
                && ForgeConfigHandler.server.additionalFollow) {
            this.getEntityAttribute(SharedMonsterAttributes.FOLLOW_RANGE).applyModifier(CLIMBER_FOLLOW_RANGE_INCREASE);
        }

        this.lmwawcapi$pathFinderDebugPreview = ForgeConfigHandler.debug.pathFinderDebugPreview;
    }

    @WrapOperation(
            method = "initEntityAI",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLiving;initEntityAI()V")
    )
    private void lmwawcapi_lycanitesMobsBaseCreatureEntity_initEntityAIAWC(BaseCreatureEntity instance, Operation<Void> original){
        this.tasks.addTask(this.nextPriorityGoalIndex++, new AWCLeapAtTargetGoal<>(this, 0.4F));
        original.call(instance);
        this.tasks.addTask(this.nextCombatGoalIndex++, new SwapToAWCGoal((BaseCreatureEntity)(Object)this));
    }

    @WrapMethod(
            method = "createNavigator"
    )
    private PathNavigate lmwawcapi_lycanitesMobsBaseCreatureEntity_createNavigatorAWC(World world, Operation<PathNavigate> original){
        ClimberPathNavigator<BaseCreatureEntity_AWCAPIMixin> navigator = new ClimberPathNavigator<>(this, world, false);
        navigator.setCanSwim(true);
        this.lmwawcapi$inactivePathNavigator = navigator;

        return original.call(world);
    }

    @WrapMethod(
            method = "isOnLadder"
    )
    private boolean lmwawcapi_lycanitesMobsBaseCreatureEntity_isOnLadderAWC(Operation<Boolean> original){
        if(this.lmwawcapi$isAdvancedClimber() && !ForgeConfigHandler.server.baseClimbing) {
            return false;
        }
        return original.call();
    }

    @WrapMethod(
            method = "onUpdate"
    )
    private void lmwawcapi_lycanitesMobsBaseCreatureEntity_onUpdateAWC(Operation<Void> original){
        original.call();
        if(this.lmwawcapi$isAdvancedClimber()) ClimberHelper.tickClimber(this);
    }

    @WrapMethod(
            method = "onLivingUpdate"
    )
    private void lmwawcapi_lycanitesMobsBaseCreatureEntity_onLivingUpdateAWC(Operation<Void> original){
        if(this.lmwawcapi$isAdvancedClimber()) ClimberHelper.livingTickClimber(this);
        original.call();
    }

    @WrapMethod(
            method = "move"
    )
    private void lmwawcapi_lycanitesMobsBaseCreatureEntity_moveAWC(MoverType type, double x, double y, double z, Operation<Void> original){
        if(this.lmwawcapi$isAdvancedClimber()) {
            ClimberHelper.handleMove(this, type, new Vec3d(x, y, z), true);
            original.call(type, x, y, z);
            ClimberHelper.handleMove(this, type, new Vec3d(x, y, z), false);
        }
        else {
            original.call(type, x, y, z);
        }
    }

    @WrapMethod(
            method = "travel"
    )
    private void lmwawcapi_lycanitesMobsBaseCreatureEntity_travelAWC(float strafe, float up, float forward, Operation<Void> original){
        if(this.lmwawcapi$isAdvancedClimber()) {
            Vec3d travelVector = new Vec3d(strafe, up, forward);
            if (!ClimberHelper.handleTravel(this, travelVector)) {
                original.call(strafe, up, forward);
            }

            ClimberHelper.postTravel(this, travelVector);
        }
        else {
            original.call(strafe, up, forward);
        }
    }

    @Inject(
            method = "writeEntityToNBT",
            at = @At("TAIL")
    )
    private void lmwawcapi_lycanitesMobsBaseCreatureEntity_writeEntityToNBTAWC(NBTTagCompound nbtTagCompound, CallbackInfo ci){
        if (this.lmwawcapi$isAdvancedClimber() && this.lmwawcapi$climberComponent != null) {
            this.lmwawcapi$climberComponent.writeToNbt(nbtTagCompound);
        }
    }

    @Inject(
            method = "readEntityFromNBT",
            at = @At("TAIL")
    )
    private void lmwawcapi_lycanitesMobsBaseCreatureEntity_readEntityFromNBTAWC(NBTTagCompound nbtTagCompound, CallbackInfo ci){
        if (this.lmwawcapi$climberComponent != null) {
            this.lmwawcapi$climberComponent.readFromNbt(nbtTagCompound);
        }
    }

    // Vanilla

    @Unique
    @Override
    public BlockPos getPosition() {
        if(this.lmwawcapi$isAdvancedClimber()) {
            return ClimberHelper.getAdjustedOnPosition(this, super.getPosition());
        }
        else {
            return super.getPosition();
        }
    }

    @Unique
    @Override
    protected void jump() {
        if(this.lmwawcapi$isAdvancedClimber()) {
            if (!ClimberHelper.handleJump(this)) {
                super.jump();
            }
        }
        else {
            super.jump();
        }
    }

    // IAdvancedClimber

    @Unique
    @Override
    public ClimberComponent getClimberComponent() {
        return this.lmwawcapi$getOrCreateClimberComponent();
    }

    @Unique
    @Override
    public EntityLiving asMob() {
        return this;
    }

    @Unique
    @Override
    public float getMovementSpeed() {
        return (float)this.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue();
    }

    @Unique
    @Override
    public float getBlockSlipperiness(BlockPos pos) {
        IBlockState state = this.world.getBlockState(pos);
        float slipperiness = state.getBlock().getSlipperiness(state, this.world, pos, this) * 0.91F;
//        if (ModTags.isNonClimbable(state)) {
//            slipperiness = 1.0F - (1.0F - slipperiness) * 0.25F;
//        }

        return slipperiness;
    }

    @Unique
    @Override
    public boolean canClimbOnBlock(IBlockState state, BlockPos pos) {
        return true;
//        return !ModTags.isNonClimbable(state);
    }

    @Unique
    @Override
    public boolean shouldTrackPathingTargets() {
        return this.lmwawcapi$isAdvancedClimber() && this.lmwawcapi$pathFinderDebugPreview;
    }

    @Unique
    @Override
    public void setLerpYRot(Float yRot) {
    }

    @Unique
    @Override
    public void setLerpXRot(Float xRot) {
    }

    @Unique
    @Override
    public void setLerpYHeadRot(Float yHeadRot) {
    }

    @Unique
    @Override
    public void setLerpHeadSteps(int steps) {
    }

    @Unique
    @Override
    public EnumFacing getGroundSide() {
        return this.getClimberComponent().getGroundSide();
    }

    @Unique
    @Override
    public void onPathingObstructed(EnumFacing facing) {
    }

    @Unique
    @Override
    public int getMaxStuckCheckTicks() {
        return 40;
    }

    @Unique
    @Override
    public float getBridgePathingMalus(EntityLiving entity, BlockPos pos, @Nullable PathPoint fallPathPoint) {
        return -1.0F;
    }

    @Unique
    @Override
    public float getPathingMalus(IBlockAccess cache, EntityLiving entity, PathNodeType nodeType, BlockPos pos, Vec3i direction, Predicate<EnumFacing> sides) {
        if (direction.getY() != 0) {
            boolean hasClimbableNeighbor = false;
            BlockPos.MutableBlockPos offsetPos = new BlockPos.MutableBlockPos();

            for(EnumFacing offset : EnumFacing.values()) {
                if (sides.test(offset)) {
                    offsetPos.setPos(pos.getX() + offset.getXOffset(), pos.getY() + offset.getYOffset(), pos.getZ() + offset.getZOffset());
                    IBlockState state = cache.getBlockState(offsetPos);
                    if (this.canClimbOnBlock(state, offsetPos)) {
                        hasClimbableNeighbor = true;
                        break;
                    }
                }
            }

            if (!hasClimbableNeighbor) {
                return -1.0F;
            }
        }

        return entity.getPathPriority(nodeType);
    }

    @Unique
    @Override
    public void pathFinderCleanup() {

    }

    // IMixin

    @Unique
    @Override
    public void lmwawcapi$swapPathNavigator(boolean enableAWC) {
        boolean doSwap = enableAWC
                ? this.lmwawcapi$inactivePathNavigator instanceof ClimberPathNavigator
                : this.lmwawcapi$inactivePathNavigator instanceof CreaturePathNavigate;

        if(doSwap) {
            PathNavigate currentPathNavigate = this.navigator;
            this.navigator = this.lmwawcapi$inactivePathNavigator;
            this.lmwawcapi$inactivePathNavigator = currentPathNavigate;
        }
    }

    @Unique
    private boolean lmwawcapi$isAdvancedClimber() {
        return ForgeConfigProvider.isAdvancedClimber((BaseCreatureEntity)(Object)this);
    }
}
