package dev.c4chr79.rx7sakura.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** Server-authoritative rideable car with acceleration, reverse, steering and rolling resistance. */
public class Rx7Entity extends Entity {
    private static final double MAX_FORWARD_SPEED = 0.34;
    private static final double MAX_REVERSE_SPEED = 0.16;
    private static final double ACCELERATION = 0.018;
    private static final double ROLLING_RESISTANCE = 0.985;
    private static final double BRAKE_FACTOR = 0.82;

    public Rx7Entity(EntityType<? extends Rx7Entity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker() {
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (this.getWorld().isClient) return ActionResult.SUCCESS;
        if (!player.hasVehicle()) player.startRiding(this);
        return ActionResult.CONSUME;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengerList().isEmpty() && passenger instanceof PlayerEntity;
    }

    @Override
    protected void updatePassengerPosition(Entity passenger, PositionUpdater updater) {
        if (this.hasPassenger(passenger)) {
            updater.accept(passenger, this.getX(), this.getY() + 0.82, this.getZ());
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;

        double vx = this.getVelocity().x;
        double vz = this.getVelocity().z;
        if (this.getFirstPassenger() instanceof PlayerEntity driver) {
            float throttle = MathHelper.clamp(driver.forwardSpeed, -1.0f, 1.0f);
            float steering = MathHelper.clamp(driver.sidewaysSpeed, -1.0f, 1.0f);
            double speed = Math.sqrt(vx * vx + vz * vz);
            double signedSpeed = (vx * -Math.sin(Math.toRadians(this.getYaw()))
                    + vz * Math.cos(Math.toRadians(this.getYaw())));

            // Steering tightens at low speed and reverses naturally while backing up.
            if (Math.abs(signedSpeed) > 0.004 && Math.abs(steering) > 0.01f) {
                float steeringScale = (float) MathHelper.clamp(Math.abs(signedSpeed) / 0.12, 0.25, 1.0);
                this.setYaw(this.getYaw() - steering * steeringScale * (signedSpeed < 0 ? -1.0f : 1.0f) * 2.4f);
            }

            if (Math.abs(throttle) > 0.01f) {
                double cap = throttle > 0 ? MAX_FORWARD_SPEED : MAX_REVERSE_SPEED;
                if (Math.abs(signedSpeed) < cap || Math.signum(signedSpeed) != Math.signum(throttle)) {
                    signedSpeed += throttle * ACCELERATION;
                }
                signedSpeed = MathHelper.clamp(signedSpeed, -MAX_REVERSE_SPEED, MAX_FORWARD_SPEED);
            } else {
                // Letting go of W/S coasts; brake gently toward a stop.
                signedSpeed *= BRAKE_FACTOR;
            }

            double radians = Math.toRadians(this.getYaw());
            vx = -Math.sin(radians) * signedSpeed;
            vz = Math.cos(radians) * signedSpeed;
        } else {
            vx *= ROLLING_RESISTANCE;
            vz *= ROLLING_RESISTANCE;
        }

        double vy = this.getVelocity().y;
        if (!this.hasNoGravity() && !this.isOnGround()) vy = Math.max(vy - 0.04, -0.5);
        else if (this.isOnGround() && vy < 0) vy = 0;
        this.setVelocity(vx, vy, vz);
        this.move(MovementType.SELF, this.getVelocity());

        // Reduce speed against block collisions rather than allowing the car to slide through them.
        if (this.horizontalCollision) this.setVelocity(this.getVelocity().x * 0.35, this.getVelocity().y,
                this.getVelocity().z * 0.35);
    }
}
