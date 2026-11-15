package com.minecoloniesirons.colony.ai;

import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.entity.ai.statemachine.tickratestatemachine.ITickRateStateMachine;
import com.minecolonies.api.entity.citizen.Skill;
import com.minecolonies.api.equipment.registry.EquipmentTypeEntry;
import com.minecolonies.api.research.IResearchEffectManager;
import com.minecolonies.api.util.ItemStackUtils;
import com.minecolonies.core.entity.ai.workers.guard.AbstractEntityAIGuard;
import com.minecolonies.core.entity.ai.workers.guard.RangeCombatAI;
import com.minecolonies.core.entity.citizen.EntityCitizen;
import com.minecolonies.core.util.citizenutils.CitizenItemUtils;
import com.minecoloniesirons.colony.equipment.MageRobeSchool;
import com.minecoloniesirons.colony.equipment.ModIronsEquipmentTypes;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import io.redspace.ironsspellbooks.api.spells.SpellSlot;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import com.minecolonies.core.entity.pathfinding.PathingOptions;
import com.minecolonies.core.entity.pathfinding.navigation.MinecoloniesAdvancedPathNavigate;
import com.minecolonies.core.entity.pathfinding.pathjobs.PathJobMoveAwayFromLocation;
import com.minecolonies.core.entity.pathfinding.pathresults.PathResult;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Mage Combat AI: Maintains tactical ranged distance (8-16 blocks),
 * equips and visibly holds Iron's Spells gear (Staff in Main Hand, Spellbook in Offhand),
 * equips Iron's Spells Robes at Research Tier 2+ with school-specific buffs,
 * maintains individual Citizen Mana and Mana Regen using Iron's Spells AttributeRegistry,
 * strictly casts spells inscribed in the equipped Spell Book (defaulting to Magic Missile LV1 if empty),
 * and executes spells natively using Iron's Spells system with real projectile entities and effects.
 */
public class MageCombatAI extends RangeCombatAI {

    public static final ResourceLocation EFFECT_MAGE = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/mage");
    public static final ResourceLocation EFFECT_MAGE_ARMORY_2 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/mage_armory_2");
    public static final ResourceLocation EFFECT_MAGE_ARMORY_3 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/mage_armory_3");
    public static final ResourceLocation EFFECT_MAGE_ARMORY_4 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/mage_armory_4");
    public static final ResourceLocation EFFECT_MAGE_ARMORY_5 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/mage_armory_5");
    public static final ResourceLocation EFFECT_MAGE_DAMAGE_1 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/mage_damage_1");
    public static final ResourceLocation EFFECT_MAGE_DAMAGE_2 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/mage_damage_2");
    public static final ResourceLocation EFFECT_MAGE_DAMAGE_3 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/mage_damage_3");
    public static final ResourceLocation EFFECT_MAGE_DAMAGE_4 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/mage_damage_4");
    public static final ResourceLocation MAGE_FOCUS_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath("minecolonies_irons", "mage_focus_damage_bonus");

    // 5 Tiers of Innate Spells (unlocked by colony research, castable without scrolls)
    public static final List<Supplier<AbstractSpell>> TIER_1_SPELLS = List.of(
            SpellRegistry.MAGIC_MISSILE_SPELL,
            SpellRegistry.FIREBOLT_SPELL,
            SpellRegistry.ICICLE_SPELL,
            SpellRegistry.FIRECRACKER_SPELL,
            SpellRegistry.VOLT_STRIKE_SPELL
    );

    public static final List<Supplier<AbstractSpell>> TIER_2_SPELLS = List.of(
            SpellRegistry.RAY_OF_FROST_SPELL,
            SpellRegistry.GUIDING_BOLT_SPELL,
            SpellRegistry.ICE_SPIKES_SPELL,
            SpellRegistry.BALL_LIGHTNING_SPELL,
            SpellRegistry.HEAL_SPELL,
            SpellRegistry.OAKSKIN_SPELL
    );

    public static final List<Supplier<AbstractSpell>> TIER_3_SPELLS = List.of(
            SpellRegistry.BLOOD_NEEDLES_SPELL,
            SpellRegistry.ICE_TOMB_SPELL,
            SpellRegistry.FLAMING_BARRAGE_SPELL,
            SpellRegistry.ECHOING_STRIKES_SPELL,
            SpellRegistry.GLUTTONY_SPELL,
            SpellRegistry.TOUCH_DIG
    );

