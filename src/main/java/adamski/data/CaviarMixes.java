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

import static adamski.domain.RecipeTag.CAVIAR;

public final class CaviarMixes {
    public static final int CAVIAR_ITEM_ID = ItemID.BRUT_CAVIAR;
    public static final int STURGEON_ITEM_ID = ItemID.BRUT_STURGEON;

    private static final List<Recipe> MIXES = Arrays.asList(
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
                    new Ingredient(ItemID.BRUTAL_1DOSE4ANTIDRAGON, 2), CAVIAR, 78f, 99)
    );

    private static final Set<Integer> RECIPE_IDS = MIXES.stream()
            .map(Recipe::getId)
            .collect(Collectors.toSet());

    /**
     * Caviar, sturgeon, and every mix's potion and product.
     */
    private static final Set<Integer> RELEVANT_ITEM_IDS = Stream.concat(
                    Stream.of(CAVIAR_ITEM_ID, STURGEON_ITEM_ID),
                    MIXES.stream().flatMap(mix -> Stream.concat(
                            Stream.of(mix.getOutput().getItemId()),
                            mix.getSecondaries().stream().map(Ingredient::getItemId))))
            .collect(Collectors.toSet());

    private CaviarMixes() {
    }

    /**
     * @return every mix, by level
     */
    public static List<Recipe> all() {
        return Collections.unmodifiableList(MIXES);
    }

    public static boolean isMix(int recipeId) {
        return RECIPE_IDS.contains(recipeId);
    }

    public static boolean isRelevantItem(int itemId) {
        return RELEVANT_ITEM_IDS.contains(itemId);
    }
}
