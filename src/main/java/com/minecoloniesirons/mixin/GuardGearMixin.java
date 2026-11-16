package com.minecoloniesirons.mixin;

import com.minecolonies.api.entity.ai.workers.util.GuardGear;
import com.minecoloniesirons.colony.equipment.ModIronsEquipmentTypes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = GuardGear.class, remap = false)
public class GuardGearMixin {

    /**
     * 1. Prevents normal guards (Knights, Archers, Gunners, generic guards) from testing positive
     *    for Magic Robes / Iron's Spells mana armor, reserving magic gear exclusively for Mages.
     * 2. Fixes MineColonies' armor level check so enchanted armor of a matching tier is not
     *    rejected due to enchantment level inflation, and allows lower-tier fallback armor.
     */
    @Inject(method = "test(Lnet/minecraft/world/item/ItemStack;)Z", at = @At("HEAD"), cancellable = true)
    private void onTest(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        GuardGear self = (GuardGear) (Object) this;

        // If this GuardGear is specifically for Mage robes, test strictly for magic armor / robes:
        if (ModIronsEquipmentTypes.isMageRobeEquipmentType(self.getItemNeeded())) {
            if (self.getItemNeeded().checkIsEquipment(stack)) {
                int level = self.getItemNeeded().getMiningLevel(stack);
                cir.setReturnValue(level <= self.getMaxArmorLevel());
                return;
            }
            cir.setReturnValue(false);
            return;
        }

        // For non-Mage guards: strictly exclude magic armor
        if (ModIronsEquipmentTypes.isMagicArmor(stack)) {
            cir.setReturnValue(false);
            return;
        }
        if (stack.getItem() instanceof ArmorItem armorItem) {
            if (self.getType() == armorItem.getEquipmentSlot()
                    && self.getItemNeeded() != null
                    && self.getItemNeeded().checkIsEquipment(stack)) {
                int baseArmorLevel = self.getItemNeeded().getMiningLevel(stack);
                cir.setReturnValue(baseArmorLevel <= self.getMaxArmorLevel());
            }
        }
    }
}
