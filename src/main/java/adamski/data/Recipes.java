package adamski.data;

import adamski.domain.Ingredient;
import adamski.domain.Recipe;
import net.runelite.api.gameval.ItemID;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static adamski.domain.RecipeTag.*;

public final class Recipes {
    private static final Ingredient[] NONE = new Ingredient[0];

    /**
     * Herbs per seed until the player sets their own - also the default of every seed yield setting.
     */
    public static final double DEFAULT_HERB_YIELD = 8.5;

    /**
     * Coral per frag until the player sets their own - also the default of every coral yield setting.
     */
    public static final double DEFAULT_CORAL_YIELD = 25;

    // The following recipe IDs are referenced outside of this class
    public static final int CUT_LEAPING_STURGEON_RECIPE_ID = 137;

    private static final List<Recipe> RECIPES = Arrays.asList(
            // --- degrime -------------------------------------------------
            new Recipe(1, new Ingredient(ItemID.UNIDENTIFIED_GUAM, 1), NONE, new Ingredient(ItemID.GUAM_LEAF, 1), DEGRIME, 2.5f, 3),
            new Recipe(2, new Ingredient(ItemID.UNIDENTIFIED_MARENTILL, 1), NONE, new Ingredient(ItemID.MARENTILL, 1), DEGRIME, 3.8f, 5),
            new Recipe(3, new Ingredient(ItemID.UNIDENTIFIED_TARROMIN, 1), NONE, new Ingredient(ItemID.TARROMIN, 1), DEGRIME, 5f, 11),
            new Recipe(4, new Ingredient(ItemID.UNIDENTIFIED_HARRALANDER, 1), NONE, new Ingredient(ItemID.HARRALANDER, 1), DEGRIME, 6.3f, 20),
            new Recipe(5, new Ingredient(ItemID.UNIDENTIFIED_RANARR, 1), NONE, new Ingredient(ItemID.RANARR_WEED, 1), DEGRIME, 7.5f, 25),
            new Recipe(6, new Ingredient(ItemID.UNIDENTIFIED_TOADFLAX, 1), NONE, new Ingredient(ItemID.TOADFLAX, 1), DEGRIME, 8f, 30),
            new Recipe(7, new Ingredient(ItemID.UNIDENTIFIED_IRIT, 1), NONE, new Ingredient(ItemID.IRIT_LEAF, 1), DEGRIME, 8.8f, 40),
            new Recipe(8, new Ingredient(ItemID.UNIDENTIFIED_AVANTOE, 1), NONE, new Ingredient(ItemID.AVANTOE, 1), DEGRIME, 10f, 48),
            new Recipe(9, new Ingredient(ItemID.UNIDENTIFIED_KWUARM, 1), NONE, new Ingredient(ItemID.KWUARM, 1), DEGRIME, 11.3f, 54),
            new Recipe(10, new Ingredient(ItemID.UNIDENTIFIED_HUASCA, 1), NONE, new Ingredient(ItemID.HUASCA, 1), DEGRIME, 11.8f, 58),
            new Recipe(11, new Ingredient(ItemID.UNIDENTIFIED_SNAPDRAGON, 1), NONE, new Ingredient(ItemID.SNAPDRAGON, 1), DEGRIME, 11.8f, 59),
            new Recipe(12, new Ingredient(ItemID.UNIDENTIFIED_CADANTINE, 1), NONE, new Ingredient(ItemID.CADANTINE, 1), DEGRIME, 12.5f, 65),
            new Recipe(13, new Ingredient(ItemID.UNIDENTIFIED_LANTADYME, 1), NONE, new Ingredient(ItemID.LANTADYME, 1), DEGRIME, 13.1f, 67),
            new Recipe(14, new Ingredient(ItemID.UNIDENTIFIED_DWARF_WEED, 1), NONE, new Ingredient(ItemID.DWARF_WEED, 1), DEGRIME, 13.8f, 70),
            new Recipe(15, new Ingredient(ItemID.UNIDENTIFIED_TORSTOL, 1), NONE, new Ingredient(ItemID.TORSTOL, 1), DEGRIME, 15f, 75),

            // --- unfinished potions --------------------
            new Recipe(16, new Ingredient(ItemID.GUAM_LEAF, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_WATER, 1)},
                    new Ingredient(ItemID.GUAMVIAL, 1), UNF, 0f, 3),
            new Recipe(17, new Ingredient(ItemID.MARENTILL, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_WATER, 1)},
                    new Ingredient(ItemID.MARRENTILLVIAL, 1), UNF, 0f, 5),
            new Recipe(18, new Ingredient(ItemID.TARROMIN, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_WATER, 1)},
                    new Ingredient(ItemID.TARROMINVIAL, 1), UNF, 0f, 12),
            new Recipe(19, new Ingredient(ItemID.HARRALANDER, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_WATER, 1)},
                    new Ingredient(ItemID.HARRALANDERVIAL, 1), UNF, 0f, 22),
            new Recipe(20, new Ingredient(ItemID.RANARR_WEED, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_WATER, 1)},
                    new Ingredient(ItemID.RANARRVIAL, 1), UNF, 0f, 30),
            new Recipe(21, new Ingredient(ItemID.TOADFLAX, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_WATER, 1)},
                    new Ingredient(ItemID.TOADFLAXVIAL, 1), UNF, 0f, 34),
            new Recipe(22, new Ingredient(ItemID.IRIT_LEAF, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_WATER, 1)},
                    new Ingredient(ItemID.IRITVIAL, 1), UNF, 0f, 45),
            new Recipe(23, new Ingredient(ItemID.AVANTOE, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_WATER, 1)},
                    new Ingredient(ItemID.AVANTOEVIAL, 1), UNF, 0f, 50),
            new Recipe(24, new Ingredient(ItemID.KWUARM, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_WATER, 1)},
                    new Ingredient(ItemID.KWUARMVIAL, 1), UNF, 0f, 55),
            new Recipe(25, new Ingredient(ItemID.HUASCA, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_WATER, 1)},
                    new Ingredient(ItemID.HUASCAVIAL, 1), UNF, 0f, 58),
            new Recipe(26, new Ingredient(ItemID.SNAPDRAGON, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_WATER, 1)},
                    new Ingredient(ItemID.SNAPDRAGONVIAL, 1), UNF, 0f, 63),
            new Recipe(27, new Ingredient(ItemID.CADANTINE, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_WATER, 1)},
                    new Ingredient(ItemID.CADANTINEVIAL, 1), UNF, 0f, 66),
            new Recipe(28, new Ingredient(ItemID.LANTADYME, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_WATER, 1)},
                    new Ingredient(ItemID.LANTADYMEVIAL, 1), UNF, 0f, 69),
            new Recipe(29, new Ingredient(ItemID.DWARF_WEED, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_WATER, 1)},
                    new Ingredient(ItemID.DWARFWEEDVIAL, 1), UNF, 0f, 72),
            new Recipe(30, new Ingredient(ItemID.TORSTOL, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_WATER, 1)},
                    new Ingredient(ItemID.TORSTOLVIAL, 1), UNF, 0f, 78),
            new Recipe(31, new Ingredient(ItemID.CADANTINE, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_BLOOD, 1)},
                    new Ingredient(ItemID.CADANTINE_BLOODVIAL, 1), UNF, 0f, 80),
            new Recipe(32, new Ingredient(ItemID.TOADFLAX, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_COCONUT_MILK, 1)},
                    new Ingredient(ItemID.UNFINISHED_ANTIDOTE_, 1), UNF, 0f, 68),
            new Recipe(33, new Ingredient(ItemID.IRIT_LEAF, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_COCONUT_MILK, 1)},
                    new Ingredient(ItemID.UNFINISHED_ANTIDOTE__, 1), UNF, 0f, 79),
            new Recipe(34, new Ingredient(ItemID.VIAL_COCONUT_MILK, 1), new Ingredient[]{new Ingredient(ItemID.CACTUS_SPINE, 1)},
                    new Ingredient(ItemID.UNFINISHED_WEAPON_POISON_, 1), UNF, 0f, 73),
            new Recipe(35, new Ingredient(ItemID.VIAL_COCONUT_MILK, 1), new Ingredient[]{new Ingredient(ItemID.NIGHTSHADE, 1)},
                    new Ingredient(ItemID.UNFINISHED_WEAPON_POISON__, 1), UNF, 0f, 82),
            new Recipe(36, new Ingredient(ItemID.CORAL_ELKHORN, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_WATER, 1)},
                    new Ingredient(ItemID.ELKHORNVIAL, 1), UNF, 0f, 56),
            new Recipe(37, new Ingredient(ItemID.CORAL_PILLAR, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_WATER, 1)},
                    new Ingredient(ItemID.PILLARVIAL, 1), UNF, 0f, 62),
            new Recipe(38, new Ingredient(ItemID.CORAL_UMBRAL, 1), new Ingredient[]{new Ingredient(ItemID.VIAL_WATER, 1)},
                    new Ingredient(ItemID.UMBRALVIAL, 1), UNF, 0f, 89),

            // --- finished potions ----------------------------------------
            new Recipe(39, new Ingredient(ItemID.GUAMVIAL, 1), new Ingredient[]{new Ingredient(ItemID.EYE_OF_NEWT, 1)},
                    new Ingredient(ItemID._1DOSE1ATTACK, 3), POTION, 25f, 3),
            new Recipe(40, new Ingredient(ItemID.MARRENTILLVIAL, 1), new Ingredient[]{new Ingredient(ItemID.UNICORN_HORN_DUST, 1)},
                    new Ingredient(ItemID._1DOSEANTIPOISON, 3), POTION, 37.5f, 5),
            new Recipe(41, new Ingredient(ItemID.TARROMINVIAL, 1), new Ingredient[]{new Ingredient(ItemID.LIMPWURT_ROOT, 1)},
                    new Ingredient(ItemID._1DOSE1STRENGTH, 3), POTION, 50f, 12),
            new Recipe(42, new Ingredient(ItemID.HARRALANDERVIAL, 1), new Ingredient[]{new Ingredient(ItemID.RED_SPIDERS_EGGS, 1)},
                    new Ingredient(ItemID._1DOSESTATRESTORE, 3), POTION, 62.5f, 22),
            new Recipe(43, new Ingredient(ItemID.HARRALANDERVIAL, 1), new Ingredient[]{new Ingredient(ItemID.CHOCOLATE_DUST, 1)},
                    new Ingredient(ItemID._1DOSE1ENERGY, 3), POTION, 67.5f, 26),
            new Recipe(44, new Ingredient(ItemID.RANARRVIAL, 1), new Ingredient[]{new Ingredient(ItemID.WHITE_BERRIES, 1)},
                    new Ingredient(ItemID._1DOSE1DEFENSE, 3), POTION, 75f, 30),
            new Recipe(45, new Ingredient(ItemID.TOADFLAXVIAL, 1), new Ingredient[]{new Ingredient(ItemID.TOADS_LEGS, 1)},
                    new Ingredient(ItemID._1DOSE1AGILITY, 3), POTION, 80f, 34),
            new Recipe(46, new Ingredient(ItemID.HARRALANDERVIAL, 1), new Ingredient[]{new Ingredient(ItemID.GROUND_DESERT_GOAT_HORN, 1)},
                    new Ingredient(ItemID._1DOSECOMBAT, 3), POTION, 84f, 36),
            new Recipe(47, new Ingredient(ItemID.RANARRVIAL, 1), new Ingredient[]{new Ingredient(ItemID.SNAPE_GRASS, 1)},
                    new Ingredient(ItemID._1DOSEPRAYERRESTORE, 3), POTION, 87.5f, 38),
            new Recipe(48, new Ingredient(ItemID.IRITVIAL, 1), new Ingredient[]{new Ingredient(ItemID.EYE_OF_NEWT, 1)},
                    new Ingredient(ItemID._1DOSE2ATTACK, 3), POTION, 100f, 45),
            new Recipe(49, new Ingredient(ItemID.IRITVIAL, 1), new Ingredient[]{new Ingredient(ItemID.UNICORN_HORN_DUST, 1)},
                    new Ingredient(ItemID._1DOSE2ANTIPOISON, 3), POTION, 106.3f, 48),
            new Recipe(50, new Ingredient(ItemID.AVANTOEVIAL, 1), new Ingredient[]{new Ingredient(ItemID.SNAPE_GRASS, 1)},
                    new Ingredient(ItemID._1DOSEFISHERSPOTION, 3), POTION, 112.5f, 50),
            new Recipe(51, new Ingredient(ItemID.AVANTOEVIAL, 1), new Ingredient[]{new Ingredient(ItemID.MORTMYREMUSHROOM, 1)},
                    new Ingredient(ItemID._1DOSE2ENERGY, 3), POTION, 117.5f, 52),
            new Recipe(52, new Ingredient(ItemID.AVANTOEVIAL, 1), new Ingredient[]{new Ingredient(ItemID.HUNTINGBEAST_SABRETEETH_DUST, 1)},
                    new Ingredient(ItemID._1DOSEHUNTING, 3), POTION, 120f, 53),
            new Recipe(53, new Ingredient(ItemID.KWUARMVIAL, 1), new Ingredient[]{new Ingredient(ItemID.LIMPWURT_ROOT, 1)},
                    new Ingredient(ItemID._1DOSE2STRENGTH, 3), POTION, 125f, 55),
            // Weapon poisons have no dose variants
            new Recipe(54, new Ingredient(ItemID.KWUARMVIAL, 1), new Ingredient[]{new Ingredient(ItemID.DRAGON_SCALE_DUST, 1)},
                    new Ingredient(ItemID.WEAPON_POISON, 1), POTION, 137.5f, 60),
            new Recipe(55, new Ingredient(ItemID.SNAPDRAGONVIAL, 1), new Ingredient[]{new Ingredient(ItemID.RED_SPIDERS_EGGS, 1)},
                    new Ingredient(ItemID._1DOSE2RESTORE, 3), POTION, 142.5f, 63),
            new Recipe(56, new Ingredient(ItemID.CADANTINEVIAL, 1), new Ingredient[]{new Ingredient(ItemID.WHITE_BERRIES, 1)},
                    new Ingredient(ItemID._1DOSE2DEFENSE, 3), POTION, 150f, 66),
            new Recipe(57, new Ingredient(ItemID.LANTADYMEVIAL, 1), new Ingredient[]{new Ingredient(ItemID.DRAGON_SCALE_DUST, 1)},
                    new Ingredient(ItemID._1DOSE1ANTIDRAGON, 3), POTION, 157.5f, 69),
            new Recipe(58, new Ingredient(ItemID.DWARFWEEDVIAL, 1), new Ingredient[]{new Ingredient(ItemID.WINE_OF_ZAMORAK, 1)},
                    new Ingredient(ItemID._1DOSERANGERSPOTION, 3), POTION, 162.5f, 72),
            new Recipe(59, new Ingredient(ItemID.LANTADYMEVIAL, 1), new Ingredient[]{new Ingredient(ItemID.CACTUS_POTATO, 1)},
                    new Ingredient(ItemID._1DOSE1MAGIC, 3), POTION, 172.5f, 76),
            new Recipe(60, new Ingredient(ItemID.TORSTOLVIAL, 1), new Ingredient[]{new Ingredient(ItemID.JANGERBERRIES, 1)},
                    new Ingredient(ItemID._1DOSEPOTIONOFZAMORAK, 3), POTION, 175f, 78),
            new Recipe(61, new Ingredient(ItemID.TOADFLAXVIAL, 1), new Ingredient[]{new Ingredient(ItemID.CRUSHED_BIRD_NEST, 1)},
                    new Ingredient(ItemID._1DOSEPOTIONOFSARADOMIN, 3), POTION, 180f, 81),
            new Recipe(62, new Ingredient(ItemID.DWARFWEEDVIAL, 1), new Ingredient[]{new Ingredient(ItemID.NIHIL_DUST, 1)},
                    new Ingredient(ItemID._1DOSEANCIENTBREW, 3), POTION, 190f, 85),
            new Recipe(63, new Ingredient(ItemID.DWARFWEEDVIAL, 1), new Ingredient[]{new Ingredient(ItemID.LILY_OF_THE_SANDS, 1)},
                    new Ingredient(ItemID._1DOSESTATRENEWAL, 3), POTION, 200f, 88),
            new Recipe(64, new Ingredient(ItemID.CADANTINE_BLOODVIAL, 1), new Ingredient[]{new Ingredient(ItemID.WINE_OF_ZAMORAK, 1)},
                    new Ingredient(ItemID._1DOSEBASTION, 3), POTION, 155f, 80),
            new Recipe(65, new Ingredient(ItemID.CADANTINE_BLOODVIAL, 1), new Ingredient[]{new Ingredient(ItemID.CACTUS_POTATO, 1)},
                    new Ingredient(ItemID._1DOSEBATTLEMAGE, 3), POTION, 155f, 80),
            new Recipe(66, new Ingredient(ItemID.UNFINISHED_ANTIDOTE_, 1), new Ingredient[]{new Ingredient(ItemID.YEW_ROOTS, 1)},
                    new Ingredient(ItemID.ANTIDOTE_1, 4), POTION, 155f, 68),
            new Recipe(67, new Ingredient(ItemID.UNFINISHED_ANTIDOTE__, 1), new Ingredient[]{new Ingredient(ItemID.MAGIC_ROOTS, 1)},
                    new Ingredient(ItemID.ANTIDOTE__1, 4), POTION, 177.5f, 79),
            new Recipe(68, new Ingredient(ItemID.UNFINISHED_WEAPON_POISON_, 1), new Ingredient[]{new Ingredient(ItemID.RED_SPIDERS_EGGS, 1)},
                    new Ingredient(ItemID.WEAPON_POISON_, 1), POTION, 190f, 73),
            new Recipe(69, new Ingredient(ItemID.UNFINISHED_WEAPON_POISON__, 1), new Ingredient[]{new Ingredient(ItemID.POISONIVY_BERRIES, 1)},
                    new Ingredient(ItemID.WEAPON_POISON__, 1), POTION, 190f, 82),
            new Recipe(70, new Ingredient(ItemID.HARRALANDERVIAL, 1), new Ingredient[]{new Ingredient(ItemID.ALDARIUM, 1)},
                    new Ingredient(ItemID._1DOSEGOADING, 3), POTION, 132f, 54),
            new Recipe(71, new Ingredient(ItemID.HUASCAVIAL, 1), new Ingredient[]{new Ingredient(ItemID.ALDARIUM, 1)},
                    new Ingredient(ItemID._1DOSE1PRAYER_REGENERATION, 3), POTION, 132f, 58),
            new Recipe(72, new Ingredient(ItemID.TARROMINVIAL, 1), new Ingredient[]{new Ingredient(ItemID.ASHES, 1)},
                    new Ingredient(ItemID.MORT_SERUM1, 3), POTION, 50f, 15),
            new Recipe(73, new Ingredient(ItemID.HARRALANDERVIAL, 1), new Ingredient[]{new Ingredient(ItemID.FOSSIL_VOLCANIC_ASH, 1)},
                    new Ingredient(ItemID.SUPERCOMPOST_POTION_1, 3), POTION, 60f, 22),
            new Recipe(74, new Ingredient(ItemID._1DOSESTATRESTORE, 3),
                    new Ingredient[]{new Ingredient(ItemID.GARLIC, 1), new Ingredient(ItemID.SILVER_DUST, 1)},
                    new Ingredient(ItemID.BURGH_GUTHIX_BALANCE_1, 3), POTION, 50f, 22),
            new Recipe(75, new Ingredient(ItemID.PILLARVIAL, 1), new Ingredient[]{new Ingredient(ItemID.HADDOCK_EYE, 1)},
                    new Ingredient(ItemID._1DOSE2FISHERSPOTION, 3), POTION, 140.5f, 62),
            new Recipe(76, new Ingredient(ItemID.PILLARVIAL, 1), new Ingredient[]{new Ingredient(ItemID.CRAB_PASTE, 1)},
                    new Ingredient(ItemID._1DOSE2HUNTING, 3), POTION, 154f, 67),
            new Recipe(77, new Ingredient(ItemID.UMBRALVIAL, 1), new Ingredient[]{new Ingredient(ItemID.RAINBOW_CRAB_PASTE, 1)},
                    new Ingredient(ItemID._1DOSEARMADYLBREW, 3), POTION, 205f, 89),
            new Recipe(78, new Ingredient(ItemID.ELKHORNVIAL, 1), new Ingredient[]{new Ingredient(ItemID.SQUID_PASTE, 1)},
                    new Ingredient(ItemID.HAEMOSTATIC_POULTICE, 1), MISC, 27f, 56),
            new Recipe(79, new Ingredient(ItemID.HAEMOSTATIC_POULTICE, 1), new Ingredient[]{new Ingredient(ItemID.COTTON_YARN, 1)},
                    new Ingredient(ItemID._1DOSEHAEMOSTATICDRESSING, 3), MISC, 100f, 56),
            new Recipe(80, new Ingredient(ItemID.TORSTOLVIAL, 1), new Ingredient[]{new Ingredient(ItemID.DEMONIC_TALLOW, 1)},
                    new Ingredient(ItemID._1DOSESURGE, 3), POTION, 185f, 81),
            new Recipe(81, new Ingredient(ItemID.TORSTOL, 1),
                    new Ingredient[]{new Ingredient(ItemID._1DOSE2ATTACK, 4), new Ingredient(ItemID._1DOSE2STRENGTH, 4), new Ingredient(ItemID._1DOSE2DEFENSE, 4)},
                    new Ingredient(ItemID._1DOSE2COMBAT, 4), POTION, 150f, 90),
            new Recipe(82, new Ingredient(ItemID.TORSTOLVIAL, 1),
                    new Ingredient[]{new Ingredient(ItemID._1DOSE2ATTACK, 4), new Ingredient(ItemID._1DOSE2STRENGTH, 4), new Ingredient(ItemID._1DOSE2DEFENSE, 4)},
                    new Ingredient(ItemID._1DOSE2COMBAT, 4), POTION, 150f, 90),
            new Recipe(83, new Ingredient(ItemID._1DOSE1ANTIDRAGON, 4), new Ingredient[]{new Ingredient(ItemID.CRUSHED_DRAGON_BONES, 1)},
                    new Ingredient(ItemID._1DOSE3ANTIDRAGON, 4), POTION, 130f, 92),
            new Recipe(84, new Ingredient(ItemID.SNAKE_WEED, 1),
                    new Ingredient[]{new Ingredient(ItemID._1DOSE2RESTORE, 4), new Ingredient(ItemID.UNICORN_HORN_DUST, 1), new Ingredient(ItemID.NAIL_BEAST_NAIL, 1)},
                    new Ingredient(ItemID.SANFEW_SALVE_1_DOSE, 4), POTION, 192f, 65),
            new Recipe(85, new Ingredient(ItemID.TORSTOL, 1), new Ingredient[]{new Ingredient(ItemID.ANTIVENOM1, 4)},
                    new Ingredient(ItemID.ANTIVENOM_1, 4), POTION, 125f, 94),
            // r86, torstol unf -> anti-venom+, is left out on purpose. With it, a torstol row and a
            // torstol unf row could both reach anti-venom+ and carry on to r91 together, sharing a
            // recipe and splitting one item's step between them. Banked unf vials still make super
            // combat, which is worth more. See HerbloreRecipesTest.whereTwoRoutesMeetNothingFollows.
            new Recipe(87, new Ingredient(ItemID._1DOSE2ENERGY, 1), new Ingredient[]{new Ingredient(ItemID.AMYLASE, 1)},
                    new Ingredient(ItemID._1DOSESTAMINA, 1), POTION, 25.5f, 77),
            new Recipe(88, new Ingredient(ItemID._1DOSE2ENERGY, 1), new Ingredient[]{new Ingredient(ItemID.YELLOW_FIN, 1)},
                    new Ingredient(ItemID._1DOSE3ENERGY, 1), POTION, 21f, 66),
            new Recipe(89, new Ingredient(ItemID._1DOSESTAMINA, 1), new Ingredient[]{new Ingredient(ItemID.MARLIN_SCALES, 1)},
                    new Ingredient(ItemID._1DOSE2STAMINA, 1), POTION, 27.5f, 85),
            new Recipe(90, new Ingredient(ItemID.ANTIDOTE__1, 1), new Ingredient[]{new Ingredient(ItemID.SNAKEBOSS_SCALE, 5)},
                    new Ingredient(ItemID.ANTIVENOM1, 1), POTION, 30f, 87),
            new Recipe(91, new Ingredient(ItemID.ANTIVENOM_1, 1), new Ingredient[]{new Ingredient(ItemID.ARAXYTE_VENOM_SACK, 1)},
                    new Ingredient(ItemID.EXTENDED_ANTIVENOM_1, 1), POTION, 20f, 94),
            new Recipe(92, new Ingredient(ItemID._1DOSE1ANTIDRAGON, 1), new Ingredient[]{new Ingredient(ItemID.LAVA_SHARD, 1)},
                    new Ingredient(ItemID._1DOSE2ANTIDRAGON, 1), POTION, 27.5f, 84),
            new Recipe(93, new Ingredient(ItemID._1DOSE3ANTIDRAGON, 1), new Ingredient[]{new Ingredient(ItemID.LAVA_SHARD, 1)},
                    new Ingredient(ItemID._1DOSE4ANTIDRAGON, 1), POTION, 40f, 98),
            new Recipe(136, new Ingredient(ItemID._1DOSE2ANTIDRAGON, 4), new Ingredient[]{new Ingredient(ItemID.CRUSHED_DRAGON_BONES, 1)},
                    new Ingredient(ItemID._1DOSE4ANTIDRAGON, 4), POTION, 180f, 98),
            new Recipe(94, new Ingredient(ItemID._1DOSEANCIENTBREW, 1), new Ingredient[]{new Ingredient(ItemID.ANCIENT_ESSENCE, 20)},
                    new Ingredient(ItemID._1DOSEFORGOTTENBREW, 1), POTION, 36f, 91),

            // --- caviar mixes --------------------------------------------
            new Recipe(95, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSE1ENERGY, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSE1ENERGY, 2), CAVIAR, 23f, 29),
            new Recipe(96, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSE1DEFENSE, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSE1DEFENSE, 2), CAVIAR, 25f, 33),
            new Recipe(97, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSE1AGILITY, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSE1AGILITY, 2), CAVIAR, 27f, 37),
            new Recipe(98, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSECOMBAT, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSECOMBAT, 2), CAVIAR, 28f, 40),
            new Recipe(99, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSEPRAYERRESTORE, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSEPRAYERRESTORE, 2), CAVIAR, 29f, 42),
            new Recipe(100, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSE2ATTACK, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSE2ATTACK, 2), CAVIAR, 33f, 47),
            new Recipe(101, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSE2ANTIPOISON, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSE2ANTIPOISON, 2), CAVIAR, 35f, 51),
            new Recipe(102, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSEFISHERSPOTION, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSEFISHERSPOTION, 2), CAVIAR, 38f, 53),
            new Recipe(103, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSE2ENERGY, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSE2ENERGY, 2), CAVIAR, 39f, 56),
            new Recipe(104, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSEHUNTING, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSE1HUNTING, 2), CAVIAR, 40f, 58),
            new Recipe(105, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSE2STRENGTH, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSE2STRENGTH, 2), CAVIAR, 42f, 59),
            new Recipe(106, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSE2RESTORE, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSE2RESTORE, 2), CAVIAR, 48f, 67),
            new Recipe(107, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSE2DEFENSE, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSE2DEFENSE, 2), CAVIAR, 50f, 71),
            new Recipe(108, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID.ANTIDOTE_1, 2)},
                    new Ingredient(ItemID.BRUTAL_ANTIDOTE_1, 2), CAVIAR, 52f, 74),
            new Recipe(109, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSE1ANTIDRAGON, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSE1ANTIDRAGON, 2), CAVIAR, 53f, 75),
            new Recipe(110, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSERANGERSPOTION, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSERANGERSPOTION, 2), CAVIAR, 54f, 80),
            new Recipe(111, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSE1MAGIC, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSE1MAGIC, 2), CAVIAR, 57f, 83),
            new Recipe(112, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSEPOTIONOFZAMORAK, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSEPOTIONOFZAMORAK, 2), CAVIAR, 58f, 85),
            new Recipe(113, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSESTAMINA, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSESTAMINA, 2), CAVIAR, 60f, 86),
            new Recipe(114, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSE2ANTIDRAGON, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSE2ANTIDRAGON, 2), CAVIAR, 61f, 91),
            new Recipe(115, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSEANCIENTBREW, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSEANCIENTBREW, 2), CAVIAR, 63f, 92),
            new Recipe(116, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSE3ANTIDRAGON, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSE3ANTIDRAGON, 2), CAVIAR, 70f, 98),
            new Recipe(117, new Ingredient(ItemID.BRUT_CAVIAR, 1), new Ingredient[]{new Ingredient(ItemID._1DOSE4ANTIDRAGON, 2)},
                    new Ingredient(ItemID.BRUTAL_1DOSE4ANTIDRAGON, 2), CAVIAR, 78f, 99),

            // --- seeds -> grimy herbs ------------------------------------
            new Recipe(118, new Ingredient(ItemID.GUAM_SEED, 1), NONE, new Ingredient(ItemID.UNIDENTIFIED_GUAM, DEFAULT_HERB_YIELD), SEED, 0f, 0),
            new Recipe(119, new Ingredient(ItemID.MARRENTILL_SEED, 1), NONE, new Ingredient(ItemID.UNIDENTIFIED_MARENTILL, DEFAULT_HERB_YIELD), SEED, 0f, 0),
            new Recipe(120, new Ingredient(ItemID.TARROMIN_SEED, 1), NONE, new Ingredient(ItemID.UNIDENTIFIED_TARROMIN, DEFAULT_HERB_YIELD), SEED, 0f, 0),
            new Recipe(121, new Ingredient(ItemID.HARRALANDER_SEED, 1), NONE, new Ingredient(ItemID.UNIDENTIFIED_HARRALANDER, DEFAULT_HERB_YIELD), SEED, 0f, 0),
            new Recipe(122, new Ingredient(ItemID.RANARR_SEED, 1), NONE, new Ingredient(ItemID.UNIDENTIFIED_RANARR, DEFAULT_HERB_YIELD), SEED, 0f, 0),
            new Recipe(123, new Ingredient(ItemID.TOADFLAX_SEED, 1), NONE, new Ingredient(ItemID.UNIDENTIFIED_TOADFLAX, DEFAULT_HERB_YIELD), SEED, 0f, 0),
            new Recipe(124, new Ingredient(ItemID.IRIT_SEED, 1), NONE, new Ingredient(ItemID.UNIDENTIFIED_IRIT, DEFAULT_HERB_YIELD), SEED, 0f, 0),
            new Recipe(125, new Ingredient(ItemID.AVANTOE_SEED, 1), NONE, new Ingredient(ItemID.UNIDENTIFIED_AVANTOE, DEFAULT_HERB_YIELD), SEED, 0f, 0),
            new Recipe(126, new Ingredient(ItemID.KWUARM_SEED, 1), NONE, new Ingredient(ItemID.UNIDENTIFIED_KWUARM, DEFAULT_HERB_YIELD), SEED, 0f, 0),
            new Recipe(127, new Ingredient(ItemID.HUASCA_SEED, 1), NONE, new Ingredient(ItemID.UNIDENTIFIED_HUASCA, DEFAULT_HERB_YIELD), SEED, 0f, 0),
            new Recipe(128, new Ingredient(ItemID.SNAPDRAGON_SEED, 1), NONE, new Ingredient(ItemID.UNIDENTIFIED_SNAPDRAGON, DEFAULT_HERB_YIELD), SEED, 0f, 0),
            new Recipe(129, new Ingredient(ItemID.CADANTINE_SEED, 1), NONE, new Ingredient(ItemID.UNIDENTIFIED_CADANTINE, DEFAULT_HERB_YIELD), SEED, 0f, 0),
            new Recipe(130, new Ingredient(ItemID.LANTADYME_SEED, 1), NONE, new Ingredient(ItemID.UNIDENTIFIED_LANTADYME, DEFAULT_HERB_YIELD), SEED, 0f, 0),
            new Recipe(131, new Ingredient(ItemID.DWARF_WEED_SEED, 1), NONE, new Ingredient(ItemID.UNIDENTIFIED_DWARF_WEED, DEFAULT_HERB_YIELD), SEED, 0f, 0),
            new Recipe(132, new Ingredient(ItemID.TORSTOL_SEED, 1), NONE, new Ingredient(ItemID.UNIDENTIFIED_TORSTOL, DEFAULT_HERB_YIELD), SEED, 0f, 0),

            // --- frags -> coral -------------------------------------------------
            new Recipe(133, new Ingredient(ItemID.CORAL_ELKHORN_FRAG, 1), NONE, new Ingredient(ItemID.CORAL_ELKHORN, DEFAULT_CORAL_YIELD), SEED, 0f, 0),
            new Recipe(134, new Ingredient(ItemID.CORAL_PILLAR_FRAG, 1), NONE, new Ingredient(ItemID.CORAL_PILLAR, DEFAULT_CORAL_YIELD), SEED, 0f, 0),
            new Recipe(135, new Ingredient(ItemID.CORAL_UMBRAL_FRAG, 1), NONE, new Ingredient(ItemID.CORAL_UMBRAL, DEFAULT_CORAL_YIELD), SEED, 0f, 0),

            // --- leaping sturgeon -> caviar ------------------------------
            // Always succeeds from 80 Cooking; below that, the success rate setting is its yield
            new Recipe(CUT_LEAPING_STURGEON_RECIPE_ID, new Ingredient(ItemID.BRUT_STURGEON, 1), NONE, new Ingredient(ItemID.BRUT_CAVIAR, 1), MISC, 0f, 0)
    );

    /**
     * Every item id any recipe mentions - primaries, secondaries, outputs
     */
    private static final Set<Integer> RELEVANT_ITEM_IDS = RECIPES.stream()
            .flatMap(Recipes::getItemIdsForRecipe)
            .collect(Collectors.toSet());

    private static final Set<Integer> SEED_ITEM_IDS = RECIPES.stream()
            .filter(recipe -> recipe.getTag() == SEED)
            .map(recipe -> recipe.getPrimary().getItemId())
            .collect(Collectors.toSet());

    private Recipes() {
    }

    public static List<Recipe> all() {
        return Collections.unmodifiableList(RECIPES);
    }

    /**
     * @return the recipe growing this seed - the one whose yield the seed's setting overrides
     */
    public static int seedRecipeIdOf(int seedItemId) {
        return RECIPES.stream()
                .filter(recipe -> recipe.getTag() == SEED && recipe.getPrimary().getItemId() == seedItemId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("no recipe grows item " + seedItemId))
                .getId();
    }

    public static boolean isSeed(int itemId) {
        return SEED_ITEM_IDS.contains(itemId);
    }

    public static boolean isRelevantItem(int itemId) {
        return RELEVANT_ITEM_IDS.contains(itemId);
    }

    private static Stream<Integer> getItemIdsForRecipe(Recipe recipe) {
        return Stream.concat(
                Stream.of(recipe.getPrimary().getItemId(), recipe.getOutput().getItemId()),
                recipe.getSecondaries().stream().map(Ingredient::getItemId));
    }
}
