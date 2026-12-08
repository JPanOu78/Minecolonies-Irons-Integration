package com.minecoloniesirons.mixin;

import com.minecolonies.api.colony.ICitizenDataView;
import com.minecolonies.api.entity.citizen.AbstractEntityCitizen;
import com.minecolonies.core.client.render.CitizenArmorLayer;
import com.minecoloniesirons.client.render.GeckoArmorRenderHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.animatable.GeoItem;

@Mixin(value = CitizenArmorLayer.class, remap = false)
public abstract class CitizenArmorLayerMixin {

    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "renderArmorPiece(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lcom/minecolonies/api/entity/citizen/AbstractEntityCitizen;Lnet/minecraft/world/entity/EquipmentSlot;ILnet/minecraft/client/model/HumanoidModel;Lcom/minecolonies/api/colony/ICitizenDataView;)V", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void onRenderArmorPiece(
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            AbstractEntityCitizen citizen,
            EquipmentSlot slot,
            int packedLight,
            HumanoidModel<?> model,
            ICitizenDataView citizenDataView,
            CallbackInfo ci) {
        if (citizen == null || slot == null) {
            return;
        }

        // Always copy animated pose from the parent model (CitizenModel or MCA Reborn CitizenMCAModel)
        // to the armor model before any rendering occurs.
        HumanoidModel<?> parentModel = null;
        try {
            parentModel = ((HumanoidArmorLayer<?, ?, ?>) (Object) this).getParentModel();
            if (parentModel != null && model != null) {
                ((HumanoidModel) parentModel).copyPropertiesTo((HumanoidModel) model);
            }
        } catch (Throwable ignored) {
        }

        ItemStack stack = citizenDataView != null ? citizenDataView.getDisplayArmor(slot) : ItemStack.EMPTY;
        if (stack == null || stack.isEmpty()) {
            stack = citizen.getItemBySlot(slot);
        }
        if ((stack == null || stack.isEmpty()) && citizenDataView != null && citizenDataView.getInventory() != null) {
            stack = citizenDataView.getInventory().getArmorInSlot(slot);
        }

        if (stack != null && !stack.isEmpty()) {
            HumanoidModel<?> effectiveParent = parentModel != null ? parentModel : model;
            boolean isIronsArmor = "irons_spellbooks".equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace());
            if (stack.getItem() instanceof GeoItem || isIronsArmor) {
                // Cancel vanilla HumanoidArmorLayer to prevent missing-texture fallback on 3D GeckoLib armor
                ci.cancel();
                GeckoArmorRenderHelper.tryRenderGeoArmor(
                        poseStack,
                        bufferSource,
                        citizen,
                        stack,
                        slot,
                        effectiveParent,
                        model,
                        packedLight
                );
            }
        }
    }
}