    public static final List<Supplier<AbstractSpell>> TIER_4_SPELLS = List.of(
            SpellRegistry.CHAIN_LIGHTNING_SPELL,
            SpellRegistry.LOB_CREEPER_SPELL,
            SpellRegistry.BLOOD_SLASH_SPELL,
            SpellRegistry.WITHER_SKULL_SPELL,
            SpellRegistry.SPIDER_ASPECT_SPELL
    );

    public static final List<Supplier<AbstractSpell>> TIER_5_SPELLS = List.of(
            SpellRegistry.SUNBEAM_SPELL,
            SpellRegistry.FROSTBITE_SPELL,
            SpellRegistry.LIGHTNING_BOLT_SPELL,
            SpellRegistry.ELDRITCH_BLAST_SPELL,
            SpellRegistry.ABYSSAL_SHROUD_SPELL
    );

    private int spellCycleIndex = 0;
    private long lastTickTime = 0;

    public MageCombatAI(EntityCitizen citizen, ITickRateStateMachine stateMachine, AbstractEntityAIGuard parentAI) {
        super(citizen, stateMachine, parentAI);
    }

    @Override
    public EquipmentTypeEntry getWeaponType() {
        return ModIronsEquipmentTypes.SPELL_FOCUS.get();
    }

    /**
     * Finds the equipped Spell Book in offhand or mainhand.
     */
    public ItemStack getEquippedSpellBook() {
        if (this.user == null) return ItemStack.EMPTY;
        ItemStack off = this.user.getOffhandItem();
        if (ModIronsEquipmentTypes.isSpellBook(off)) {
            return off;
        }
        ItemStack main = this.user.getMainHandItem();
        if (ModIronsEquipmentTypes.isSpellBook(main)) {
            return main;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canAttack() {
        if (this.user == null || !this.user.isAlive()) {
            return false;
        }

        // Auto-equip staff and spellbook according to unlocked research tier
        equipMageGear();

        // Mage must hold a Spell Book to cast spells
        ItemStack spellBook = getEquippedSpellBook();
        if (spellBook.isEmpty()) {
            return false;
        }

        // Check if citizen has enough mana for at least baseline casting
        updateMana(10);
        updateSpellPowerModifier();
        MagicData magicData = MagicData.getPlayerMagicData(this.user);
        return magicData.getMana() >= 8.0F;
    }

    /**
     * Updates and regenerates the citizen's individual Mana pool using Iron's Spells attributes.
     * Items, staves, robes, curios, and potion effects naturally modify MAX_MANA and MANA_REGEN.
     * Citizen's Skill.Mana scales Max Mana (+10 per level), and Skill.Focus scales Mana Regen (+5% per level).
     */
    public void updateMana(int elapsedTicks) {
        if (this.user == null) return;
        MagicData magicData = MagicData.getPlayerMagicData(this.user);
        float baseMax = (float) this.user.getAttributeValue(AttributeRegistry.MAX_MANA);
        float baseRegen = (float) this.user.getAttributeValue(AttributeRegistry.MANA_REGEN);

        int manaSkill = 1;
        int focusSkill = 1;
        if (this.user.getCitizenData() != null && this.user.getCitizenData().getCitizenSkillHandler() != null) {
            manaSkill = Math.max(1, this.user.getCitizenData().getCitizenSkillHandler().getLevel(Skill.Mana));
            focusSkill = Math.max(1, this.user.getCitizenData().getCitizenSkillHandler().getLevel(Skill.Focus));
        }

        float maxMana = (baseMax <= 0.0F ? 100.0F : baseMax) + ((manaSkill - 1) * 10.0F);
        float regen = (baseRegen <= 0.0F ? 1.0F : baseRegen) + ((focusSkill - 1) * 0.05F);

        if (magicData.getMana() <= 0.0F) {
            magicData.setMana(maxMana);
        } else {
            // Mana regen formula: maxMana * regen * 0.01 per minute (1200 ticks), scaled by elapsed ticks
            float regenAmount = (maxMana * regen * 0.01F) * ((float) elapsedTicks / 20.0F);
            float newMana = Math.min(maxMana, magicData.getMana() + regenAmount);
            magicData.setMana(newMana);
        }

        // Tick active spell cooldowns
        if (magicData.getPlayerCooldowns() != null) {
            magicData.getPlayerCooldowns().tick(elapsedTicks);
        }
    }

    /**
     * Equips Staff in Main Hand and Spellbook in Offhand at all times.
     * If citizen only carries a Spellbook, it is held in Main Hand forward.
     * Dynamically updates held slots and item slots so they are immediately visible.
     */
    public void equipMageGear() {
        if (this.user == null) return;

        // Equip robes if research tier >= 2
        equipMageRobes();

        int maxAllowedTier = getMaxAllowedTier();
        var inv = this.user.getInventoryCitizen();

        int bestStaffSlot = -1;
        int bestStaffTier = 0;
        int bestBookSlot = -1;
        int bestBookTier = 0;

        for (int i = 0; i < inv.getSlots(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack.isEmpty() || !ModIronsEquipmentTypes.isSpellItem(stack)) continue;

            int itemTier = ModIronsEquipmentTypes.getSpellItemLevel(stack);
            if (itemTier > maxAllowedTier) continue;

            if (ModIronsEquipmentTypes.isStaff(stack) && itemTier > bestStaffTier) {
                bestStaffTier = itemTier;
                bestStaffSlot = i;
            }

            if (ModIronsEquipmentTypes.isSpellBook(stack) && itemTier > bestBookTier) {
                bestBookTier = itemTier;
                bestBookSlot = i;
            }
        }

        ItemStack currentMain = this.user.getMainHandItem();
        ItemStack currentOff = this.user.getOffhandItem();

        // Case 1: Both staff and spellbook available -> Staff in Main Hand, Book in Offhand
        if (bestStaffSlot != -1 && bestBookSlot != -1) {
            ItemStack staffStack = inv.getStackInSlot(bestStaffSlot);
            ItemStack bookStack = inv.getStackInSlot(bestBookSlot);

            if (currentMain != staffStack && !ItemStack.isSameItemSameComponents(currentMain, staffStack)) {
                CitizenItemUtils.setHeldItem(this.user, InteractionHand.MAIN_HAND, bestStaffSlot);
                this.user.setItemSlot(EquipmentSlot.MAINHAND, staffStack);
            }
            if (currentOff != bookStack && !ItemStack.isSameItemSameComponents(currentOff, bookStack)) {
                CitizenItemUtils.setHeldItem(this.user, InteractionHand.OFF_HAND, bestBookSlot);
                this.user.setItemSlot(EquipmentSlot.OFFHAND, bookStack);
            }
        }
        // Case 2: Only spellbook available -> Spellbook in Main Hand forward
        else if (bestBookSlot != -1) {
            ItemStack bookStack = inv.getStackInSlot(bestBookSlot);
            if (currentMain != bookStack && !ItemStack.isSameItemSameComponents(currentMain, bookStack)) {
                CitizenItemUtils.setHeldItem(this.user, InteractionHand.MAIN_HAND, bestBookSlot);
                this.user.setItemSlot(EquipmentSlot.MAINHAND, bookStack);
            }
        }
        // Case 3: Only staff available -> Staff in Main Hand
        else if (bestStaffSlot != -1) {
            ItemStack staffStack = inv.getStackInSlot(bestStaffSlot);
            if (currentMain != staffStack && !ItemStack.isSameItemSameComponents(currentMain, staffStack)) {
                CitizenItemUtils.setHeldItem(this.user, InteractionHand.MAIN_HAND, bestStaffSlot);
                this.user.setItemSlot(EquipmentSlot.MAINHAND, staffStack);
            }
        }
    }

    /**
     * Equips magic robes (Wizard robes / spell power robes) or standard armor from citizen inventory.
     * Mages strictly prioritize Magic Robes that give Mana / Spell Power over standard armor.
     * If no robes are available, they equip standard armor matching their tier so they are never unarmored.
     * Uses transferArmorToSlot so items properly move from inventory to armor slots and appear in GUI.
     */
    public void equipMageRobes() {
        if (this.user == null) return;
        int maxTier = getMaxAllowedTier();

        var inv = this.user.getInventoryCitizen();
        EquipmentSlot[] armorSlots = new EquipmentSlot[]{
                EquipmentSlot.HEAD,
                EquipmentSlot.CHEST,
                EquipmentSlot.LEGS,
                EquipmentSlot.FEET
        };

        for (EquipmentSlot slot : armorSlots) {
            ItemStack current = inv.getArmorInSlot(slot);
            if (current == null || current.isEmpty()) {
                current = this.user.getItemBySlot(slot);
            }

            int currentScore = getArmorScore(current, slot, maxTier);
            int bestSlot = -1;
            int bestScore = currentScore;

            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack candidate = inv.getStackInSlot(i);
                if (candidate.isEmpty()) continue;

                int score = getArmorScore(candidate, slot, maxTier);
                if (score > bestScore) {
                    bestScore = score;
                    bestSlot = i;
                }
            }

            if (bestSlot != -1) {
                inv.transferArmorToSlot(slot, bestSlot);
                ItemStack newlyEquipped = inv.getArmorInSlot(slot);
                this.user.setItemSlot(slot, newlyEquipped);
            }
        }
    }

    /**
     * Calculates an armor priority score:
     * - Magic Robes / Mana Armor: 1000 + (tier * 100) + mana/spell bonus (always prioritized over vanilla/metal armor)
     * - Standard Armor: tier * 10 + defense (fallback when no magic robe is owned)
     */
    public int getArmorScore(ItemStack stack, EquipmentSlot slot, int maxAllowedTier) {
        if (stack == null || stack.isEmpty()) return 0;

        // Check if item fits the target slot
        if (stack.getItem() instanceof ArmorItem armorItem) {
            if (armorItem.getEquipmentSlot() != slot) return 0;
        } else if (!ModIronsEquipmentTypes.isRobeItemForSlot(stack, slot)) {
            return 0;
        }

        // Priority 1: Magic Robes / Mana armor (Score: 1000+)
        if (ModIronsEquipmentTypes.isRobeItemForSlot(stack, slot)) {
            int robeTier = ModIronsEquipmentTypes.getRobeTier(stack);
            int manaBonus = ModIronsEquipmentTypes.getManaAndSpellScoreBonus(stack);
            if (robeTier <= Math.max(2, maxAllowedTier)) {
                return 1000 + (robeTier * 100) + manaBonus;
            }
            return 0;
        }

        // Priority 2: Standard Armor (Leather, Gold, Chain, Iron, Diamond, Netherite)
        int armorLevel = ItemStackUtils.getArmorLevel(stack);
        if (armorLevel <= maxAllowedTier) {
            int defense = (stack.getItem() instanceof ArmorItem a) ? a.getDefense() : 0;
            return Math.max(1, (armorLevel * 10) + defense);
        }
        return 0;
    }

    public MageRobeSchool getActiveRobeSchool() {
        if (this.user == null || getMaxAllowedTier() < 2) return MageRobeSchool.NONE;

        ItemStack chest = this.user.getItemBySlot(EquipmentSlot.CHEST);
        if (!chest.isEmpty() && ModIronsEquipmentTypes.isRobeItem(chest)) {
            return ModIronsEquipmentTypes.getRobeSchool(chest);
        }
        ItemStack head = this.user.getItemBySlot(EquipmentSlot.HEAD);
        if (!head.isEmpty() && ModIronsEquipmentTypes.isRobeItem(head)) {
            return ModIronsEquipmentTypes.getRobeSchool(head);
        }
        ItemStack legs = this.user.getItemBySlot(EquipmentSlot.LEGS);
        if (!legs.isEmpty() && ModIronsEquipmentTypes.isRobeItem(legs)) {
            return ModIronsEquipmentTypes.getRobeSchool(legs);
        }
        ItemStack feet = this.user.getItemBySlot(EquipmentSlot.FEET);
        if (!feet.isEmpty() && ModIronsEquipmentTypes.isRobeItem(feet)) {
            return ModIronsEquipmentTypes.getRobeSchool(feet);
        }
        return MageRobeSchool.NONE;
    }

    public int getRobePieceCount(MageRobeSchool school) {
        if (this.user == null || school == MageRobeSchool.NONE) return 0;
        int count = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = this.user.getItemBySlot(slot);
            if (!stack.isEmpty() && ModIronsEquipmentTypes.getRobeSchool(stack) == school) {
                count++;
            }
        }
        return count;
    }

