package dev.c4chr79.rx7sakura.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** Rideable RX-7 with progressive acceleration, steering, drift and headlights. */
public class Rx7Entity extends Entity {
    private static final double MAX_FORWARD_SPEED = 0.34;
    private static final double MAX_REVERSE_SPEED = 0.16;
    private static final double ACCELERATION = 0.012;
    private static final double COAST = 0.985;
    private static final double BRAKE = 0.90;
    private boolean headlightsOn;

    public Rx7Entity(EntityType<? extends Rx7Entity> type, World world) {
        super(type, world);
    }

    @Override
    protected void initDataTracker() {
    }

    /** Converts Minecraft blocks/tick to km/h (1 block/tick = 72 km/h). */
    public double getSpeedKmh() {
        return Math.sqrt(getVelocity().x * getVelocity().x + getVelocity().z * getVelocity().z) * 72.0;
    }

    public boolean areHeadlightsOn() {
        return headlightsOn;
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        headlightsOn = nbt.getBoolean("HeadlightsOn");
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putBoolean("HeadlightsOn", headlightsOn);
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (this.getWorld().isClient) return ActionResult.SUCCESS;
        if (player.isSneaking()) {
            headlightsOn = !headlightsOn;
            player.sendMessage(Text.literal(headlightsOn ? "§ePhares allumés" : "§7Phares éteints"), true);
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
        double forwardSpeed = vx * -Math.sin(yawRadians) + vz * Math.cos(yawRadians);
        boolean drifting = false;

        if (getFirstPassenger() instanceof PlayerEntity driver) {
            // Vehicle input: W accelerates, S brakes/reverses, A/D steer, sprint acts as handbrake.
            float throttle = MathHelper.clamp(driver.forwardSpeed, -1.0f, 1.0f);
            float steering = MathHelper.clamp(driver.sidewaysSpeed, -1.0f, 1.0f);
            drifting = driver.isSprinting() && Math.abs(steering) > 0.15f && Math.abs(forwardSpeed) > 0.055;

            if (Math.abs(throttle) > 0.01f) {
                if (Math.signum(forwardSpeed) != Math.signum(throttle) && Math.abs(forwardSpeed) > 0.02) {
                    forwardSpeed *= BRAKE;
                } else {
                    forwardSpeed += throttle * ACCELERATION;
                }
                forwardSpeed = MathHelper.clamp(forwardSpeed, -MAX_REVERSE_SPEED, MAX_FORWARD_SPEED);
            } else {
                forwardSpeed *= COAST;
            }

            if (Math.abs(forwardSpeed) > 0.003 && Math.abs(steering) > 0.01f) {
                float steeringScale = (float) MathHelper.clamp(Math.abs(forwardSpeed) / 0.12, 0.25, 1.0);
                float turnRate = drifting ? 4.2f : 2.4f;
                setYaw(getYaw() - steering * steeringScale * (forwardSpeed < 0 ? -1.0f : 1.0f) * turnRate);
            }

            yawRadians = Math.toRadians(getYaw());
            double forwardX = -Math.sin(yawRadians) * forwardSpeed;
            double forwardZ = Math.cos(yawRadians) * forwardSpeed;
            if (drifting) {
                double grip = 0.72;
                vx = forwardX * (1.0 - grip) + vx * grip;
                vz = forwardZ * (1.0 - grip) + vz * grip;
            } else {
                vx = forwardX;
                vz = forwardZ;
            }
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
