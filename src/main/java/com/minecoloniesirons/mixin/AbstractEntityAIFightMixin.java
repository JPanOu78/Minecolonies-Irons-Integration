package com.minecoloniesirons.mixin;

import com.google.common.reflect.TypeToken;
import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.buildings.IBuilding;
import com.minecolonies.api.colony.requestsystem.request.RequestState;
import com.minecolonies.api.colony.requestsystem.requestable.Tool;
import com.minecolonies.api.entity.ai.statemachine.states.IAIState;
import com.minecolonies.api.equipment.ModEquipmentTypes;
import com.minecolonies.api.equipment.registry.EquipmentTypeEntry;
import com.minecolonies.api.inventory.InventoryCitizen;
import com.minecolonies.api.util.InventoryUtils;
import com.minecolonies.api.util.ItemStackUtils;
import com.minecolonies.core.colony.buildings.AbstractBuildingGuards;
import com.minecolonies.core.colony.jobs.AbstractJobGuard;
import com.minecolonies.core.entity.ai.workers.AbstractEntityAIInteract;
import com.minecolonies.core.entity.ai.workers.guard.AbstractEntityAIFight;
import com.minecoloniesirons.colony.equipment.ModIronsEquipmentTypes;
import com.minecoloniesirons.colony.jobs.JobMage;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractEntityAIFight.class, remap = false)
public abstract class AbstractEntityAIFightMixin<J extends AbstractJobGuard<J>, B extends AbstractBuildingGuards> extends AbstractEntityAIInteract<J, B> {

    public AbstractEntityAIFightMixin(J job) {
        super(job);
    }

