package dev.c4chr79.rx7sakura.client.render;

import dev.c4chr79.rx7sakura.Rx7SakuraMod;
import dev.c4chr79.rx7sakura.client.render.model.Rx7Model;
import dev.c4chr79.rx7sakura.entity.Rx7Entity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.util.Identifier;

public class Rx7Renderer extends MobEntityRenderer<Rx7Entity, Rx7Model> {
    private static final Identifier TEXTURE = new Identifier("minecraft", "textures/block/white_concrete.png");

    public Rx7Renderer(EntityRendererFactory.Context context) {
        super(context, new Rx7Model(context.getPart(Rx7Model.LAYER)), 0.45f);
    }

    @Override
    public Identifier getTexture(Rx7Entity entity) {
        return TEXTURE;
    }
}
