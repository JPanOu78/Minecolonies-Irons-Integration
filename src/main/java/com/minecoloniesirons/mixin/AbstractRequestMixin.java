package com.minecoloniesirons.mixin;

import com.minecolonies.api.colony.requestsystem.requestable.Tool;
import com.minecolonies.core.colony.requestsystem.requests.AbstractRequest;
import com.minecoloniesirons.colony.equipment.ModIronsEquipmentTypes;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.List;

@Mixin(value = AbstractRequest.class, remap = false)
public abstract class AbstractRequestMixin {

    /**
     * Ensures that Tool requests (such as Mage Robes, Firearms, Spell Focus) always have
     * valid display item stacks in the GUI, even if CompatibilityManager item cache is empty on client.
     */
    @Inject(method = "getDisplayStacks", at = @At("RETURN"), cancellable = true)
    private void onGetDisplayStacks(CallbackInfoReturnable<List<ItemStack>> cir) {
        List<ItemStack> list = cir.getReturnValue();
        if (list == null || list.isEmpty()) {
            AbstractRequest<?> self = (AbstractRequest<?>) (Object) this;
            Object req = self.getRequest();
            if (req instanceof Tool tool) {
                // 1. Fallback to tool.getResult() if present
                ItemStack result = tool.getResult();
                if (result != null && !result.isEmpty()) {
                    cir.setReturnValue(Collections.singletonList(result));
                    return;
                }

                // 2. Fallback to example stack based on equipment type
                if (tool.getEquipmentType() != null) {
                    ItemStack example = ModIronsEquipmentTypes.getExampleRequestStack(tool.getEquipmentType());
                    if (example != null && !example.isEmpty()) {
                        cir.setReturnValue(Collections.singletonList(example));
                    }
                }
            }
        }
    }
}