    @Unique
    private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };

    /**
     * When cleanVisibleSlots() is called, do NOT leave the citizen naked.
     * Re-apply the citizen's currently equipped armor from InventoryCitizen to the visible slots.
     */
    @Inject(method = "cleanVisibleSlots()V", at = @At("TAIL"))
    private void onCleanVisibleSlotsTail(CallbackInfo ci) {
        minecolonies_irons$syncVisibleArmorSlots();
    }

    /**
     * Ensure that whenever equipInventoryArmor() finishes, non-Mage guards equip any valid
     * matching-tier non-magic armor in their inventory (and unequip any magic armor),
     * and all guards immediately sync their visible armor slots.
     */
    @Inject(method = "equipInventoryArmor()V", at = @At("TAIL"))
    private void onEquipInventoryArmorTail(CallbackInfo ci) {
        if (!minecolonies_irons$isMage()) {
            minecolonies_irons$equipBestNonMagicArmor();
        }
        minecolonies_irons$syncVisibleArmorSlots();
    }

    /**
     * When a guard is at their building, ensure non-Mage guards pull matching-tier non-magic
     * armor from the building chest if they need an upgrade, equip it, and sync visible slots.
     */
    @Inject(method = "atBuildingActions()V", at = @At("TAIL"))
    private void onAtBuildingActionsTail(CallbackInfo ci) {
        if (!minecolonies_irons$isMage()) {
            minecolonies_irons$pullNonMagicArmorFromBuilding();
            minecolonies_irons$equipBestNonMagicArmor();
        } else {
            minecolonies_irons$cleanupMageVanillaRequests();
        }
        minecolonies_irons$syncVisibleArmorSlots();
    }

    /**
     * During prepare(), ensure guards immediately equip any valid armor in their inventory
     * and keep their visible armor slots synchronized.
     */
    @Inject(method = "prepare()Lcom/minecolonies/api/entity/ai/statemachine/states/IAIState;", at = @At("HEAD"))
    private void onPrepareHead(CallbackInfoReturnable<IAIState> cir) {
        if (!minecolonies_irons$isMage()) {
            minecolonies_irons$equipBestNonMagicArmor();
        } else {
            minecolonies_irons$cleanupMageVanillaRequests();
        }
        minecolonies_irons$syncVisibleArmorSlots();
    }

    @Unique
    private boolean minecolonies_irons$isMage() {
        return this.worker != null
                && this.worker.getCitizenJobHandler() != null
                && this.worker.getCitizenJobHandler().getColonyJob() instanceof JobMage;
    }

    /**
     * Automatically cancels any active or pending open requests created for non-magic vanilla armor
     * (helmet, chestplate, leggings, boots, shield) by a Mage citizen, purging them from the colony.
     */
    @Unique
    private void minecolonies_irons$cleanupMageVanillaRequests() {
        if (this.worker == null || this.worker.getCitizenData() == null) {
            return;
        }
        IBuilding workBuilding = this.worker.getCitizenData().getWorkBuilding();
        if (workBuilding == null) {
            return;
        }
        IColony colony = this.worker.getCitizenColonyHandler().getColonyOrRegister();
        if (colony == null || colony.getRequestManager() == null) {
            return;
        }
        try {
            boolean changed = false;
            var openRequests = workBuilding.getOpenRequests(this.worker.getCitizenData().getId());
            for (var req : openRequests) {
                if (req == null) continue;
                Object rObj = req.getRequest();
                if (rObj instanceof Tool toolReq) {
                    EquipmentTypeEntry eq = toolReq.getEquipmentType();
                    if (eq == null) continue;
                    EquipmentSlot slot = switch (eq.getRegistryName() != null ? eq.getRegistryName().getPath() : "") {
                        case "mage_helmet", "helmet" -> EquipmentSlot.HEAD;
                        case "mage_chestplate", "chestplate" -> EquipmentSlot.CHEST;
                        case "mage_leggings", "leggings" -> EquipmentSlot.LEGS;
                        case "mage_boots", "boots" -> EquipmentSlot.FEET;
                        default -> null;
                    };
                    if (slot != null && minecolonies_irons$hasRobeForSlot(slot)) {
                        colony.getRequestManager().updateRequestState(req.getId(), RequestState.CANCELLED);
                        changed = true;
                    } else if (eq.equals(ModEquipmentTypes.shield.get())) {
                        colony.getRequestManager().updateRequestState(req.getId(), RequestState.CANCELLED);
                        changed = true;
                    }
                }
            }
            if (changed) {
                workBuilding.markDirty();
            }
        } catch (Throwable ignored) {
        }
    }

    @Unique
    private boolean minecolonies_irons$hasRobeForSlot(EquipmentSlot slot) {
        if (this.worker == null) return false;
        var inv = this.worker.getInventoryCitizen();
        if (inv != null) {
            ItemStack equipped = inv.getArmorInSlot(slot);
            if (equipped != null && !equipped.isEmpty() && ModIronsEquipmentTypes.isRobeItemForSlot(equipped, slot)) {
                return true;
            }
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack stack = inv.getStackInSlot(i);
                if (stack != null && !stack.isEmpty() && ModIronsEquipmentTypes.isRobeItemForSlot(stack, slot)) {
                    return true;
                }
            }
        }
        ItemStack item = this.worker.getItemBySlot(slot);
        return item != null && !item.isEmpty() && ModIronsEquipmentTypes.isRobeItemForSlot(item, slot);
    }

    @Unique
    private int minecolonies_irons$getMaxAllowedArmorTier() {
        if (this.worker != null && this.worker.getCitizenData() != null) {
            IBuilding workBuilding = this.worker.getCitizenData().getWorkBuilding();
            if (workBuilding != null) {
                return Math.max(1, workBuilding.getBuildingLevel());
            }
        }
        return 1;
    }

    @Unique
    private int minecolonies_irons$getNonMagicArmorScore(ItemStack stack, EquipmentSlot slot, int maxAllowedTier) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        if (ModIronsEquipmentTypes.isMagicArmor(stack)) {
            return 0;
        }
        if (!(stack.getItem() instanceof ArmorItem armorItem) || armorItem.getEquipmentSlot() != slot) {
            return 0;
        }
        int baseTier = ItemStackUtils.getArmorLevel(stack);
        if (baseTier > maxAllowedTier) {
            return 0;
        }
        int defense = armorItem.getDefense();
        int enchBonus = stack.isEnchanted() ? 5 : 0;
        return Math.max(1, (baseTier * 100) + (defense * 10) + enchBonus);
    }

    @Unique
    private void minecolonies_irons$pullNonMagicArmorFromBuilding() {
        if (this.worker == null || this.worker.getInventoryCitizen() == null || this.worker.getCitizenData() == null) {
            return;
        }
        IBuilding workBuilding = this.worker.getCitizenData().getWorkBuilding();
        if (workBuilding == null) {
            return;
        }
        InventoryCitizen inv = this.worker.getInventoryCitizen();
        int maxTier = minecolonies_irons$getMaxAllowedArmorTier();

        for (EquipmentSlot slot : ARMOR_SLOTS) {
            int bestOwnedScore = minecolonies_irons$getNonMagicArmorScore(inv.getArmorInSlot(slot), slot, maxTier);
            for (int i = 0; i < inv.getSlots(); i++) {
                int s = minecolonies_irons$getNonMagicArmorScore(inv.getStackInSlot(i), slot, maxTier);
                if (s > bestOwnedScore) {
                    bestOwnedScore = s;
                }
            }
            final int threshold = bestOwnedScore;
            InventoryUtils.transferXOfFirstSlotInProviderWithIntoNextFreeSlotInItemHandler(
                    workBuilding,
                    stack -> minecolonies_irons$getNonMagicArmorScore(stack, slot, maxTier) > threshold,
                    1,
                    inv
            );
        }
    }

    @Unique
    private void minecolonies_irons$equipBestNonMagicArmor() {
        if (this.worker == null || this.worker.getInventoryCitizen() == null) {
            return;
        }
        InventoryCitizen inv = this.worker.getInventoryCitizen();
        int maxTier = minecolonies_irons$getMaxAllowedArmorTier();

        for (EquipmentSlot slot : ARMOR_SLOTS) {
            ItemStack equipped = inv.getArmorInSlot(slot);
            if (equipped != null && !equipped.isEmpty() && ModIronsEquipmentTypes.isMagicArmor(equipped)) {
                inv.moveArmorToInventory(slot);
                equipped = inv.getArmorInSlot(slot);
            }

            int currentScore = minecolonies_irons$getNonMagicArmorScore(equipped, slot, maxTier);
            int bestSlot = -1;
            int bestScore = currentScore;

            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack candidate = inv.getStackInSlot(i);
                if (candidate.isEmpty()) continue;
                int score = minecolonies_irons$getNonMagicArmorScore(candidate, slot, maxTier);
                if (score > bestScore) {
                    bestScore = score;
                    bestSlot = i;
                }
            }

            if (bestSlot != -1) {
                inv.transferArmorToSlot(slot, bestSlot);
            }
        }
    }

    @Unique
    private void minecolonies_irons$syncVisibleArmorSlots() {
        if (this.worker != null && this.worker.getInventoryCitizen() != null) {
            InventoryCitizen inv = this.worker.getInventoryCitizen();
            for (EquipmentSlot slot : ARMOR_SLOTS) {
                ItemStack equipped = inv.getArmorInSlot(slot);
                if (equipped != null && !equipped.isEmpty()) {
                    this.worker.setItemSlot(slot, equipped);
                } else {
                    this.worker.setItemSlot(slot, ItemStack.EMPTY);
                }
            }
        }
    }
}
