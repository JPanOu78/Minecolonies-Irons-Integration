package com.minecoloniesirons.colony.ai;

import com.google.common.collect.ImmutableList;
import com.google.common.reflect.TypeToken;
import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.colony.requestsystem.request.IRequest;
import com.minecolonies.api.colony.requestsystem.requestable.Tool;
import com.minecolonies.api.entity.ai.JobStatus;
import com.minecolonies.api.entity.ai.statemachine.states.AIWorkerState;
import com.minecolonies.api.equipment.registry.EquipmentTypeEntry;
import com.minecolonies.api.research.IResearchEffectManager;
import com.minecolonies.api.util.BlockPosUtil;
import com.minecolonies.api.util.InventoryUtils;
import com.minecolonies.api.util.ItemStackUtils;
import com.minecolonies.core.colony.buildings.AbstractBuildingGuards;
import com.minecolonies.core.entity.ai.workers.guard.AbstractEntityAIGuard;
import com.minecolonies.core.entity.citizen.EntityCitizen;
import com.minecolonies.core.entity.pathfinding.navigation.MinecoloniesAdvancedPathNavigate;
import com.minecolonies.core.entity.pathfinding.pathjobs.PathJobWalkRandomEdge;
import com.minecolonies.api.entity.ai.workers.util.GuardGear;
import com.minecoloniesirons.colony.equipment.ModIronsEquipmentTypes;
import com.minecoloniesirons.colony.jobs.JobMage;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class EntityAIMage extends AbstractEntityAIGuard<JobMage, AbstractBuildingGuards> {

    private MageCombatAI combatAI;

    public EntityAIMage(JobMage job) {
        super(job);

        // Register required equipment type
        this.toolsNeeded.add(ModIronsEquipmentTypes.SPELL_FOCUS.get());

        // Clear standard vanilla armor from itemsNeeded and keep empty lists so AbstractEntityAIFight never creates vanilla requests
        this.itemsNeeded.clear();
        for (int lvl = 1; lvl <= 5; lvl++) {
            this.itemsNeeded.add(new ArrayList<>());
        }

        if (this.worker instanceof EntityCitizen entityCitizen) {
            this.combatAI = new MageCombatAI(entityCitizen, this.getStateAI(), this);
        }
    }

    /**
     * Determines maximum allowed equipment/armor tier (1 to 5) based on both the Guard Tower
     * building level and the colony's unlocked University research.
     */
    public int getMaxAllowedTier() {
        int buildingLevel = (this.building != null) ? Math.max(1, this.building.getBuildingLevel()) : 1;
        if (this.worker == null) return buildingLevel;
        IColony colony = this.worker.getCitizenColonyHandler().getColonyOrRegister();
        return ModIronsEquipmentTypes.getMageMaxTier(colony, buildingLevel);
    }

    @Override
    public boolean hasTool() {
        if (this.worker == null) return false;
        int maxTier = getMaxAllowedTier();
        return InventoryUtils.hasItemHandlerEquipmentWithLevel(
                this.worker.getInventoryCitizen(), ModIronsEquipmentTypes.SPELL_FOCUS.get(), 1, maxTier
        );
    }

    @Override
    public boolean checkForToolOrWeapon(final EquipmentTypeEntry tool) {
        return checkForToolOrWeapon(tool, 1);
    }

    @Override
    protected boolean checkForToolOrWeapon(final EquipmentTypeEntry tool, final int minLevel) {
        if (this.worker == null || this.building == null) return false;

        int maxTier = getMaxAllowedTier();
        int effectiveMin = Math.max(1, minLevel);

        // 1. Check if citizen already carries an allowed spell focus
        if (InventoryUtils.hasItemHandlerEquipmentWithLevel(this.worker.getInventoryCitizen(), tool, effectiveMin, maxTier)) {
            this.worker.getCitizenData().setJobStatus(JobStatus.WORKING);
            return false;
        }

        // 2. Try to retrieve a valid spell focus from building chest
        if (this.walkToBuilding()) {
            if (InventoryUtils.transferXOfFirstSlotInProviderWithIntoNextFreeSlotInItemHandler(
                    this.building, stack -> ItemStackUtils.hasEquipmentLevel(stack, tool, effectiveMin, maxTier), 1, this.worker.getInventoryCitizen())) {
                this.worker.getCitizenData().setJobStatus(JobStatus.WORKING);
                return false;
            }
        }

        // 3. Check if open requests already exist
        final var requests =
                this.building.getOpenRequestsOfTypeFiltered(this.worker.getCitizenData(), TypeToken.of(Tool.class),
                        r -> r.getRequest().getEquipmentType().equals(tool));
        final var completedRequests =
                this.building.getCompletedRequestsOfTypeFiltered(this.worker.getCitizenData(), TypeToken.of(Tool.class),
                        r -> r.getRequest().getEquipmentType().equals(tool));

        if (requests.isEmpty() && completedRequests.isEmpty()) {
            // Request equipment restricted strictly to allowed Guard Tower tier (maxTier) with clear example item
            final ItemStack exampleStack = ModIronsEquipmentTypes.getExampleRequestStack(tool);
            final Tool requestable = new Tool(tool, effectiveMin, maxTier, exampleStack);
            this.worker.getCitizenData().createRequest(requestable);
        }

        this.worker.getCitizenData().setJobStatus(JobStatus.STUCK);
        return true;
    }

    @Override
    protected void updateRenderMetaData() {
        String s = this.getState() == AIWorkerState.IDLE ? "" : "working";
        this.worker.setRenderMetadata(s);
        if (this.combatAI != null) {
            this.combatAI.equipMageGear();
        }
        checkAndCancelSatisfiedRobeRequests();
    }

    /**
     * Checks if the Mage already owns or is wearing magic robes for each armor slot.
     * If satisfied, immediately cancels any open armor requests for that slot,
     * ensuring requests disappear even if the guard is standing at their post.
     */
    public void checkAndCancelSatisfiedRobeRequests() {
        if (this.worker == null || this.building == null) return;
        var citizenData = this.worker.getCitizenData();
        if (citizenData == null) return;
        var colony = this.worker.getCitizenColonyHandler().getColonyOrRegister();
        if (colony == null || colony.getRequestManager() == null) return;

        var inv = this.worker.getInventoryCitizen();
        EquipmentSlot[] slots = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        EquipmentTypeEntry[] equipTypes = new EquipmentTypeEntry[]{
                ModIronsEquipmentTypes.MAGE_HELMET.get(),
                ModIronsEquipmentTypes.MAGE_CHESTPLATE.get(),
                ModIronsEquipmentTypes.MAGE_LEGGINGS.get(),
                ModIronsEquipmentTypes.MAGE_BOOTS.get()
        };

        boolean changed = false;
        for (int i = 0; i < slots.length; i++) {
            EquipmentSlot slot = slots[i];
            EquipmentTypeEntry tool = equipTypes[i];

            ItemStack equipped = (inv != null) ? inv.getArmorInSlot(slot) : ItemStack.EMPTY;
            if (equipped == null || equipped.isEmpty()) {
                equipped = this.worker.getItemBySlot(slot);
            }

            boolean hasRobe = (equipped != null && !equipped.isEmpty() && ModIronsEquipmentTypes.isRobeItemForSlot(equipped, slot));
            if (!hasRobe && inv != null) {
                for (int slotIdx = 0; slotIdx < inv.getSlots(); slotIdx++) {
                    ItemStack st = inv.getStackInSlot(slotIdx);
                    if (st != null && !st.isEmpty() && ModIronsEquipmentTypes.isRobeItemForSlot(st, slot)) {
                        hasRobe = true;
                        break;
                    }
                }
            }

            if (hasRobe) {
                this.cancelAsynchRequestForArmor(tool);
                try {
                    for (var r : this.building.getOpenRequests(citizenData.getId())) {
                        if (r == null) continue;
                        Object req = r.getRequest();
                        if (req instanceof Tool toolReq) {
                            EquipmentTypeEntry eq = toolReq.getEquipmentType();
                            if (ModIronsEquipmentTypes.isMatchingSlotEquipmentType(eq, slot)) {
                                colony.getRequestManager().updateRequestState(r.getId(), com.minecolonies.api.colony.requestsystem.request.RequestState.CANCELLED);
                                changed = true;
                            }
                        }
                    }
                } catch (Throwable ignored) {}
            }
        }
        if (changed) {
            this.building.markDirty();
        }
    }

    @Override
    protected void atBuildingActions() {
        super.atBuildingActions();

        if (this.worker != null && this.building != null && this.combatAI != null) {
            checkAndCancelSatisfiedRobeRequests();

            int maxTier = getMaxAllowedTier();
            var inv = this.worker.getInventoryCitizen();

            EquipmentSlot[] slots = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            EquipmentTypeEntry[] equipTypes = new EquipmentTypeEntry[]{
                    ModIronsEquipmentTypes.MAGE_HELMET.get(),
                    ModIronsEquipmentTypes.MAGE_CHESTPLATE.get(),
                    ModIronsEquipmentTypes.MAGE_LEGGINGS.get(),
                    ModIronsEquipmentTypes.MAGE_BOOTS.get()
            };

            for (int sIdx = 0; sIdx < slots.length; sIdx++) {
                EquipmentSlot slot = slots[sIdx];
                EquipmentTypeEntry tool = equipTypes[sIdx];

                ItemStack equipped = inv.getArmorInSlot(slot);
                if (equipped == null || equipped.isEmpty()) {
                    equipped = this.worker.getItemBySlot(slot);
                }

                // Check if citizen ALREADY owns or wears a valid magic robe for this slot
                boolean hasRobe = (equipped != null && !equipped.isEmpty() && ModIronsEquipmentTypes.isRobeItemForSlot(equipped, slot));
                if (!hasRobe) {
                    for (int i = 0; i < inv.getSlots(); i++) {
                        ItemStack stack = inv.getStackInSlot(i);
                        if (stack != null && !stack.isEmpty() && ModIronsEquipmentTypes.isRobeItemForSlot(stack, slot)) {
                            hasRobe = true;
                            break;
                        }
                    }
                }

                // If citizen ALREADY has or is wearing a robe for this slot, skip requesting
                if (hasRobe) {
                    continue;
                }

                // 1. Try to pull a valid Magic Robe from building chest
                boolean pulled = InventoryUtils.transferXOfFirstSlotInProviderWithIntoNextFreeSlotInItemHandler(
                        this.building,
                        stack -> ModIronsEquipmentTypes.isRobeItemForSlot(stack, slot)
                                && this.combatAI.getArmorScore(stack, slot, maxTier) > 0,
                        1,
                        inv
                );

                if (pulled) {
                    checkAndCancelSatisfiedRobeRequests();
                    continue;
                }

                // 2. If the Mage does not own ANY magic robe for this slot and none was in the chest:
                // Request a Magic Robe for this slot with clear Iron's Spells example item!
                final var requests = this.building.getOpenRequestsOfTypeFiltered(
                        this.worker.getCitizenData(), TypeToken.of(Tool.class),
                        r -> r.getRequest().getEquipmentType().equals(tool));
                final var completedRequests = this.building.getCompletedRequestsOfTypeFiltered(
                        this.worker.getCitizenData(), TypeToken.of(Tool.class),
                        r -> r.getRequest().getEquipmentType().equals(tool));

                if (requests.isEmpty() && completedRequests.isEmpty()) {
                    ItemStack exampleStack = ModIronsEquipmentTypes.getExampleRequestStack(tool);
                    final Tool requestable = new Tool(tool, 1, maxTier, exampleStack);
                    this.worker.getCitizenData().createRequest(requestable);
                }
            }
        }

        if (this.combatAI != null) {
            this.combatAI.equipMageGear();
        }
    }

    @Override
    public void equipInventoryArmor() {
        super.equipInventoryArmor();
        if (this.combatAI != null) {
            this.combatAI.equipMageRobes();
        }
        checkAndCancelSatisfiedRobeRequests();
    }

    @Override
    public void cleanVisibleSlots() {
        super.cleanVisibleSlots();
        if (this.combatAI != null) {
            this.combatAI.equipMageGear();
        }
        checkAndCancelSatisfiedRobeRequests();
    }

    @Override
    public void guardMovement() {
        if (this.worker == null) return;
        checkAndCancelSatisfiedRobeRequests();

        // Ensure staff is held in main hand and spellbook in off hand
        if (this.combatAI != null) {
            this.combatAI.equipMageGear();
        }

        RandomSource random = this.worker.getRandom();

        if (random.nextInt(30) < 1) {
            BlockPos guardPos = this.buildingGuards.getGuardPos(this.worker);
            this.walkToUnSafePos(guardPos, 5);
            return;
        }

        if (!this.worker.getNavigation().isDone()) {
            return;
        }

        BlockPos guardPos = this.buildingGuards.getGuardPos(this.worker);
        if (BlockPosUtil.dist(guardPos, this.worker.blockPosition()) > 10.0D) {
            this.walkToSafePos(guardPos);
        } else {
            // Patrol along edges/ledges of the guard tower rather than freezing in one spot
            ((MinecoloniesAdvancedPathNavigate) this.worker.getNavigation()).setPathJob(
                    new PathJobWalkRandomEdge(this.world, guardPos, 10, this.worker),
                    null, 1.0D, true
            );
        }
    }
}
