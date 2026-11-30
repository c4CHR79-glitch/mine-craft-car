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
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/** Blocky low-poly body: long coupe, cabin, bumpers and four wheel arches. */
public class Rx7Model extends EntityModel<Rx7Entity> {
    public static final net.minecraft.client.render.entity.model.EntityModelLayer LAYER =
            new net.minecraft.client.render.entity.model.EntityModelLayer(Rx7SakuraMod.id("rx7"), "main");
    private final ModelPart body;

    public Rx7Model(ModelPart root) {
        this.body = root.getChild("body");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("body", ModelPartBuilder.create()
                .uv(0, 0).cuboid(-14, -5, -24, 28, 5, 48, Dilation.NONE)
                .uv(0, 0).cuboid(-9, -12, -9, 18, 7, 19, Dilation.NONE)
                .uv(0, 0).cuboid(-15, -4, -25, 30, 3, 3, Dilation.NONE)
                .uv(0, 0).cuboid(-15, -4, 22, 30, 3, 3, Dilation.NONE)
                // Wheel shapes sit outboard; the atlas contains metallic BBS-inspired spokes.
                .uv(0, 100).cuboid(-16, -3, -17, 4, 9, 8, Dilation.NONE)
                .uv(0, 100).cuboid(12, -3, -17, 4, 9, 8, Dilation.NONE)
                .uv(0, 100).cuboid(-16, -3, 9, 4, 9, 8, Dilation.NONE)
                .uv(0, 100).cuboid(12, -3, 9, 4, 9, 8, Dilation.NONE)
                .uv(0, 74).cuboid(-15, -2, -8, 30, 2, 17, Dilation.NONE)
                .uv(0, 0).cuboid(-13, -9, 19, 26, 2, 5, Dilation.NONE),
                ModelTransform.pivot(0, 20, 0));
        return TexturedModelData.of(data, 256, 128);
    }

    @Override
    public void setAngles(Rx7Entity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        body.yaw = MathHelper.HALF_PI - entity.getYaw() * MathHelper.RADIANS_PER_DEGREE;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, float red, float green, float blue, float alpha) {
        body.render(matrices, vertices, light, overlay, red, green, blue, alpha);
    }
}
