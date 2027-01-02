package org.agmas.noellesaddon.client;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import org.agmas.noellesaddon.DroneEntity;

public class DroneEntityModel extends SinglePartEntityModel<DroneEntity> {
    private final ModelPart root;

    public DroneEntityModel(ModelPart root) {
        this.root = root;
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();
        ModelPartData drone = root.addChild("drone", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 24.0F, 0.0F));
        ModelPartData body = drone.addChild("BODY", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-7.5F, -1.5F, -4.5F, 8.0F, 3.0F, 4.0F), ModelTransform.pivot(3.5F, -0.5F, 2.5F));
        body.addChild("cube_r1", ModelPartBuilder.create().uv(16, 17)
                .cuboid(-2.5F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), ModelTransform.of(-8.0F, 0.0F, -6.0F, 0.0F, -0.7854F, 0.0F));
        body.addChild("cube_r2", ModelPartBuilder.create().uv(16, 15)
                .cuboid(-2.5F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), ModelTransform.of(-8.0F, 0.0F, 1.0F, 0.0F, 0.7854F, 0.0F));
        body.addChild("cube_r3", ModelPartBuilder.create().uv(16, 13)
                .cuboid(-2.5F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, 0.0F, 0.0F, -0.7854F, 0.0F));
        body.addChild("cube_r4", ModelPartBuilder.create().uv(16, 11)
                .cuboid(-2.5F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F), ModelTransform.of(0.0F, 0.0F, -5.0F, 0.0F, 0.7854F, 0.0F));
        root.addChild("propeller1", ModelPartBuilder.create().uv(0, 11)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 0.0F, 4.0F), ModelTransform.pivot(5.5F, 23.0F, 4.5F));
        root.addChild("propeller2", ModelPartBuilder.create().uv(0, 15)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 0.0F, 4.0F), ModelTransform.pivot(-5.5F, 23.0F, -4.5F));
        root.addChild("propeller3", ModelPartBuilder.create().uv(16, 7)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 0.0F, 4.0F), ModelTransform.pivot(-5.5F, 23.0F, 4.5F));
        root.addChild("propeller4", ModelPartBuilder.create().uv(0, 7)
                .cuboid(-2.0F, 0.0F, -2.0F, 4.0F, 0.0F, 4.0F), ModelTransform.pivot(5.5F, 23.0F, -4.5F));
        return TexturedModelData.of(modelData, 32, 32);
    }

    @Override
    public ModelPart getPart() {
        return this.root;
    }

    @Override
    public void setAngles(DroneEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {
        float angle = animationProgress * 0.8F;
        this.root.getChild("propeller1").yaw = angle;
        this.root.getChild("propeller2").yaw = angle;
        this.root.getChild("propeller3").yaw = -angle;
        this.root.getChild("propeller4").yaw = -angle;
    }
}
