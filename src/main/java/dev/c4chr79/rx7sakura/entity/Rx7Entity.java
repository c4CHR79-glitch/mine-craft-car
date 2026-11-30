package dev.c4chr79.rx7sakura.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** A rideable, lightweight starter vehicle entity. */
public class Rx7Entity extends Entity {
    public Rx7Entity(EntityType<? extends Rx7Entity> type, World world) {
        super(type, world);
        this.set noGravity(false);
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
            double seatY = this.getY() + 0.9;
            updater.accept(passenger, this.getX(), seatY, this.getZ());
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;

        if (this.hasPassengers() && this.getFirstPassenger() instanceof PlayerEntity driver) {
            float throttle = driver.forwardSpeed;
            float steer = driver.sidewaysSpeed;
            if (Math.abs(throttle) > 0.01f) {
                this.setYaw(this.getYaw() - steer * 2.0f);
                double radians = Math.toRadians(this.getYaw());
                double speed = throttle * 0.035;
                this.setVelocity(-Math.sin(radians) * speed, this.getVelocity().y, Math.cos(radians) * speed);
            } else {
                this.setVelocity(this.getVelocity().multiply(0.82, 1.0, 0.82));
            }
        } else {
            this.setVelocity(this.getVelocity().multiply(0.8, 1.0, 0.8));
        }
        if (!this.hasNoGravity()) this.setVelocity(this.getVelocity().add(0, -0.04, 0));
        this.move(net.minecraft.entity.MovementType.SELF, this.getVelocity());
        if (this.isOnGround()) this.setVelocity(this.getVelocity().x, 0, this.getVelocity().z);
    }
}
