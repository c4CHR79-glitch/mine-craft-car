package dev.c4chr79.rx7sakura.client;

import dev.c4chr79.rx7sakura.Rx7SakuraMod;
import dev.c4chr79.rx7sakura.client.render.Rx7Renderer;
import dev.c4chr79.rx7sakura.client.render.model.Rx7Model;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class Rx7SakuraClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(Rx7Model.LAYER, Rx7Model::getTexturedModelData);
        EntityRendererRegistry.register(Rx7SakuraMod.RX7, Rx7Renderer::new);
    }
}