    public int getMaxAllowedTier() {
        if (this.user == null) return 1;
        int buildingLevel = 1;
        if (this.user.getCitizenData() != null && this.user.getCitizenData().getWorkBuilding() != null) {
            buildingLevel = Math.max(1, this.user.getCitizenData().getWorkBuilding().getBuildingLevel());
        }
        IColony colony = this.user.getCitizenColonyHandler().getColonyOrRegister();
        if (colony == null) return buildingLevel;

        int researchTier = 1;
        IResearchEffectManager rem = colony.getResearchManager().getResearchEffects();
        if (rem.getEffectStrength(EFFECT_MAGE_ARMORY_5) > 0) researchTier = 5;
        else if (rem.getEffectStrength(EFFECT_MAGE_ARMORY_4) > 0) researchTier = 4;
        else if (rem.getEffectStrength(EFFECT_MAGE_ARMORY_3) > 0) researchTier = 3;
        else if (rem.getEffectStrength(EFFECT_MAGE_ARMORY_2) > 0) researchTier = 2;

        return Math.max(buildingLevel, researchTier);
    }

    public int getUnlockedSpellTier() {
        return getMaxAllowedTier();
    }

    public List<AbstractSpell> getInnateSpellsForTier(int tier) {
        List<AbstractSpell> list = new ArrayList<>();
        addSpells(list, TIER_1_SPELLS);
        if (tier >= 2) addSpells(list, TIER_2_SPELLS);
        if (tier >= 3) addSpells(list, TIER_3_SPELLS);
        if (tier >= 4) addSpells(list, TIER_4_SPELLS);
        if (tier >= 5) addSpells(list, TIER_5_SPELLS);
        return list;
    }

