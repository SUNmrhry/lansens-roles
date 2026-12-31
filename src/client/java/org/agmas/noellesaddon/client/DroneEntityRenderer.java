package org.agmas.noellesaddon.client;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.agmas.noellesaddon.DroneEntity;
import org.agmas.noellesaddon.NoellesAddon;

public class DroneEntityRenderer extends EntityRenderer<DroneEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(NoellesAddon.id("drone"), "main");
    private final DroneEntityModel model;

    public DroneEntityRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.model = new DroneEntityModel(ctx.getPart(LAYER));
    }

    @Override
    public Identifier getTexture(DroneEntity entity) {
        return NoellesAddon.id("textures/entity/drone.png");
    }

    @Override
    public void render(DroneEntity entity, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        matrices.scale(0.6F, 0.6F, 0.6F);
        this.model.setAngles(entity, 0.0F, 0.0F, entity.age + tickDelta, entity.getYaw(), entity.getPitch());
        this.model.render(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutout(this.getTexture(entity))), light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }
}
