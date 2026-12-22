package com.pasha.blackpowder.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.pasha.blackpowder.BlackpowderMod;
import com.pasha.blackpowder.entity.FieldCannonEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class FieldCannonModel extends EntityModel<FieldCannonEntity> {
    public static final ModelLayerLocation LAYER_LOCATION =
            new ModelLayerLocation(new ResourceLocation(BlackpowderMod.MOD_ID, "field_cannon"), "main");

    private final ModelPart carriage;
    private final ModelPart leftWheel;
    private final ModelPart rightWheel;
    private final ModelPart barrel;

    public FieldCannonModel(ModelPart root) {
        this.carriage = root.getChild("carriage");
        this.leftWheel = root.getChild("left_wheel");
        this.rightWheel = root.getChild("right_wheel");
        this.barrel = root.getChild("barrel");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // Wooden carriage cheeks, axle, and trail
        root.addOrReplaceChild("carriage", CubeListBuilder.create()
                // Axle beam
                .texOffs(0, 0).addBox(-11.0F, 15.0F, -2.0F, 22.0F, 3.0F, 4.0F)
                // Left cheek
                .texOffs(0, 8).addBox(-7.5F, 11.0F, -6.0F, 3.0F, 5.0F, 18.0F)
                // Right cheek
                .texOffs(0, 8).addBox(4.5F, 11.0F, -6.0F, 3.0F, 5.0F, 18.0F)
                // Cross bed under barrel
                .texOffs(0, 32).addBox(-5.0F, 14.0F, -5.0F, 10.0F, 3.0F, 12.0F)
                // Rear trail beam
                .texOffs(24, 32).addBox(-4.0F, 16.0F, 10.0F, 8.0F, 4.0F, 9.0F)
                // Trail ground skid
                .texOffs(0, 48).addBox(-5.0F, 20.0F, 15.0F, 10.0F, 4.0F, 5.0F),
                PartPose.ZERO);

        // Left spoked wheel (centered at Y=16.5, radius 7.5 -> reaches Y=24 ground)
        root.addOrReplaceChild("left_wheel", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-1.5F, -7.5F, -7.5F, 3.0F, 15.0F, 2.0F)
                .texOffs(44, 0).addBox(-1.5F, -7.5F, 5.5F, 3.0F, 15.0F, 2.0F)
                .texOffs(34, 48).addBox(-1.5F, -7.5F, -5.5F, 3.0F, 2.0F, 11.0F)
                .texOffs(34, 48).addBox(-1.5F, 5.5F, -5.5F, 3.0F, 2.0F, 11.0F)
                .texOffs(54, 0).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 12.0F, 2.0F)
                .texOffs(32, 42).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 12.0F)
                .texOffs(0, 58).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(-10.0F, 16.5F, 0.0F));

        // Right spoked wheel
        root.addOrReplaceChild("right_wheel", CubeListBuilder.create()
                .texOffs(44, 0).addBox(-1.5F, -7.5F, -7.5F, 3.0F, 15.0F, 2.0F)
                .texOffs(44, 0).addBox(-1.5F, -7.5F, 5.5F, 3.0F, 15.0F, 2.0F)
                .texOffs(34, 48).addBox(-1.5F, -7.5F, -5.5F, 3.0F, 2.0F, 11.0F)
                .texOffs(34, 48).addBox(-1.5F, 5.5F, -5.5F, 3.0F, 2.0F, 11.0F)
                .texOffs(54, 0).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 12.0F, 2.0F)
                .texOffs(32, 42).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 12.0F)
                .texOffs(0, 58).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F),
                PartPose.offset(10.0F, 16.5F, 0.0F));

        // Cast-iron cannon barrel with genuine recessed hollow muzzle bore
        root.addOrReplaceChild("barrel", CubeListBuilder.create()
                // Trunnions
                .texOffs(18, 58).addBox(-7.5F, -1.0F, -1.0F, 15.0F, 2.0F, 2.0F)
                // Heavy breech section
                .texOffs(26, 8).addBox(-4.0F, -4.0F, -3.0F, 8.0F, 8.0F, 11.0F)
                // Main chase barrel extending forward (-Z)
                .texOffs(26, 8).addBox(-3.2F, -3.2F, -18.0F, 6.4F, 6.4F, 15.0F)
                // Hollow muzzle reinforce ring (4 thick walls framing the recessed bore)
                .texOffs(18, 54).addBox(-3.8F, -3.8F, -20.2F, 7.6F, 1.5F, 2.4F)
                .texOffs(18, 54).addBox(-3.8F, 2.3F, -20.2F, 7.6F, 1.5F, 2.4F)
                .texOffs(18, 54).addBox(-3.8F, -2.3F, -20.2F, 1.5F, 4.6F, 2.4F)
                .texOffs(18, 54).addBox(2.3F, -2.3F, -20.2F, 1.5F, 4.6F, 2.4F)
                // Deep pitch-black bore recessed 2px inside the muzzle ring
                .texOffs(48, 54).addBox(-2.3F, -2.3F, -18.2F, 4.6F, 4.6F, 0.4F)
                // Cascabel knob at rear (+Z)
                .texOffs(18, 54).addBox(-2.0F, -2.0F, 8.0F, 4.0F, 4.0F, 3.0F),
                PartPose.offset(0.0F, 10.5F, -1.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(FieldCannonEntity entity, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        this.barrel.xRot = entity.getBarrelPitch() * Mth.DEG_TO_RAD;

        float recoilProgress = entity.getRecoilTicks() / 12.0F;
        this.barrel.z = -1.0F + recoilProgress * 4.5F;

        float wheelRot = entity.wheelRotation;
        this.leftWheel.xRot = wheelRot;
        this.rightWheel.xRot = wheelRot;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.carriage.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.leftWheel.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.rightWheel.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.barrel.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