    private static void addSpells(List<AbstractSpell> list, List<Supplier<AbstractSpell>> suppliers) {
        for (Supplier<AbstractSpell> s : suppliers) {
            if (s != null && s.get() != null) {
                list.add(s.get());
            }
        }
    }

    public float getResearchSpellPowerBonus() {
        if (this.user == null) return 0.0F;
        IColony colony = this.user.getCitizenColonyHandler().getColonyOrRegister();
        if (colony == null) return 0.0F;

        IResearchEffectManager rem = colony.getResearchManager().getResearchEffects();
        float bonus = 0.0F;
        if (rem.getEffectStrength(EFFECT_MAGE_DAMAGE_1) > 0) bonus += 0.10F;
        if (rem.getEffectStrength(EFFECT_MAGE_DAMAGE_2) > 0) bonus += 0.10F;
        if (rem.getEffectStrength(EFFECT_MAGE_DAMAGE_3) > 0) bonus += 0.10F;
        if (rem.getEffectStrength(EFFECT_MAGE_DAMAGE_4) > 0) bonus += 0.10F;
        return bonus;
    }

    public void updateSpellPowerModifier() {
        if (this.user == null) return;
        var attr = this.user.getAttribute(AttributeRegistry.SPELL_POWER);
        if (attr == null) return;

        float bonus = getResearchSpellPowerBonus();
        attr.removeModifier(MAGE_FOCUS_MODIFIER_ID);
        if (bonus > 0.0F) {
            attr.addPermanentModifier(new AttributeModifier(
                    MAGE_FOCUS_MODIFIER_ID,
                    bonus,
                    AttributeModifier.Operation.ADD_MULTIPLIED_BASE
            ));
        }
    }

