package com.minecoloniesirons.mixin;

import com.minecolonies.api.equipment.ModEquipmentTypes;
import com.minecolonies.api.equipment.registry.EquipmentTypeEntry;
import com.minecoloniesirons.colony.equipment.ModIronsEquipmentTypes;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EquipmentTypeEntry.class, remap = false)
public class EquipmentTypeEntryMixin {

    /**
     * Prevents standard armor equipment entries (helmet, chestplate, leggings, boots)
     * from matching magic armor / robes, ensuring warehouse requests and couriers
     * never supply magic armor to non-mage requests.
     */
    @Inject(method = "checkIsEquipment(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
    private void onCheckIsEquipment(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        EquipmentTypeEntry entry = (EquipmentTypeEntry) (Object) this;
        if (ModIronsEquipmentTypes.isMagicArmor(stack)) {
            if (entry.equals(ModEquipmentTypes.helmet.get())
                    || entry.equals(ModEquipmentTypes.chestplate.get())
                    || entry.equals(ModEquipmentTypes.leggings.get())
                    || entry.equals(ModEquipmentTypes.boots.get())) {
                cir.setReturnValue(false);
            }
        }
    }
}
