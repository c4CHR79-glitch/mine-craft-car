package dev.c4chr79.rx7sakura.client.sound;

import dev.c4chr79.rx7sakura.entity.Rx7Entity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;

/** Looping nearby engine rumble; pitch rises with the car's speed. */
public class Rx7EngineSound extends MovingSoundInstance {
    private final Rx7Entity car;

    public Rx7EngineSound(Rx7Entity car) {
        super(SoundEvents.ENTITY_MINECART_RIDING, SoundCategory.NEUTRAL,
                net.minecraft.util.math.random.Random.create());
        this.car = car;
        this.repeat = true;
        this.repeatDelay = 0;
        this.volume = 0.32f;
        this.attenuationType = AttenuationType.LINEAR;
    }

    @Override
    public void tick() {
        MinecraftClient client = MinecraftClient.getInstance();
        if (car.isRemoved() || client.player == null) {
            this.setDone();
            return;
        }

        this.x = car.getX();
        this.y = car.getY();
        this.z = car.getZ();
        double distance = client.player.squaredDistanceTo(car);
        if (distance > 20.0 * 20.0) {
            this.setDone();
            return;
        }

        double speed = Math.sqrt(car.getVelocity().x * car.getVelocity().x
                + car.getVelocity().z * car.getVelocity().z);
        float speedFactor = (float) MathHelper.clamp(speed / 0.34, 0.0, 1.0);
        this.pitch = 0.72f + speedFactor * 0.85f;
        this.volume = 0.20f + speedFactor * 0.42f;
    }
}
