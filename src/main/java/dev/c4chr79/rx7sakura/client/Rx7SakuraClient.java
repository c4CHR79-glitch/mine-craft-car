package dev.c4chr79.rx7sakura.client;

import dev.c4chr79.rx7sakura.Rx7SakuraMod;
import dev.c4chr79.rx7sakura.client.render.Rx7Renderer;
import dev.c4chr79.rx7sakura.client.render.model.Rx7Model;
import dev.c4chr79.rx7sakura.client.sound.Rx7EngineSound;
import dev.c4chr79.rx7sakura.entity.Rx7Entity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.Map;
import java.util.WeakHashMap;

public class Rx7SakuraClient implements ClientModInitializer {
    private static final Map<Rx7Entity, Rx7EngineSound> ENGINE_SOUNDS = new WeakHashMap<>();

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(Rx7Model.LAYER, Rx7Model::getTexturedModelData);
        EntityRendererRegistry.register(Rx7SakuraMod.RX7, Rx7Renderer::new);
        ClientTickEvents.END_CLIENT_TICK.register(Rx7SakuraClient::tickNearbyEngineSounds);
        HudRenderCallback.EVENT.register(Rx7SakuraClient::renderSpeedometer);
    }

    private static void tickNearbyEngineSounds(MinecraftClient client) {
        if (client.world == null || client.player == null) {
            ENGINE_SOUNDS.clear();
            return;
        }

        for (Rx7Entity car : client.world.getEntitiesByClass(Rx7Entity.class,
                client.player.getBoundingBox().expand(24.0), entity -> entity.isAlive())) {
            Rx7EngineSound sound = ENGINE_SOUNDS.computeIfAbsent(car, Rx7EngineSound::new);
            if (!client.getSoundManager().isPlaying(sound)) {
                client.getSoundManager().play(sound);
            }
        }
        ENGINE_SOUNDS.entrySet().removeIf(entry -> entry.getKey().isRemoved());
    }

    private static void renderSpeedometer(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !(client.player.getVehicle() instanceof Rx7Entity car)) return;

        int kmh = (int) Math.round(car.getSpeedKmh());
        String label = "VITESSE  " + kmh + " km/h";
        int x = 10;
        int y = 10;
        int width = client.textRenderer.getWidth(label) + 12;
        context.fill(x, y, x + width, y + 22, 0xA9000000);
        context.drawTextWithShadow(client.textRenderer, Text.literal(label), x + 6, y + 7, 0xFFFFFFFF);
    }
}