    @Override
    protected double getAttackDistance() {
        return 18.0D;
    }

    @Override
    protected PathResult moveInAttackPosition(LivingEntity target) {
        if (this.user == null || target == null || !target.isAlive()) {
            return null;
        }

        double distSq = this.user.distanceToSqr(target);
        boolean hasLos = this.user.getSensing().hasLineOfSight(target);

        // 1. KITING: If enemy gets dangerously close (< 8 blocks, distSq < 64.0),
        // Mage immediately kites backward to maintain safe spellcasting distance!
        if (distSq < 64.0D) {
            int followRange = (int) this.user.getAttributeValue(Attributes.FOLLOW_RANGE);
            PathJobMoveAwayFromLocation pathJob = new PathJobMoveAwayFromLocation(
                    this.user.level(),
                    this.user.blockPosition(),
                    target.blockPosition(),
                    12,
                    followRange,
                    this.user
            );
            PathingOptions options = new PathingOptions();
            options.setEnterDoors(true);
            pathJob.setPathingOptions(options);
            return ((MinecoloniesAdvancedPathNavigate) this.user.getNavigation())
                    .setPathJob(pathJob, null, getCombatMovementSpeed(), true);
        }

        // 2. TACTICAL HOLD: If in comfortable casting range (8 - 18 blocks) AND has line of sight,
        // STOP moving completely! Do NOT charge into melee!
        if (distSq <= 324.0D && hasLos) {
            this.user.getNavigation().stop();
            return null;
        }

        // 3. RE-ENGAGE: Target is too far (> 18 blocks) or obscured behind walls,
        // navigate to an open firing position using standard ranged pathing.
        return super.moveInAttackPosition(target);
    }

    @Override
    protected int getAttackDelay() {
        ItemStack main = this.user.getMainHandItem();
        String mainName = main.getItem().toString().toLowerCase();
        int baseDelay = 25;
        if (mainName.contains("wand")) {
            baseDelay = 20;
        } else if (mainName.contains("staff") || mainName.contains("blood_staff")) {
            baseDelay = 30;
        }

        if (this.user != null) {
            IColony colony = this.user.getCitizenColonyHandler().getColonyOrRegister();
            if (colony != null && colony.getResearchManager().getResearchEffects().getEffectStrength(EFFECT_MAGE_DAMAGE_4) > 0) {
                baseDelay = (int) (baseDelay * 0.85F);
            }
        }

        MageRobeSchool school = getActiveRobeSchool();
        if (school == MageRobeSchool.LIGHTNING) {
            float reduction = 0.15F + (0.15F * (getRobePieceCount(school) / 4.0F));
            baseDelay = (int) (baseDelay * (1.0F - reduction));
        } else if (school == MageRobeSchool.NETHERITE) {
            baseDelay = (int) (baseDelay * 0.75F);
        } else if (school == MageRobeSchool.ARCANE) {
            baseDelay = (int) (baseDelay * 0.85F);
        }

        return Math.max(10, baseDelay);
    }

