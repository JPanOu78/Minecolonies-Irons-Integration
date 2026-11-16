package com.minecoloniesirons.colony.equipment;

import com.minecolonies.api.colony.ICitizen;
import com.minecolonies.api.colony.ICitizenData;
import com.minecolonies.api.colony.ICitizenDataView;
import com.minecolonies.api.colony.IColony;
import com.minecolonies.api.equipment.ModEquipmentTypes;
import com.minecolonies.api.equipment.registry.EquipmentTypeEntry;
import com.minecolonies.apiimp.CommonMinecoloniesAPIImpl;
import com.minecoloniesirons.colony.jobs.JobMage;
import com.minecoloniesirons.colony.jobs.ModIronsJobs;
import io.redspace.ironsspellbooks.api.spells.ISpellContainer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModIronsEquipmentTypes {

    public static final String MODID = "minecolonies_irons";

    // Item Tags for Iron's Arms 'n Artifice Firearms & Ammunition (strictly Iron's Artifice only)
    public static final TagKey<Item> TAG_IRONS_ARTIFICE_GUNS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("irons_artifice", "guns"));
    public static final TagKey<Item> TAG_IRONS_ARTIFICE_BULLETS = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("irons_artifice", "ammo"));

    // Item Tags for Iron's Spells 'n Spellbooks
    public static final TagKey<Item> TAG_IRONS_STAFF = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "staff"));
    public static final TagKey<Item> TAG_CURIOS_SPELLBOOK = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("curios", "spellbook"));

    // Research Node IDs (University Research Tree)
    public static final ResourceLocation RESEARCH_MAGE = ResourceLocation.fromNamespaceAndPath("minecolonies", "combat/mage");
    public static final ResourceLocation RESEARCH_MAGE_ARMORY_2 = ResourceLocation.fromNamespaceAndPath("minecolonies", "combat/mage_armory_2");
    public static final ResourceLocation RESEARCH_MAGE_ARMORY_3 = ResourceLocation.fromNamespaceAndPath("minecolonies", "combat/mage_armory_3");
    public static final ResourceLocation RESEARCH_MAGE_ARMORY_4 = ResourceLocation.fromNamespaceAndPath("minecolonies", "combat/mage_armory_4");
    public static final ResourceLocation RESEARCH_MAGE_ARMORY_5 = ResourceLocation.fromNamespaceAndPath("minecolonies", "combat/mage_armory_5");
    public static final ResourceLocation RESEARCH_MAGE_DAMAGE_1 = ResourceLocation.fromNamespaceAndPath("minecolonies", "combat/mage_focus_1");
    public static final ResourceLocation RESEARCH_MAGE_DAMAGE_2 = ResourceLocation.fromNamespaceAndPath("minecolonies", "combat/mage_focus_2");
    public static final ResourceLocation RESEARCH_MAGE_DAMAGE_3 = ResourceLocation.fromNamespaceAndPath("minecolonies", "combat/mage_focus_3");
    public static final ResourceLocation RESEARCH_MAGE_DAMAGE_4 = ResourceLocation.fromNamespaceAndPath("minecolonies", "combat/mage_focus_4");

    public static final ResourceLocation EFFECT_MAGE = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/mage");
    public static final ResourceLocation EFFECT_MAGE_ARMORY_2 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/mage_armory_2");
    public static final ResourceLocation EFFECT_MAGE_ARMORY_3 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/mage_armory_3");
    public static final ResourceLocation EFFECT_MAGE_ARMORY_4 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/mage_armory_4");
    public static final ResourceLocation EFFECT_MAGE_ARMORY_5 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/mage_armory_5");
    public static final ResourceLocation EFFECT_MAGE_DAMAGE_1 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/mage_damage_1");
    public static final ResourceLocation EFFECT_MAGE_DAMAGE_2 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/mage_damage_2");
    public static final ResourceLocation EFFECT_MAGE_DAMAGE_3 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/mage_damage_3");
    public static final ResourceLocation EFFECT_MAGE_DAMAGE_4 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/mage_damage_4");

    public static final ResourceLocation RESEARCH_GUNNER = ResourceLocation.fromNamespaceAndPath("minecolonies", "combat/gunner");
    public static final ResourceLocation RESEARCH_GUNNER_ARMORY_2 = ResourceLocation.fromNamespaceAndPath("minecolonies", "combat/gunner_armory_2");
    public static final ResourceLocation RESEARCH_GUNNER_ARMORY_3 = ResourceLocation.fromNamespaceAndPath("minecolonies", "combat/gunner_armory_3");
    public static final ResourceLocation RESEARCH_GUNNER_ARMORY_4 = ResourceLocation.fromNamespaceAndPath("minecolonies", "combat/gunner_armory_4");
    public static final ResourceLocation RESEARCH_GUNNER_ARMORY_5 = ResourceLocation.fromNamespaceAndPath("minecolonies", "combat/gunner_armory_5");
    public static final ResourceLocation RESEARCH_GUNNER_DAMAGE_1 = ResourceLocation.fromNamespaceAndPath("minecolonies", "combat/gunner_practice_1");
    public static final ResourceLocation RESEARCH_GUNNER_DAMAGE_2 = ResourceLocation.fromNamespaceAndPath("minecolonies", "combat/gunner_practice_2");
    public static final ResourceLocation RESEARCH_GUNNER_DAMAGE_3 = ResourceLocation.fromNamespaceAndPath("minecolonies", "combat/gunner_practice_3");
    public static final ResourceLocation RESEARCH_GUNNER_DAMAGE_4 = ResourceLocation.fromNamespaceAndPath("minecolonies", "combat/gunner_practice_4");

    public static final ResourceLocation EFFECT_GUNNER = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/gunner");
    public static final ResourceLocation EFFECT_GUNNER_ARMORY_2 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/gunner_armory_2");
    public static final ResourceLocation EFFECT_GUNNER_ARMORY_3 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/gunner_armory_3");
    public static final ResourceLocation EFFECT_GUNNER_ARMORY_4 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/gunner_armory_4");
    public static final ResourceLocation EFFECT_GUNNER_ARMORY_5 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/gunner_armory_5");
    public static final ResourceLocation EFFECT_GUNNER_DAMAGE_1 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/gunner_damage_1");
    public static final ResourceLocation EFFECT_GUNNER_DAMAGE_2 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/gunner_damage_2");
    public static final ResourceLocation EFFECT_GUNNER_DAMAGE_3 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/gunner_damage_3");
    public static final ResourceLocation EFFECT_GUNNER_DAMAGE_4 = ResourceLocation.fromNamespaceAndPath("minecolonies", "effects/gunner_damage_4");

    public static final DeferredRegister<EquipmentTypeEntry> DEFERRED_REGISTER =
            DeferredRegister.create(CommonMinecoloniesAPIImpl.EQUIPMENT_TYPES, MODID);

    public static final DeferredHolder<EquipmentTypeEntry, EquipmentTypeEntry> GUN =
            DEFERRED_REGISTER.register("gun", () ->
                    new EquipmentTypeEntry.Builder()
                            .setRegistryName(ResourceLocation.fromNamespaceAndPath(MODID, "gun"))
                            .setDisplayName(Component.translatable("com.minecolonies_irons.equipment.gun"))
                            .setIsEquipment((stack, entry) -> isGunItem(stack))
                            .setEquipmentLevel((stack, entry) -> getGunLevel(stack))
                            .build()
            );

    public static final DeferredHolder<EquipmentTypeEntry, EquipmentTypeEntry> SPELL_FOCUS =
            DEFERRED_REGISTER.register("spell_focus", () ->
                    new EquipmentTypeEntry.Builder()
                            .setRegistryName(ResourceLocation.fromNamespaceAndPath(MODID, "spell_focus"))
                            .setDisplayName(Component.translatable("com.minecolonies_irons.equipment.spell_focus"))
                            .setIsEquipment((stack, entry) -> isSpellItem(stack))
                            .setEquipmentLevel((stack, entry) -> getSpellItemLevel(stack))
                            .build()
            );

    public static final DeferredHolder<EquipmentTypeEntry, EquipmentTypeEntry> MAGE_HELMET =
            DEFERRED_REGISTER.register("mage_helmet", () ->
                    new EquipmentTypeEntry.Builder()
                            .setRegistryName(ResourceLocation.fromNamespaceAndPath(MODID, "mage_helmet"))
                            .setDisplayName(Component.translatable("com.minecolonies_irons.equipment.mage_helmet"))
                            .setIsEquipment((stack, entry) -> isRobeItemForSlot(stack, EquipmentSlot.HEAD))
                            .setEquipmentLevel((stack, entry) -> getRobeTier(stack))
                            .build()
            );

    public static final DeferredHolder<EquipmentTypeEntry, EquipmentTypeEntry> MAGE_CHESTPLATE =
            DEFERRED_REGISTER.register("mage_chestplate", () ->
                    new EquipmentTypeEntry.Builder()
                            .setRegistryName(ResourceLocation.fromNamespaceAndPath(MODID, "mage_chestplate"))
                            .setDisplayName(Component.translatable("com.minecolonies_irons.equipment.mage_chestplate"))
                            .setIsEquipment((stack, entry) -> isRobeItemForSlot(stack, EquipmentSlot.CHEST))
                            .setEquipmentLevel((stack, entry) -> getRobeTier(stack))
                            .build()
            );

    public static final DeferredHolder<EquipmentTypeEntry, EquipmentTypeEntry> MAGE_LEGGINGS =
            DEFERRED_REGISTER.register("mage_leggings", () ->
                    new EquipmentTypeEntry.Builder()
                            .setRegistryName(ResourceLocation.fromNamespaceAndPath(MODID, "mage_leggings"))
                            .setDisplayName(Component.translatable("com.minecolonies_irons.equipment.mage_leggings"))
                            .setIsEquipment((stack, entry) -> isRobeItemForSlot(stack, EquipmentSlot.LEGS))
                            .setEquipmentLevel((stack, entry) -> getRobeTier(stack))
                            .build()
            );

    public static final DeferredHolder<EquipmentTypeEntry, EquipmentTypeEntry> MAGE_BOOTS =
            DEFERRED_REGISTER.register("mage_boots", () ->
                    new EquipmentTypeEntry.Builder()
                            .setRegistryName(ResourceLocation.fromNamespaceAndPath(MODID, "mage_boots"))
                            .setDisplayName(Component.translatable("com.minecolonies_irons.equipment.mage_boots"))
                            .setIsEquipment((stack, entry) -> isRobeItemForSlot(stack, EquipmentSlot.FEET))
                            .setEquipmentLevel((stack, entry) -> getRobeTier(stack))
                            .build()
            );

    /**
     * Checks if the given EquipmentTypeEntry is one of the Mage Robe equipment types.
     */
    public static boolean isMageRobeEquipmentType(EquipmentTypeEntry entry) {
        if (entry == null) return false;
        return entry.equals(MAGE_HELMET.get())
                || entry.equals(MAGE_CHESTPLATE.get())
                || entry.equals(MAGE_LEGGINGS.get())
                || entry.equals(MAGE_BOOTS.get());
    }

    /**
     * Checks if the stack is a valid firearm from Iron's Arms 'n Artifice.
     */
    public static boolean isGunItem(ItemStack stack) {
        if (stack.isEmpty()) return false;

        // Check official weapon tag
        if (stack.is(TAG_IRONS_ARTIFICE_GUNS)) {
            return true;
        }

        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!key.getNamespace().equals("irons_artifice")) {
            return false;
        }

        String path = key.getPath();
        // Exclude non-weapon artifice items
        if (path.contains("bullet") || path.contains("powder") || path.contains("component")
                || path.contains("modifier") || path.contains("hat") || path.contains("box")
                || path.contains("container") || path.contains("sheet") || path.contains("gear")
                || path.contains("ingot") || path.contains("scrap") || path.contains("egg")
                || path.contains("tricorne")) {
            return false;
        }

        return path.contains("flintlock") || path.contains("pistol") || path.contains("revolver")
                || path.contains("six_shooter") || path.contains("musket") || path.contains("blunderbuss")
                || path.contains("arquebus") || path.contains("clockwork") || path.contains("rifle");
    }

    /**
     * Returns weapon tier for firearms (1 to 3).
     */
    public static int getGunLevel(ItemStack stack) {
        String id = stack.getItem().toString().toLowerCase();
        // Tier 3: Arquebus, Clockwork Rifle
        if (id.contains("arquebus") || id.contains("clockwork") || id.contains("rifle")) return 3;
        // Tier 2: Musket, Blunderbuss
        if (id.contains("musket") || id.contains("blunderbuss")) return 2;
        // Tier 1: Flintlock, Blackpowder Revolver, Six Shooter
        return 1;
    }

    /**
     * Checks if the stack is ammunition for firearms.
     * Strictly restricted exclusively to Iron's Arms 'n Artifice ammunition.
     */
    public static boolean isAmmoItem(ItemStack stack) {
        if (stack.isEmpty()) return false;

        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!key.getNamespace().equals("irons_artifice")) {
            return false;
        }

        if (stack.is(TAG_IRONS_ARTIFICE_BULLETS)) {
            return true;
        }

        String path = key.getPath();
        return path.equals("bullet") || path.equals("bullet_box") || path.contains("bullet");
    }

    /**
     * Returns the preferred item stack to request for firearm ammunition.
     * Strictly requests Iron's Artifice bullet.
     */
    public static ItemStack getBulletRequestStack() {
        ResourceLocation bulletId = ResourceLocation.fromNamespaceAndPath("irons_artifice", "bullet");
        Item bulletItem = BuiltInRegistries.ITEM.get(bulletId);
        if (bulletItem != null && bulletItem != Items.AIR) {
            return new ItemStack(bulletItem);
        }
        return ItemStack.EMPTY;
    }

    /**
     * Returns the preferred item stack to request for a firearm.
     * Requests Iron's Artifice flintlock as the standard baseline weapon.
     */
    public static ItemStack getGunRequestStack() {
        ResourceLocation gunId = ResourceLocation.fromNamespaceAndPath("irons_artifice", "flintlock");
        Item gunItem = BuiltInRegistries.ITEM.get(gunId);
        if (gunItem != null && gunItem != Items.AIR) {
            return new ItemStack(gunItem);
        }
        return ItemStack.EMPTY;
    }

    /**
     * Returns the preferred item stack to request for a spell focus.
     * Requests Iron's Spells copper spell book as the standard baseline spellbook.
     */
    public static ItemStack getSpellFocusRequestStack() {
        ResourceLocation bookId = ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "copper_spell_book");
        Item bookItem = BuiltInRegistries.ITEM.get(bookId);
        if (bookItem != null && bookItem != Items.AIR) {
            return new ItemStack(bookItem);
        }
        return ItemStack.EMPTY;
    }

    /**
     * Returns the preferred item stack to request for a Mage Robe armor slot.
     * Requests Iron's Spells Wandering Magician armor piece as the standard baseline robe.
     */
    public static ItemStack getMageRobeRequestStack(EquipmentSlot slot) {
        String itemName = switch (slot) {
            case HEAD -> "wandering_magician_helmet";
            case CHEST -> "wandering_magician_chestplate";
            case LEGS -> "wandering_magician_leggings";
            case FEET -> "wandering_magician_boots";
            default -> "wandering_magician_chestplate";
        };
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("irons_spellbooks", itemName);
        Item item = BuiltInRegistries.ITEM.get(id);
        if (item != null && item != Items.AIR) {
            return new ItemStack(item);
        }
        return ItemStack.EMPTY;
    }

    /**
     * Returns the example item stack to request for a given equipment type.
     */
    public static ItemStack getExampleRequestStack(EquipmentTypeEntry tool) {
        if (tool == null) return ItemStack.EMPTY;
        if (tool.equals(SPELL_FOCUS.get())) return getSpellFocusRequestStack();
        if (tool.equals(GUN.get())) return getGunRequestStack();
        if (tool.equals(MAGE_HELMET.get())) return getMageRobeRequestStack(EquipmentSlot.HEAD);
        if (tool.equals(MAGE_CHESTPLATE.get())) return getMageRobeRequestStack(EquipmentSlot.CHEST);
        if (tool.equals(MAGE_LEGGINGS.get())) return getMageRobeRequestStack(EquipmentSlot.LEGS);
        if (tool.equals(MAGE_BOOTS.get())) return getMageRobeRequestStack(EquipmentSlot.FEET);
        return ItemStack.EMPTY;
    }

    /**
     * Checks if the stack is a valid spellbook from Iron's Spells 'n Spellbooks.
     */
    public static boolean isSpellBook(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.is(TAG_CURIOS_SPELLBOOK)) return true;
        if (net.neoforged.fml.ModList.get().isLoaded("irons_spellbooks")) {
            try {
                if (SpellbooksCompat.isSpellContainer(stack)) return true;
            } catch (Throwable ignored) {}
        }
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!key.getNamespace().equals("irons_spellbooks")) return false;
        String path = key.getPath();
        return path.endsWith("_spell_book") || path.equals("wimpy_spell_book");
    }

    private static class SpellbooksCompat {
        static boolean isSpellContainer(ItemStack stack) {
            return ISpellContainer.isSpellContainer(stack);
        }
    }

    /**
     * Checks if the stack is a valid staff, wand, or spellcasting weapon.
     */
    public static boolean isStaff(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.is(TAG_IRONS_STAFF)) return true;
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!key.getNamespace().equals("irons_spellbooks")) return false;
        String path = key.getPath();
        return path.endsWith("_staff") || path.equals("artificer_cane") || path.equals("graybeard_staff")
                || path.equals("lightning_rod") || path.equals("hither_thither_wand")
                || path.equals("magehunter") || path.equals("spellbreaker") || path.equals("amethyst_rapier")
                || path.equals("keeper_flamberge") || path.equals("claymore") || path.equals("misery")
                || path.equals("legionnaire_flamberge") || path.equals("decrepit_scythe") || path.equals("hellrazor")
                || path.equals("boreal_blade") || path.equals("twilight_gale");
    }

    /**
     * Checks if the stack is a valid spellbook, staff, wand, or spellcasting weapon from Iron's Spells 'n Spellbooks.
     * Strictly rejects workstations, anvils, tables, cauldrons, materials, scrolls, and armor.
     */
    public static boolean isSpellItem(ItemStack stack) {
        if (stack.isEmpty()) return false;

        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (!key.getNamespace().equals("irons_spellbooks")) {
            return false;
        }

        String path = key.getPath();

        // Strictly exclude functional blocks, workstations, scrolls, inks, crafting materials, and armor
        if (path.contains("anvil") || path.contains("forge") || path.contains("table")
                || path.contains("cauldron") || path.contains("scroll") || path.contains("ink")
                || path.contains("rune") || path.contains("essence") || path.contains("ingot")
                || path.contains("scrap") || path.contains("helmet") || path.contains("chestplate")
                || path.contains("leggings") || path.contains("boots") || path.contains("robe")
                || path.contains("curio") || path.contains("ring") || path.contains("necklace")
                || path.contains("upgrade_orb") || path.contains("shriving_stone") || path.contains("cinder_essence")
                || path.contains("bookshelf") || path.contains("raw_") || path.contains("ore")
                || path.contains("salvage") || path.contains("book_stack") || path.contains("logbook")
                || path.contains("bottle") || path.contains("crystal") || path.contains("pouch")) {
            return false;
        }

        return isSpellBook(stack) || isStaff(stack);
    }

    /**
     * Returns weapon tier for magic items (1 to 5).
     */
    public static int getSpellItemLevel(ItemStack stack) {
        String id = stack.getItem().toString().toLowerCase();
        // Tier 5: Netherite Spell Book, Legendary Spell Book, Necronomicon, The Blood Staff, Decrepit Scythe, Twilight Gale, Boreal Blade
        if (id.contains("netherite") || id.contains("legendary") || id.contains("necronomicon")
                || id.contains("blood_staff") || id.contains("scythe") || id.contains("twilight")
                || id.contains("boreal")) return 5;
        // Tier 4: Diamond Spell Book, Dragonskin Book, Villager Book, Evoker Book, Spellbreaker, Hither-Thither Wand, Hellrazor
        if (id.contains("diamond") || id.contains("dragonskin") || id.contains("villager")
                || id.contains("evoker") || id.contains("hither") || id.contains("spellbreaker")
                || id.contains("hellrazor")) return 4;
        // Tier 3: Gold Spell Book, Blaze Book, Druidic Book, Ice Spell Book, Cursed Doll Book, Pyrium Staff, Lightning Rod, Keeper Flamberge, Magehunter
        if (id.contains("gold") || id.contains("blaze") || id.contains("druidic")
                || id.contains("ice_spell_book") || id.contains("ice_staff") || id.contains("cursed_doll")
                || id.contains("lightning") || id.contains("pyrium") || id.contains("keeper")
                || id.contains("magehunter")) return 3;
        // Tier 2: Iron Spell Book, Apprentice, Artificer's Cane, Amethyst Rapier, Misery, Legionnaire Flamberge, Claymore
        if (id.contains("iron_spell_book") || id.contains("artificer") || id.contains("rapier")
                || id.contains("misery") || id.contains("legionnaire") || id.contains("claymore")) return 2;
        // Tier 1: Copper Spell Book, Rotten Spell Book, Wimpy Spell Book, Graybeard Staff
        return 1;
    }

    /**
     * Checks if the stack has any attribute modifiers that grant Mana or Spell Power.
     */
    public static boolean hasManaOrSpellAttribute(ItemStack stack) {
        if (stack.isEmpty()) return false;
        try {
            ItemAttributeModifiers modifiers = stack.getAttributeModifiers();
            if (modifiers != null) {
                for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
                    if (entry.modifier().amount() <= 0) continue;
                    var keyOpt = entry.attribute().unwrapKey();
                    if (keyOpt.isPresent()) {
                        ResourceLocation attrId = keyOpt.get().location();
                        String namespace = attrId.getNamespace();
                        String path = attrId.getPath();
                        if (namespace.equals("irons_spellbooks")
                                || path.contains("mana")
                                || path.contains("spell_power")
                                || path.contains("cast_time")
                                || path.contains("cooldown_reduction")) {
                            return true;
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /**
     * Returns a numeric score bonus based on the item's Mana and Spell Power attribute modifiers.
     */
    public static int getManaAndSpellScoreBonus(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        int bonus = 0;
        try {
            ItemAttributeModifiers modifiers = stack.getAttributeModifiers();
            if (modifiers != null) {
                for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
                    double amount = entry.modifier().amount();
                    if (amount <= 0) continue;
                    var keyOpt = entry.attribute().unwrapKey();
                    if (keyOpt.isPresent()) {
                        ResourceLocation attrId = keyOpt.get().location();
                        String path = attrId.getPath();
                        if (path.contains("max_mana")) {
                            bonus += (int) Math.round(amount);
                        } else if (path.contains("mana_regen") || path.contains("spell_power")
                                || path.contains("cooldown") || path.contains("cast_time")) {
                            bonus += (int) Math.round(amount * 500.0);
                        } else if (attrId.getNamespace().equals("irons_spellbooks")) {
                            bonus += (int) Math.round(amount * 200.0);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return bonus;
    }

    /**
     * Checks if the stack is considered Magic Armor (from Iron's Spells or providing Mana / Spell Power).
     * Used to prevent non-Mage guards from requesting or equipping magic robes.
     */
    public static boolean isMagicArmor(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (isRobeItem(stack)) return true;

        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (key.getNamespace().equals("irons_spellbooks")) {
            String path = key.getPath();
            if (path.contains("armor") || path.contains("robe") || path.contains("hat")
                    || path.contains("hood") || path.contains("boots") || path.contains("helmet")
                    || path.contains("chestplate") || path.contains("leggings") || path.contains("crown")) {
                return true;
            }
        }

        if (stack.getItem() instanceof ArmorItem && hasManaOrSpellAttribute(stack)) {
            return true;
        }

        return false;
    }

    /**
     * Checks if the stack is a valid magic robe or mage armor piece from Iron's Spells 'n Spellbooks
     * or any ArmorItem that boosts Mana / Spell Power.
     */
    public static boolean isRobeItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (key.getNamespace().equals("irons_spellbooks")) {
            if (stack.getItem() instanceof ArmorItem) {
                return true;
            }
            String path = key.getPath();
            if (path.contains("armor") || path.contains("robe") || path.contains("hat")
                    || path.contains("hood") || path.contains("boots") || path.contains("helmet")
                    || path.contains("chestplate") || path.contains("leggings") || path.contains("crown")) {
                return true;
            }
        }
        return stack.getItem() instanceof ArmorItem && hasManaOrSpellAttribute(stack);
    }

    /**
     * Checks if the stack is a valid robe/armor piece for the specified EquipmentSlot.
     */
    public static boolean isRobeItemForSlot(ItemStack stack, EquipmentSlot slot) {
        if (!isRobeItem(stack)) return false;
        if (stack.getItem() instanceof ArmorItem armorItem) {
            return armorItem.getEquipmentSlot() == slot;
        }
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        return switch (slot) {
            case HEAD -> path.endsWith("_helmet") || path.endsWith("_hat") || path.endsWith("_crown") || path.contains("crown");
            case CHEST -> path.endsWith("_chestplate") || path.contains("chestplate");
            case LEGS -> path.endsWith("_leggings") || path.contains("leggings");
            case FEET -> path.endsWith("_boots") || path.contains("boots");
            default -> false;
        };
    }

    /**
     * Returns the armor tier of the robe (Tier 1 to 5).
     * Tier 1: Wandering Magician, Pumpkin
     * Tier 2: Wizard Robe, Tarnished Crown, Boots of Speed
     * Tier 3: School Robes (Pyromancer, Cryomancer, Electromancer, Priest)
     * Tier 4: Boss / Advanced Robes (Cultist, Plagued, Shadowwalker, Archevoker, Infernal, Paladin)
     * Tier 5: Netherite Battlemage
     */
    public static int getRobeTier(ItemStack stack) {
        if (!isRobeItem(stack)) return 0;
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        if (path.contains("netherite")) return 5;
        if (path.contains("cultist") || path.contains("plagued") || path.contains("shadowwalker")
                || path.contains("archevoker") || path.contains("infernal") || path.contains("paladin")) return 4;
        if (path.contains("pyromancer") || path.contains("cryomancer") || path.contains("electromancer")
                || path.contains("priest")) return 3;
        if (path.contains("wizard") || path.contains("tarnished") || path.contains("boots_of_speed") || path.contains("speed_boots")) return 2;
        if (path.contains("wandering_magician") || path.contains("pumpkin")) return 1;
        return 2;
    }

    /**
     * Returns the magic school associated with the robe.
     */
    public static MageRobeSchool getRobeSchool(ItemStack stack) {
        if (!isRobeItem(stack)) return MageRobeSchool.NONE;
        String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        if (path.contains("netherite")) return MageRobeSchool.NETHERITE;
        if (path.contains("pyromancer") || path.contains("infernal")) return MageRobeSchool.FIRE;
        if (path.contains("cryomancer")) return MageRobeSchool.ICE;
        if (path.contains("electromancer")) return MageRobeSchool.LIGHTNING;
        if (path.contains("priest") || path.contains("paladin")) return MageRobeSchool.HOLY;
        if (path.contains("cultist")) return MageRobeSchool.BLOOD;
        if (path.contains("archevoker") || path.contains("plagued")) return MageRobeSchool.EVOCATION;
        if (path.contains("shadowwalker")) return MageRobeSchool.ENDER;
        return MageRobeSchool.ARCANE;
    }

    /**
     * Checks if the given equipment type entry matches the specified armor EquipmentSlot,
     * covering both modded Mage Robes and vanilla armor types.
     */
    public static boolean isMatchingSlotEquipmentType(EquipmentTypeEntry eq, EquipmentSlot slot) {
        if (eq == null || slot == null) return false;
        if (slot == EquipmentSlot.HEAD) {
            if (eq.equals(MAGE_HELMET.get()) || eq.equals(ModEquipmentTypes.helmet.get())) return true;
        } else if (slot == EquipmentSlot.CHEST) {
            if (eq.equals(MAGE_CHESTPLATE.get()) || eq.equals(ModEquipmentTypes.chestplate.get())) return true;
        } else if (slot == EquipmentSlot.LEGS) {
            if (eq.equals(MAGE_LEGGINGS.get()) || eq.equals(ModEquipmentTypes.leggings.get())) return true;
        } else if (slot == EquipmentSlot.FEET) {
            if (eq.equals(MAGE_BOOTS.get()) || eq.equals(ModEquipmentTypes.boots.get())) return true;
        }
        if (eq.getRegistryName() != null) {
            String path = eq.getRegistryName().getPath().toLowerCase();
            return switch (slot) {
                case HEAD -> path.contains("helmet") || path.contains("hat");
                case CHEST -> path.contains("chestplate") || path.contains("robe");
                case LEGS -> path.contains("leggings");
                case FEET -> path.contains("boots");
                default -> false;
            };
        }
        return false;
    }

    /**
     * Checks if a research is unlocked either via active colony research effect or completed research tree node.
     */
    public static boolean hasResearchOrEffect(IColony colony, ResourceLocation researchId, ResourceLocation effectId) {
        if (colony == null) return false;
        try {
            var rm = colony.getResearchManager();
            if (rm != null) {
                if (rm.getResearchEffects() != null && rm.getResearchEffects().getEffectStrength(effectId) > 0) {
                    return true;
                }
                if (rm.getResearchTree() != null && rm.getResearchTree().hasCompletedResearch(researchId)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    /**
     * Calculates the maximum Mage equipment/armor tier (1 to 5) bound directly
     * to Guard Tower building level (Level 1 to 5), matching standard MineColonies guard tier progression.
     */
    public static int getMageMaxTier(IColony colony, int buildingLevel) {
        return Math.max(1, Math.min(5, buildingLevel));
    }

    /**
     * Calculates the maximum Gunner firearm tier (1 to 3) bound directly
     * to Guard Tower building level (Level 1: Tier 1, Level 2-3: Tier 2, Level 4-5: Tier 3).
     */
    public static int getGunnerMaxTier(IColony colony, int buildingLevel) {
        if (buildingLevel >= 4) return 3;
        if (buildingLevel >= 2) return 2;
        return 1;
    }

    public static int getGunnerMaxTier(IColony colony) {
        return getGunnerMaxTier(colony, 1);
    }

    /**
     * Checks if the given citizen (server ICitizenData or client ICitizenDataView) is assigned to the Mage job.
     */
    public static boolean isMageCitizen(ICitizen citizen) {
        if (citizen == null) return false;
        if (citizen instanceof ICitizenData data) {
            if (data.getJob() instanceof JobMage) return true;
            if (data.getJob() != null && data.getJob().getJobRegistryEntry() == ModIronsJobs.MAGE.get()) return true;
        }
        if (citizen instanceof ICitizenDataView dataView) {
            String job = dataView.getJob();
            if (job != null && (job.toLowerCase().contains("mage") || job.equals(ModIronsJobs.MAGE_ID.toString()))) {
                return true;
            }
            if (dataView.getJobView() != null && dataView.getJobView().getEntry() == ModIronsJobs.MAGE.get()) {
                return true;
            }
        }
        return false;
    }

    private ModIronsEquipmentTypes() {}
}
