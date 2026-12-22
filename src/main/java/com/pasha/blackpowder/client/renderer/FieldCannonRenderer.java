package com.pasha.blackpowder.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.pasha.blackpowder.BlackpowderMod;
import com.pasha.blackpowder.client.model.FieldCannonModel;
import com.pasha.blackpowder.entity.FieldCannonEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public class FieldCannonRenderer extends EntityRenderer<FieldCannonEntity> {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(BlackpowderMod.MOD_ID, "textures/entity/field_cannon.png");

    private final FieldCannonModel model;

    public FieldCannonRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = new FieldCannonModel(context.bakeLayer(FieldCannonModel.LAYER_LOCATION));
        this.shadowRadius = 0.9F;
    }

    @Override
    public void render(FieldCannonEntity entity, float entityYaw, float partialTicks,
                       PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        float lerpedYaw = Mth.rotLerp(partialTicks, entity.yRotO, entity.getYRot());
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - lerpedYaw));
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0F, -1.501F, 0.0F);

        float prevWheel = entity.wheelRotation;
        entity.wheelRotation = Mth.lerp(partialTicks, entity.wheelRotationO, entity.wheelRotation);
        this.model.setupAnim(entity, 0.0F, 0.0F, entity.tickCount + partialTicks, 0.0F, 0.0F);
        entity.wheelRotation = prevWheel;

        VertexConsumer vc = buffer.getBuffer(this.model.renderType(getTextureLocation(entity)));
        this.model.renderToBuffer(poseStack, vc, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        poseStack.popPose();

        // Render tow rope to mount when hitched
        int towId = entity.getTowingEntityId();
        if (towId != -1) {
            Entity mount = entity.level().getEntity(towId);
            if (mount != null) {
                renderTowRope(entity, mount, partialTicks, poseStack, buffer, packedLight);
            }
        }

        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    private void renderTowRope(FieldCannonEntity cannon, Entity mount, float partialTicks,
                               PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        Vec3 cannonPos = cannon.getPosition(partialTicks);
        float yawRad = Mth.rotLerp(partialTicks, cannon.yRotO, cannon.getYRot()) * Mth.DEG_TO_RAD;
        // Trail attachment point behind cannon
        double startX = Mth.sin(yawRad) * 1.1;
        double startY = 0.45;
        double startZ = -Mth.cos(yawRad) * 1.1;

        Vec3 mountPos = mount.getPosition(partialTicks).add(0.0, mount.getBbHeight() * 0.55, 0.0);
        float dx = (float) (mountPos.x - cannonPos.x - startX);
        float dy = (float) (mountPos.y - cannonPos.y - startY);
        float dz = (float) (mountPos.z - cannonPos.z - startZ);

        poseStack.pushPose();
        poseStack.translate(startX, startY, startZ);
        VertexConsumer consumer = buffer.getBuffer(RenderType.leash());
        Matrix4f matrix = poseStack.last().pose();

        float invLen = (1.0F / Mth.sqrt(dx * dx + dz * dz + 0.0001F)) * 0.035F;
        float offX = dz * invLen;
        float offZ = dx * invLen;

        int segments = 12;
        for (int i = 0; i <= segments; i++) {
            float t = (float) i / segments;
            float x = dx * t;
            float y = dy * t - Mth.sin(t * Mth.PI) * 0.15F;
            float z = dz * t;
            float shade = (i % 2 == 0) ? 1.0F : 0.82F;
            float r = 0.52F * shade;
            float g = 0.36F * shade;
            float b = 0.22F * shade;

            consumer.vertex(matrix, x + offX, y + 0.025F, z - offZ).color(r, g, b, 1.0F).uv2(packedLight).endVertex();
            consumer.vertex(matrix, x - offX, y - 0.025F, z + offZ).color(r, g, b, 1.0F).uv2(packedLight).endVertex();
        }
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(FieldCannonEntity entity) {
        return TEXTURE;
    }
}
