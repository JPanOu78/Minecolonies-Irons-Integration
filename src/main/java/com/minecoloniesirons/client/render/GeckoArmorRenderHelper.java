package com.minecoloniesirons.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.util.InternalUtil;

/**
 * Bridges MineColonies CitizenArmorLayer with GeckoLib GeoArmorRenderer.
 * Renders 3D animated armor (such as Iron's Spells wizard robes, hats, and
 * armor)
 * cleanly on colony citizens and MCA Reborn models with full limb animation sync.
 */
public class GeckoArmorRenderHelper {

    public static boolean tryRenderGeoArmor(
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        LivingEntity entity,
        ItemStack stack,
        EquipmentSlot slot,
        HumanoidModel<?> parentModel,
        HumanoidModel<?> baseModel,
        int light
    ) {
        if (!ModList.get().isLoaded("geckolib")) {
            return false;
        }
        return tryRenderGeoArmorInternal(poseStack, bufferSource, entity, stack, slot, parentModel, baseModel, light);
    }

    public static void setPartVisibility(HumanoidModel<?> model, EquipmentSlot slot) {
        if (model == null || slot == null) return;
        model.setAllVisible(false);
        switch (slot) {
            case HEAD -> {
                model.head.visible = true;
                model.hat.visible = true;
            }
            case CHEST -> {
                model.body.visible = true;
                model.rightArm.visible = true;
                model.leftArm.visible = true;
            }
            case LEGS -> {
                model.body.visible = true;
                model.rightLeg.visible = true;
                model.leftLeg.visible = true;
            }
            case FEET -> {
                model.rightLeg.visible = true;
                model.leftLeg.visible = true;
            }
            default -> {
            }
        }
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    private static boolean tryRenderGeoArmorInternal(
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        LivingEntity entity,
        ItemStack stack,
        EquipmentSlot slot,
        HumanoidModel<?> parentModel,
        HumanoidModel<?> baseModel,
        int light
    ) {
        try {
            if (stack.getItem() instanceof GeoItem) {
                float partialTick = 0.0f;
                try {
                    if (Minecraft.getInstance().getTimer() != null) {
                        partialTick = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
                    }
                } catch (Throwable ignored) {
                }

                float limbSwing = 0.0f;
                float limbSwingAmount = 0.0f;
                if (entity.walkAnimation != null) {
                    limbSwing = entity.walkAnimation.position(partialTick);
                    limbSwingAmount = entity.walkAnimation.speed(partialTick);
                }

                float netHeadYaw = Mth.rotLerp(partialTick, entity.yHeadRotO, entity.yHeadRot)
                        - Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot);
                float headPitch = Mth.rotLerp(partialTick, entity.xRotO, entity.getXRot());
                float lerpedTicks = entity.tickCount + partialTick;

                HumanoidModel rawParent = parentModel != null ? parentModel : baseModel;
                HumanoidModel rawBase = baseModel != null ? baseModel : parentModel;
                if (rawParent != null && rawBase != null && rawParent != rawBase) {
                    rawParent.copyPropertiesTo(rawBase);
                }
                setPartVisibility(rawBase, slot);

                boolean rendered = InternalUtil.tryRenderGeoArmorPiece(
                    poseStack,
                    bufferSource,
                    entity,
                    stack,
                    slot,
                    rawParent,
                    rawBase,
                    partialTick,
                    light,
                    limbSwing,
                    limbSwingAmount,
                    lerpedTicks,
                    netHeadYaw,
                    headPitch,
                    GeckoArmorRenderHelper::setPartVisibility
                );

                if (bufferSource instanceof MultiBufferSource.BufferSource bs) {
                    bs.endBatch();
                }
                return rendered;
            }
        } catch (Throwable ignored) {
            // Safe fallback
        }
        return false;
    }
}
