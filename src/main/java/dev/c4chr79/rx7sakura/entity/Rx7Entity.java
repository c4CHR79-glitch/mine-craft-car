package dev.c4chr79.rx7sakura.entity;

import net.minecraft.entity.DataTracker;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** Rideable car with synchronized headlights and gradual acceleration. */
public class Rx7Entity extends Entity {
    private static final TrackedData<Boolean> HEADLIGHTS_ON =
            DataTracker.registerData(Rx7Entity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final double MAX_FORWARD_SPEED = 0.34;
    private static final double MAX_REVERSE_SPEED = 0.16;
    private static final double ACCELERATION = 0.012;
    private static final double COAST = 0.985;
    private static final double BRAKE = 0.90;

    public Rx7Entity(EntityType<? extends Rx7Entity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(HEADLIGHTS_ON, false);
    }

    public boolean areHeadlightsOn() {
        return this.dataTracker.get(HEADLIGHTS_ON);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        this.dataTracker.set(HEADLIGHTS_ON, nbt.getBoolean("HeadlightsOn"));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putBoolean("HeadlightsOn", this.areHeadlightsOn());
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (this.getWorld().isClient) return ActionResult.SUCCESS;
        if (player.isSneaking()) {
            boolean on = !this.areHeadlightsOn();
            this.dataTracker.set(HEADLIGHTS_ON, on);
            player.sendMessage(Text.literal(on ? "§ePhares allumés" : "§7Phares éteints"), true);
        } else if (!player.hasVehicle()) {
            player.startRiding(this);
        }
        return ActionResult.CONSUME;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengerList().isEmpty() && passenger instanceof PlayerEntity;
    }

    @Override
    protected void updatePassengerPosition(Entity passenger, PositionUpdater updater) {
        if (this.hasPassenger(passenger)) updater.accept(passenger, getX(), getY() + 0.82, getZ());
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;

        double vx = getVelocity().x;
        double vz = getVelocity().z;
        double yawRadians = Math.toRadians(getYaw());
        double speed = vx * -Math.sin(yawRadians) + vz * Math.cos(yawRadians);

        if (getFirstPassenger() instanceof PlayerEntity driver) {
            float throttle = MathHelper.clamp(driver.forwardSpeed, -1.0f, 1.0f);
            float steering = MathHelper.clamp(driver.sidewaysSpeed, -1.0f, 1.0f);

            // W accelerates, S brakes/reverses; releasing both lets the car coast gradually.
            if (Math.abs(throttle) > 0.01f) {
                if (Math.signum(speed) != Math.signum(throttle) && Math.abs(speed) > 0.02) {
                    speed *= BRAKE;
                } else {
                    speed += throttle * ACCELERATION;
                }
                speed = MathHelper.clamp(speed, -MAX_REVERSE_SPEED, MAX_FORWARD_SPEED);
            } else {
                speed *= COAST;
            }

            if (Math.abs(speed) > 0.003 && Math.abs(steering) > 0.01f) {
                float steeringScale = (float) MathHelper.clamp(Math.abs(speed) / 0.12, 0.25, 1.0);
                setYaw(getYaw() - steering * steeringScale * (speed < 0 ? -1.0f : 1.0f) * 2.4f);
            }
            yawRadians = Math.toRadians(getYaw());
            vx = -Math.sin(yawRadians) * speed;
            vz = Math.cos(yawRadians) * speed;
        } else {
            vx *= COAST;
            vz *= COAST;
        }

        double vy = getVelocity().y;
        if (!hasNoGravity() && !isOnGround()) vy = Math.max(vy - 0.04, -0.5);
        else if (isOnGround() && vy < 0) vy = 0;
        setVelocity(vx, vy, vz);
        move(MovementType.SELF, getVelocity());
        if (horizontalCollision) setVelocity(getVelocity().x * 0.35, getVelocity().y, getVelocity().z * 0.35);
    }
}
