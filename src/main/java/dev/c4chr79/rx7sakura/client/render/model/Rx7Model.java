package dev.c4chr79.rx7sakura.client.render.model;

import dev.c4chr79.rx7sakura.Rx7SakuraMod;
import dev.c4chr79.rx7sakura.entity.Rx7Entity;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;

/** Detailed block-style coupe model with glass, aero, lights, wheels and trim. */
public class Rx7Model extends EntityModel<Rx7Entity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(Rx7SakuraMod.id("rx7"), "main");
    private final ModelPart body;
    private final ModelPart headlamps;

    public Rx7Model(ModelPart root) {
        this.body = root.getChild("body");
        this.headlamps = root.getChild("headlamps");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create()
                .uv(0, 0).cuboid(-13, -5, -24, 26, 5, 48, Dilation.NONE)
                .uv(0, 0).cuboid(-10, -8, -14, 20, 3, 28, Dilation.NONE)
                .uv(0, 0).cuboid(-15, -4, -24, 30, 3, 4, Dilation.NONE)
                .uv(0, 0).cuboid(-15, -4, 20, 30, 3, 4, Dilation.NONE)
                .uv(64, 0).cuboid(-9, -13, -10, 18, 2, 2, Dilation.NONE)
                .uv(64, 0).cuboid(-8, -13, 8, 16, 2, 2, Dilation.NONE)
                .uv(64, 0).cuboid(-9, -12, -8, 2, 6, 16, Dilation.NONE)
                .uv(64, 0).cuboid(7, -12, -8, 2, 6, 16, Dilation.NONE)
                .uv(0, 0).cuboid(-9, -13, -9, 18, 2, 18, Dilation.NONE)
                .uv(0, 0).cuboid(-16, -5, -19, 3, 3, 12, Dilation.NONE)
                .uv(0, 0).cuboid(13, -5, -19, 3, 3, 12, Dilation.NONE)
                .uv(0, 0).cuboid(-16, -5, 7, 3, 3, 12, Dilation.NONE)
                .uv(0, 0).cuboid(13, -5, 7, 3, 3, 12, Dilation.NONE)
                .uv(74, 74).cuboid(-15, -2, -9, 30, 2, 18, Dilation.NONE)
                .uv(0, 0).cuboid(-12, -2, 21, 24, 2, 4, Dilation.NONE)
                .uv(0, 100).cuboid(-17, -4, -17, 4, 9, 8, Dilation.NONE)
                .uv(0, 100).cuboid(13, -4, -17, 4, 9, 8, Dilation.NONE)
                .uv(0, 100).cuboid(-17, -4, 9, 4, 9, 8, Dilation.NONE)
                .uv(0, 100).cuboid(13, -4, 9, 4, 9, 8, Dilation.NONE)
                .uv(120, 16).cuboid(-13, -5, -23, 2, 1, 2, Dilation.NONE)
                .uv(120, 16).cuboid(11, -5, -23, 2, 1, 2, Dilation.NONE)
                .uv(120, 32).cuboid(-12, -5, 23, 8, 2, 1, Dilation.NONE)
                .uv(120, 32).cuboid(4, -5, 23, 8, 2, 1, Dilation.NONE)
                .uv(120, 48).cuboid(-8, -2, 23, 2, 2, 3, Dilation.NONE)
                .uv(120, 48).cuboid(6, -2, 23, 2, 2, 3, Dilation.NONE)
                .uv(0, 0).cuboid(-12, -9, -8, 3, 2, 3, Dilation.NONE)
                .uv(0, 0).cuboid(9, -9, -8, 3, 2, 3, Dilation.NONE)
                .uv(0, 0).cuboid(-14, -10, 17, 2, 4, 2, Dilation.NONE)
                .uv(0, 0).cuboid(12, -10, 17, 2, 4, 2, Dilation.NONE)
                .uv(0, 0).cuboid(-16, -7, 16, 32, 2, 8, Dilation.NONE),
                ModelTransform.pivot(0, 20, 0));

        // Separate render part: only the two pop-up lamps are rendered full-bright when switched on.
        root.addChild("headlamps", ModelPartBuilder.create()
                        .uv(120, 0).cuboid(-10, -6, -23, 7, 1, 2, Dilation.NONE)
                        .uv(120, 0).cuboid(3, -6, -23, 7, 1, 2, Dilation.NONE),
                ModelTransform.pivot(0, 20, 0));
        return TexturedModelData.of(data, 256, 128);
    }

    public void renderHeadlamps(MatrixStack matrices, VertexConsumer vertices, int light, int overlay) {
        this.headlamps.render(matrices, vertices, light, overlay);
    }

    @Override
    public void setAngles(Rx7Entity entity, float limbAngle, float limbDistance, float animationProgress,
                          float headYaw, float headPitch) {
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay,
                       float red, float green, float blue, float alpha) {
        body.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
