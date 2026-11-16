package com.minecoloniesirons.mixin;

import com.minecolonies.api.colony.ICitizenData;
import com.minecolonies.api.colony.requestsystem.requestable.IRequestable;
import com.minecolonies.api.colony.requestsystem.requestable.Tool;
import com.minecolonies.api.colony.requestsystem.token.IToken;
import com.minecolonies.api.equipment.ModEquipmentTypes;
import com.minecolonies.api.equipment.registry.EquipmentTypeEntry;
import com.minecolonies.core.colony.buildings.AbstractBuilding;
import com.minecoloniesirons.colony.equipment.ModIronsEquipmentTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractBuilding.class, remap = false)
public class AbstractBuildingMixin {

    /**
     * Strictly blocks Mage citizens from ever creating requests for standard non-magic armor or shields.
     * Reserving all Mage armor requests exclusively for Iron's Spells magic robes.
     */
    @Inject(method = "createRequest(Lcom/minecolonies/api/colony/ICitizenData;Lcom/minecolonies/api/colony/requestsystem/requestable/IRequestable;Z)Lcom/minecolonies/api/colony/requestsystem/token/IToken;", at = @At("HEAD"), cancellable = true)
    private void onCreateRequest(ICitizenData citizen, IRequestable requestable, boolean sync, CallbackInfoReturnable<IToken<?>> cir) {
        if (ModIronsEquipmentTypes.isMageCitizen(citizen)) {
            if (requestable instanceof Tool tool) {
                EquipmentTypeEntry type = tool.getEquipmentType();
                if (type != null) {
                    if (type.equals(ModEquipmentTypes.helmet.get())
                            || type.equals(ModEquipmentTypes.chestplate.get())
                            || type.equals(ModEquipmentTypes.leggings.get())
                            || type.equals(ModEquipmentTypes.boots.get())
                            || type.equals(ModEquipmentTypes.shield.get())) {
                        cir.setReturnValue(null);
                    }
                }
            }
        }
    }
}
