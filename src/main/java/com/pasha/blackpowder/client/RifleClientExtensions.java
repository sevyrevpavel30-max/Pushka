package com.pasha.blackpowder.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.pasha.blackpowder.config.BlackpowderConfig;
import com.pasha.blackpowder.item.FlintlockRifleItem;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

public class RifleClientExtensions implements IClientItemExtensions {
    public static final RifleClientExtensions INSTANCE = new RifleClientExtensions();

    // Two-handed shoulder-aiming stance (when rifle is loaded & ready to shoot)
    public static final HumanoidModel.ArmPose AIM_POSE = HumanoidModel.ArmPose.create(
            "BLACKPOWDER_RIFLE_AIM", true, (model, entity, arm) -> {
                boolean right = arm == HumanoidArm.RIGHT;
                ModelPart mainArm = right ? model.rightArm : model.leftArm;
                ModelPart offArm = right ? model.leftArm : model.rightArm;
                float sign = right ? 1.0F : -1.0F;

                mainArm.yRot = model.head.yRot - 0.08F * sign;
                mainArm.xRot = -((float) Math.PI / 2.0F) + model.head.xRot + 0.06F;
                mainArm.zRot = 0.0F;

                offArm.yRot = model.head.yRot + 0.62F * sign;
                offArm.xRot = -((float) Math.PI / 2.0F) + model.head.xRot + 0.14F;
                offArm.zRot = 0.0F;
            }
    );

    // Relaxed two-handed low-ready carry stance (when unloaded)
    public static final HumanoidModel.ArmPose CARRY_POSE = HumanoidModel.ArmPose.create(
            "BLACKPOWDER_RIFLE_CARRY", true, (model, entity, arm) -> {
                boolean right = arm == HumanoidArm.RIGHT;
                ModelPart mainArm = right ? model.rightArm : model.leftArm;
                ModelPart offArm = right ? model.leftArm : model.rightArm;
                float sign = right ? 1.0F : -1.0F;

                mainArm.yRot = -0.18F * sign;
                mainArm.xRot = -0.78F;
                mainArm.zRot = 0.0F;

                offArm.yRot = 0.64F * sign;
                offArm.xRot = -0.88F;
                offArm.zRot = 0.0F;
            }
    );

    // Muzzle-loading stance (holding rifle diagonally while off-hand rams powder & ball)
    public static final HumanoidModel.ArmPose RELOAD_POSE = HumanoidModel.ArmPose.create(
            "BLACKPOWDER_RIFLE_RELOAD", true, (model, entity, arm) -> {
                boolean right = arm == HumanoidArm.RIGHT;
                ModelPart mainArm = right ? model.rightArm : model.leftArm;
                ModelPart offArm = right ? model.leftArm : model.rightArm;
                float sign = right ? 1.0F : -1.0F;

                float ramMotion = Mth.sin((entity.tickCount) * 0.65F) * 0.24F;

                mainArm.yRot = -0.32F * sign;
                mainArm.xRot = -0.58F;
                mainArm.zRot = 0.12F * sign;

                offArm.yRot = 0.52F * sign;
                offArm.xRot = -1.25F + ramMotion;
                offArm.zRot = -0.10F * sign;
            }
    );

    @Override
    @Nullable
    public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
        if (entity.isUsingItem() && entity.getUsedItemHand() == hand) {
            return RELOAD_POSE;
        }
        if (FlintlockRifleItem.isLoaded(stack)) {
            return AIM_POSE;
        }
        return CARRY_POSE;
    }

    @Override
    public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm,
                                           ItemStack stack, float partialTick, float equipProcess, float swingProcess) {
        int side = (arm == HumanoidArm.RIGHT) ? 1 : -1;
        boolean loaded = FlintlockRifleItem.isLoaded(stack);
        boolean reloading = player.isUsingItem() && player.getUseItem() == stack;

        // Equip drop offset
        float equipY = equipProcess * -0.55F;

        if (reloading) {
            // Muzzle-loading animation: lower & tilt rifle, then two crisp ramrod strokes
            int reloadTicks = Math.max(1, BlackpowderConfig.RIFLE_RELOAD_TICKS.get());
            float elapsed = (stack.getUseDuration() - player.getUseItemRemainingTicks()) + partialTick;
            float progress = Mth.clamp(elapsed / reloadTicks, 0.0F, 1.0F);

            // Smooth enter/exit envelope
            float env;
            if (progress < 0.18F) {
                env = progress / 0.18F;
            } else if (progress > 0.84F) {
                env = (1.0F - progress) / 0.16F;
            } else {
                env = 1.0F;
            }

            float ramStroke = Mth.sin(progress * Mth.PI * 4.0F) * 0.055F * env;

            poseStack.translate(
                    side * (0.48F - 0.22F * env),
                    -0.46F + equipY - 0.16F * env + ramStroke,
                    -0.68F + 0.12F * env
            );
            poseStack.mulPose(Axis.XP.rotationDegrees(32.0F * env + ramStroke * 80.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(side * 24.0F * env));
            poseStack.mulPose(Axis.ZP.rotationDegrees(-side * 18.0F * env));
            return true;
        }

        // Firing recoil kick (driven by item cooldown right after firing)
        float cooldown = player.getCooldowns().getCooldownPercent(stack.getItem(), partialTick);
        float recoil = (!loaded && cooldown > 0.0F) ? (cooldown * cooldown) : 0.0F;

        if (loaded) {
            // Combat ready / ADS when sneaking
            boolean aiming = player.isCrouching();
            float tx = aiming ? (side * 0.14F) : (side * 0.36F);
            float ty = aiming ? (-0.25F) : (-0.34F);
            float tz = aiming ? (-0.54F) : (-0.64F);

            poseStack.translate(tx, ty + equipY, tz);
            if (!aiming) {
                poseStack.mulPose(Axis.YP.rotationDegrees(side * 3.0F));
            }
        } else {
            // Unloaded relaxed carry + recoil kickback right after shot
            poseStack.translate(
                    side * 0.44F,
                    -0.44F + equipY + recoil * 0.09F,
                    -0.68F + recoil * 0.22F
            );
            poseStack.mulPose(Axis.XP.rotationDegrees(-7.0F + recoil * 24.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(side * 6.0F));
            poseStack.mulPose(Axis.ZP.rotationDegrees(-side * 5.0F));
        }

        return true;
    }
}
