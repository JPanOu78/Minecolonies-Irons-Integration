package com.minecoloniesirons.mixin;

import com.minecolonies.api.colony.ICitizen;
import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.IColonyView;
import com.minecolonies.api.colony.buildings.ICommonBuilding;
import com.minecolonies.api.inventory.container.ContainerCitizenInventory;
import com.minecolonies.api.util.ItemStackUtils;
import com.minecolonies.core.entity.citizen.EntityCitizen;
import com.minecoloniesirons.colony.equipment.ModIronsEquipmentTypes;
import com.minecoloniesirons.colony.jobs.JobMage;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "com.minecolonies.api.inventory.container.ContainerCitizenInventory$2", remap = false)
public abstract class ContainerCitizenInventoryArmorSlotMixin {

    @Shadow(aliases = {"this$0"}, remap = false)
    private ContainerCitizenInventory this$0;

    @Shadow(aliases = {"val$equipmentSlot"}, remap = false)
    private EquipmentSlot val$equipmentSlot;

    @Shadow(aliases = {"val$colony"}, remap = false)
    private IColony val$colony;

    @Shadow(aliases = {"val$citizenId"}, remap = false)
    private int val$citizenId;

    @Shadow(aliases = {"val$workBuilding"}, remap = false)
    private BlockPos val$workBuilding;

    /**
     * Intercepts citizen GUI armor slot validation.
     * Allows Mages to equip Iron's Spells magic robes and standard armor according to unlocked research tier
     * and tower level, while strictly preventing non-Mage guards/citizens from equipping magic robes.
     */
    @Inject(method = "mayPlace(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void onMayPlace(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack == null || stack.isEmpty()) {
            return;
        }

        boolean isMage = isMageCitizen();
        if (isMage) {
            int buildingLevel = 1;
            if (this.val$workBuilding != null && this.val$colony != null && this.val$colony.getCommonBuildingManager() != null) {
                var building = this.val$colony.getCommonBuildingManager().getBuilding(this.val$workBuilding);
                if (building != null) {
                    buildingLevel = Math.max(1, building.getBuildingLevel());
                }
            } else if (this.this$0 != null && this.this$0.getCitizenData() != null) {
                if (this.this$0.getCitizenData() instanceof com.minecolonies.api.colony.ICitizenData data && data.getWorkBuilding() != null) {
                    buildingLevel = Math.max(1, data.getWorkBuilding().getBuildingLevel());
                }
            }
            int maxTier = ModIronsEquipmentTypes.getMageMaxTier(this.val$colony, buildingLevel);

            // Mages strictly equip only Magic Robes / Mana armor for this slot up to their unlocked Guard Tower tier
            if (ModIronsEquipmentTypes.isRobeItemForSlot(stack, this.val$equipmentSlot)) {
                int robeTier = ModIronsEquipmentTypes.getRobeTier(stack);
                cir.setReturnValue(robeTier <= maxTier);
                return;
            }

            // Non-magic / standard armor and other items are strictly rejected for Mages
            cir.setReturnValue(false);
            return;
        }

        // Non-Mage citizens cannot equip magic armor/robes
        if (ModIronsEquipmentTypes.isMagicArmor(stack)) {
            cir.setReturnValue(false);
            return;
        }
    }

    /**
     * When armor is placed into the slot via citizen GUI (manual or shift-click),
     * immediately cancel or overrule any open request for this armor slot for this citizen,
     * ensuring immediate UI feedback and removal from open requests.
     */
    @Inject(method = "set(Lnet/minecraft/world/item/ItemStack;)V", at = @At("TAIL"), remap = false, require = 0)
    private void onSetArmorTail(ItemStack stack, CallbackInfo ci) {
        if (stack == null || stack.isEmpty()) {
            return;
        }

        if (this.val$colony == null || this.val$workBuilding == null) {
            return;
        }

        try {
            var sbm = this.val$colony.getServerBuildingManager();
            if (sbm == null) return;
            var commonBuilding = sbm.getBuilding(this.val$workBuilding);
            if (!(commonBuilding instanceof com.minecolonies.api.colony.buildings.IBuilding building)) return;
            var cm = this.val$colony.getCitizenManager();
            if (cm == null) return;
            var citizen = cm.getCivilian(this.val$citizenId);
            int cId = (citizen != null) ? citizen.getId() : this.val$citizenId;
            if (cId <= 0 && this.this$0 != null && this.this$0.getCitizenData() != null) {
                cId = this.this$0.getCitizenData().getId();
            }
            if (cId <= 0) return;

            var rm = this.val$colony.getRequestManager();
            if (rm == null) return;

            boolean isMage = isMageCitizen();
            EquipmentSlot slot = this.val$equipmentSlot;

            if (isMage && ModIronsEquipmentTypes.isRobeItemForSlot(stack, slot)) {
                for (var r : building.getOpenRequests(cId)) {
                    if (r == null) continue;
                    Object req = r.getRequest();
                    if (req instanceof com.minecolonies.api.colony.requestsystem.requestable.Tool toolReq) {
                        var eq = toolReq.getEquipmentType();
                        if (ModIronsEquipmentTypes.isMatchingSlotEquipmentType(eq, slot)) {
                            try {
                                rm.overruleRequest(r.getId(), stack.copy());
                            } catch (Throwable t) {
                                rm.updateRequestState(r.getId(), com.minecolonies.api.colony.requestsystem.request.RequestState.CANCELLED);
                            }
                        }
                    }
                }
                building.markDirty();
            }
        } catch (Throwable ignored) {
        }
    }

    private boolean isMageCitizen() {
        if (this.this$0 != null) {
            ICitizen citizen = this.this$0.getCitizenData();
            if (ModIronsEquipmentTypes.isMageCitizen(citizen)) {
                return true;
            }
            if (this.this$0.getEntity().isPresent() && this.this$0.getEntity().get() instanceof EntityCitizen ec) {
                if (ec.getCitizenJobHandler() != null && ec.getCitizenJobHandler().getColonyJob() instanceof JobMage) {
                    return true;
                }
            }
        }
        if (this.val$colony != null) {
            if (this.val$colony instanceof IColonyView cv) {
                return ModIronsEquipmentTypes.isMageCitizen(cv.getCitizen(this.val$citizenId));
            } else if (this.val$colony.getCitizenManager() != null) {
                return ModIronsEquipmentTypes.isMageCitizen(this.val$colony.getCitizenManager().getCivilian(this.val$citizenId));
            }
        }
        return false;
    }
}