    @Override
    protected void doAttack(LivingEntity target) {
        if (target == null || !target.isAlive() || this.user == null) {
            return;
        }

        // 1. Equip gear and verify spellbook is equipped
        equipMageGear();
        updateSpellPowerModifier();
        ItemStack spellBook = getEquippedSpellBook();
        if (spellBook.isEmpty()) {
            return; // Cannot cast without a Spell Book!
        }

        // 2. Align rotation directly facing target eye position
        this.user.getLookControl().setLookAt(target, 45.0F, 45.0F);
        Vec3 diff = target.getEyePosition().subtract(this.user.getEyePosition());
        double dx = diff.x;
        double dy = diff.y;
        double dz = diff.z;
        double horizDist = Math.sqrt(dx * dx + dz * dz);
        float yaw = (float) (Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        float pitch = (float) (-(Mth.atan2(dy, horizDist) * (180.0D / Math.PI)));
        this.user.setYRot(yaw);
        this.user.setYHeadRot(yaw);
        this.user.setYBodyRot(yaw);
        this.user.setXRot(pitch);

        // Hold ground while casting from range so Mage doesn't slide forward into melee
        if (this.user.distanceToSqr(target) <= 324.0D && this.user.getSensing().hasLineOfSight(target)) {
            this.user.getNavigation().stop();
        }

        // 3. Update individual citizen mana and active cooldowns
        long now = this.user.level().getGameTime();
        int elapsed = (int) Math.max(1, Math.min(60, now - this.lastTickTime));
        this.lastTickTime = now;
        updateMana(elapsed);

        MagicData magicData = MagicData.getPlayerMagicData(this.user);

        // 4. Select spell: Inherent research spells (no scrolls required) + inscribed spells in equipped Spell Book
        int unlockedSpellTier = getUnlockedSpellTier();
        List<AbstractSpell> innateSpells = getInnateSpellsForTier(unlockedSpellTier);

        ISpellContainer container = ISpellContainer.get(spellBook);
        List<SpellSlot> inscribedSpells = (container != null) ? container.getActiveSpells() : List.of();

        // Calculate casting level based on unlocked tier and citizen Mana skill
        int citizenManaLevel = 1;
        if (this.user.getCitizenData() != null && this.user.getCitizenData().getCitizenSkillHandler() != null) {
            citizenManaLevel = this.user.getCitizenData().getCitizenSkillHandler().getLevel(Skill.Mana);
        }
        int skillBonus = Math.max(0, citizenManaLevel / 10);
        int defaultCastLevel = Math.max(1, unlockedSpellTier + skillBonus);

        record SpellCandidate(AbstractSpell spell, int level) {}
        List<SpellCandidate> candidates = new ArrayList<>();

        // Inscribed scrolls from the book (if any)
        for (SpellSlot slot : inscribedSpells) {
            if (isSpellSafeForCitizen(slot.getSpell())) {
                candidates.add(new SpellCandidate(slot.getSpell(), slot.getLevel()));
            }
        }

        // Innate unlocked spells from research
        for (AbstractSpell innate : innateSpells) {
            if (isSpellSafeForCitizen(innate)) {
                boolean alreadyInscribed = candidates.stream().anyMatch(c -> c.spell().equals(innate));
                if (!alreadyInscribed) {
                    int clampedLevel = Math.min(innate.getMaxLevel(), defaultCastLevel);
                    candidates.add(new SpellCandidate(innate, clampedLevel));
                }
            }
        }

        if (candidates.isEmpty()) {
            candidates.add(new SpellCandidate(SpellRegistry.MAGIC_MISSILE_SPELL.get(), 1));
        }

        // Filter for ready candidates (not on cooldown AND enough mana)
        List<SpellCandidate> readyCandidates = new ArrayList<>();
        for (SpellCandidate cand : candidates) {
            if (!magicData.getPlayerCooldowns().isOnCooldown(cand.spell())
                    && magicData.getMana() >= cand.spell().getManaCost(cand.level())) {
                readyCandidates.add(cand);
            }
        }

        SpellCandidate chosen = null;
        if (!readyCandidates.isEmpty()) {
            chosen = readyCandidates.get(Math.abs(this.spellCycleIndex++) % readyCandidates.size());
        } else {
            // Check if any candidate has enough mana
            for (SpellCandidate cand : candidates) {
                if (magicData.getMana() >= cand.spell().getManaCost(cand.level())) {
                    chosen = cand;
                    break;
                }
            }
        }

        if (chosen == null) {
            // Insufficient mana for any spell! Wait for regeneration
            return;
        }

        AbstractSpell spellToCast = chosen.spell();
        int spellLevel = chosen.level();

        // 5. Mana verification
        int manaCost = spellToCast.getManaCost(spellLevel);
        if (magicData.getMana() < manaCost) {
            // Insufficient mana! Wait for mana to regenerate naturally
            return;
        }

        // 6. Swing arm for player-like casting animation
        this.user.swing(InteractionHand.MAIN_HAND);

        // 7. Consume mana
        magicData.addMana(-manaCost);

        // 8. Set targeting data for target-directed spells
        magicData.setAdditionalCastData(new TargetEntityCastData(target));

        // 9. Execute native Iron's Spells cast: spawns actual projectiles, plays native sounds & particle packets
        if (this.user.level() instanceof ServerLevel serverLevel) {
            spellToCast.onCast(serverLevel, spellLevel, this.user, CastSource.SPELLBOOK, magicData);

            // Record cooldown
            int baseCooldown = spellToCast.getSpellCooldown();
            double cdr = this.user.getAttributeValue(AttributeRegistry.COOLDOWN_REDUCTION);
            int effectiveCooldown = (int) (baseCooldown * Math.max(0.2D, 1.0D - (cdr * 0.01D)));
            magicData.getPlayerCooldowns().addCooldown(spellToCast, effectiveCooldown);

            // Grant XP towards citizen's Mana skill upon successful casting
            if (this.user.getCitizenData() != null && this.user.getCitizenData().getCitizenSkillHandler() != null) {
                this.user.getCitizenData().getCitizenSkillHandler().addXpToSkill(Skill.Mana, 1.0, this.user.getCitizenData());
            }

            // Apply Robe School specific bonuses
            applyRobeSchoolBonuses(serverLevel, target);
        }
    }

    /**
     * Validates whether a spell is safe, functional, and non-destructive for AI citizen mages.
     * Restricts to instant projectile and targeted damage spells (similar to Golem Magicka),
     * preventing civil wars from summons, broken recast/long-channeling spells, and colony damage.
     */
    public static boolean isSpellSafeForCitizen(AbstractSpell spell) {
        if (spell == null || !spell.isEnabled()) {
            return false;
        }

        // 1. Only allow INSTANT cast spells!
        // Continuous channeling and Long charge spells cannot be properly executed by a single AI onCast call.
        if (spell.getCastType() != CastType.INSTANT) {
            return false;
        }

        String spellId = spell.getSpellId().toLowerCase();
        String className = spell.getClass().getSimpleName().toLowerCase();

        // 2. Reject Summon spells: Summoned entities (Zombies, Vexes, Polar Bears, etc.) are targeted as
        // hostile Monsters by MineColonies guards, leading to colony infighting and friendly fire casualties.
        if (spellId.contains("summon") || spellId.contains("raise_dead") || spellId.contains("raise_hell")
                || spellId.contains("minion") || className.contains("summon") || className.contains("raisedead")) {
            return false;
        }

        // 3. Reject Recast spells & ground-anchor walls (e.g. Wall of Fire):
        // These require player multi-clicks and ServerPlayer context which AI cannot provide.
        if (spellId.contains("wall_of_fire") || spellId.contains("portal") || spellId.contains("planar_sight")
                || className.contains("walloffire") || className.contains("portal")) {
            return false;
        }

        // 4. Reject destructive AOE / colony hazard spells: Black holes, earthquakes, etc.
        if (spellId.contains("black_hole") || spellId.contains("earthquake")) {
            return false;
        }

        // 5. Reject mobility / dash / step / teleport / flight spells:
        // These disrupt citizen guard positioning, causing them to jump/teleport off guard towers or out of colony bounds.
        if (spellId.contains("dash") || spellId.contains("step") || spellId.contains("charge")
                || spellId.contains("ascension") || spellId.contains("teleport") || spellId.contains("angel_wings")
                || spellId.contains("shadow_slash")
                || className.contains("dash") || className.contains("step") || className.contains("charge")
                || className.contains("ascension") || className.contains("teleport") || className.contains("angelwings")
                || className.contains("shadowslash")) {
            return false;
        }

        // 6. Reject melee, defensive utility, self-harm, or blood sacrifice spells:
        // Counterspell, Evasion, Shield, Scapegoat, Devour, Heartstop, Acupuncture, Sacrifice, Spectral Hammer
        if (spellId.contains("counterspell") || spellId.contains("evasion") || spellId.contains("shield")
                || spellId.contains("scapegoat") || spellId.contains("devour") || spellId.contains("heartstop")
                || spellId.contains("acupuncture") || spellId.contains("sacrifice") || spellId.contains("spectral_hammer")
                || className.contains("counterspell") || className.contains("evasion") || className.contains("shield")
                || className.contains("scapegoat") || className.contains("devour") || className.contains("heartstop")
                || className.contains("acupuncture") || className.contains("sacrifice") || className.contains("spectralhammer")) {
            return false;
        }

        return true;
    }

    /**
     * Applies school-specific robe buffs unlocked at Tier 2+.
     */
    private void applyRobeSchoolBonuses(ServerLevel serverLevel, LivingEntity target) {
        MageRobeSchool school = getActiveRobeSchool();
        if (school == MageRobeSchool.NONE || getMaxAllowedTier() < 2) return;

        int pieceCount = getRobePieceCount(school);
        Vec3 citizenPos = this.user.getEyePosition();
        Vec3 targetPos = target.getEyePosition();

        switch (school) {
            case FIRE -> {
                target.igniteForSeconds(4 + pieceCount);
                this.user.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120, 0, false, false));
                serverLevel.sendParticles(ParticleTypes.FLAME, citizenPos.x, citizenPos.y + 0.2D, citizenPos.z, 6, 0.2D, 0.2D, 0.2D, 0.02D);
            }
            case ICE -> {
                target.setTicksFrozen(140 + (pieceCount * 30));
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60 + (pieceCount * 15), 1));
                this.user.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0, false, false));
                serverLevel.sendParticles(ParticleTypes.SNOWFLAKE, citizenPos.x, citizenPos.y + 0.2D, citizenPos.z, 6, 0.2D, 0.2D, 0.2D, 0.02D);
            }
            case LIGHTNING -> {
                this.user.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 0, false, false));
                serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, citizenPos.x, citizenPos.y + 0.2D, citizenPos.z, 6, 0.2D, 0.2D, 0.2D, 0.05D);
            }
            case HOLY -> {
                if (target.isInvertedHealAndHarm()) {
                    serverLevel.sendParticles(ParticleTypes.FLASH, targetPos.x, targetPos.y + 0.5D, targetPos.z, 1, 0, 0, 0, 0);
                }
                this.user.heal(1.0F + (pieceCount * 0.75F));
                this.user.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, false, false));
                serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, citizenPos.x, citizenPos.y + 0.2D, citizenPos.z, 5, 0.2D, 0.2D, 0.2D, 0.02D);
            }
            case BLOOD -> {
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60 + (pieceCount * 15), 0));
                this.user.heal(2.0F + (pieceCount * 0.5F));
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, citizenPos.x, citizenPos.y + 0.2D, citizenPos.z, 5, 0.2D, 0.2D, 0.2D, 0.02D);
            }
            case EVOCATION -> {
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1));
                serverLevel.sendParticles(ParticleTypes.WITCH, citizenPos.x, citizenPos.y + 0.2D, citizenPos.z, 6, 0.2D, 0.2D, 0.2D, 0.02D);
            }
            case ENDER -> {
                this.user.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1, false, false));
                serverLevel.sendParticles(ParticleTypes.PORTAL, citizenPos.x, citizenPos.y + 0.2D, citizenPos.z, 8, 0.2D, 0.2D, 0.2D, 0.05D);
                if (this.user.getHealth() < this.user.getMaxHealth() * 0.5F && this.user.distanceToSqr(target) < 25.0D) {
                    Vec3 away = citizenPos.subtract(targetPos).normalize().scale(5.0D);
                    this.user.teleportTo(citizenPos.x + away.x, citizenPos.y, citizenPos.z + away.z);
                    serverLevel.playSound(null, this.user.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 1.0F, 1.0F);
                }
            }
            case ARCANE -> {
                this.user.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 0, false, false));
                serverLevel.sendParticles(ParticleTypes.ENCHANT, citizenPos.x, citizenPos.y + 0.2D, citizenPos.z, 6, 0.2D, 0.2D, 0.2D, 0.02D);
            }
            case NETHERITE -> {
                this.user.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 1, false, false));
                this.user.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120, 0, false, false));
                serverLevel.sendParticles(ParticleTypes.DRAGON_BREATH, citizenPos.x, citizenPos.y + 0.2D, citizenPos.z, 6, 0.2D, 0.2D, 0.2D, 0.02D);
            }
            default -> {}
        }
    }
}
