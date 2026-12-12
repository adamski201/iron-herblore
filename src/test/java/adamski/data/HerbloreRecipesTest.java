package adamski.data;

import adamski.domain.route.RecipeGraph;
import adamski.domain.Recipe;
import adamski.domain.RecipeTag;
import adamski.domain.result.RecipeModifiers;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class HerbloreRecipesTest {
    /**
     * Every item with a yield setting - the herb seeds and coral frags.
     */
    private static final List<Integer> SEEDS_WITH_A_YIELD_SETTING = List.of(ItemID.GUAM_SEED,
            ItemID.MARRENTILL_SEED, ItemID.TARROMIN_SEED, ItemID.HARRALANDER_SEED, ItemID.RANARR_SEED,
            ItemID.TOADFLAX_SEED, ItemID.IRIT_SEED, ItemID.AVANTOE_SEED, ItemID.KWUARM_SEED,
            ItemID.HUASCA_SEED, ItemID.SNAPDRAGON_SEED, ItemID.CADANTINE_SEED, ItemID.LANTADYME_SEED,
            ItemID.DWARF_WEED_SEED, ItemID.TORSTOL_SEED,
            ItemID.CORAL_ELKHORN_FRAG, ItemID.CORAL_PILLAR_FRAG, ItemID.CORAL_UMBRAL_FRAG);

    /**
     * Each seed's and frag's yield setting is turned into an override on its recipe, and one no
     * recipe grows would throw on every calculation.
     */
    @Test
    public void everySeedWithAYieldSettingIsGrownByARecipe() {
        for (int seed : SEEDS_WITH_A_YIELD_SETTING) {
            Recipes.seedRecipeIdOf(seed);
        }
    }

    /**
     * "Count seeds and frags" drops exactly these. A leaping sturgeon is cut, not grown, so it
     * needs no farming run and must stay - it counts as caviar.
     */
    @Test
    public void theSeedsAreExactlyThoseWithAYieldSetting() {
        final Set<Integer> seeds = Recipes.all().stream()
                .map(recipe -> recipe.getPrimary().getItemId())
                .filter(Recipes::isSeed)
                .collect(Collectors.toSet());

        assertEquals(Set.copyOf(SEEDS_WITH_A_YIELD_SETTING), seeds);
        assertFalse(Recipes.isSeed(ItemID.BRUT_STURGEON));
    }

    @Test
    public void relevantItemsCoversEveryRole() {
        // primary, output and secondary respectively
        assertTrue(Recipes.isRelevantItem(ItemID.UNIDENTIFIED_RANARR));
        assertTrue(Recipes.isRelevantItem(ItemID.RANARRVIAL));
        assertTrue(Recipes.isRelevantItem(ItemID.SNAPE_GRASS));
    }

    @Test
    public void relevantItemsAreOneDoseOnly() {
        assertTrue(Recipes.isRelevantItem(ItemID._1DOSE2ATTACK));
        assertFalse(Recipes.isRelevantItem(ItemID._4DOSE2ATTACK));
    }

    @Test
    public void unrelatedItemsAreFiltered() {
        assertFalse(Recipes.isRelevantItem(ItemID.COINS));
        assertFalse(Recipes.isRelevantItem(ItemID.ABYSSAL_WHIP));
    }

    /**
     * Saved choices store recipe ids, so a duplicate would make one choice mean two recipes. Ids
     * must also never be renumbered - nothing here can catch that, so it is on whoever edits the
     * table.
     */
    @Test
    public void everyRecipeIdIsUnique() {
        final Set<Integer> seen = new HashSet<>();

        final List<Recipe> everyRecipe = new ArrayList<>(Recipes.all());
        everyRecipe.addAll(CaviarMixes.all());
        for (Recipe recipe : everyRecipe) {
            assertTrue("recipe id " + recipe.getId() + " is used twice", seen.add(recipe.getId()));
        }
    }

    /**
     * Levels are game facts from the wiki, filled in for every Herblore recipe so anything that
     * comes to read them can trust a 0. Only growing is not Herblore, and stays at 0.
     */
    @Test
    public void everyHerbloreRecipeHasALevel() {
        final List<Recipe> everyRecipe = new ArrayList<>(Recipes.all());
        everyRecipe.addAll(CaviarMixes.all());
        for (Recipe recipe : everyRecipe) {
            final boolean herblore = recipe.getTag() != RecipeTag.SEED;

            assertEquals("recipe " + recipe.getId() + (herblore ? " has no level" : " is not Herblore"),
                    herblore, recipe.getLevel() > 0);
        }
    }

    /**
     * Picking a product names a route, unless two recipes turn the same item into the same thing.
     * Then only the secondaries differ and the picker has no way to ask which you meant.
     */
    @Test
    public void noTwoRecipesShareAPrimaryAndOutput() {
        final Map<String, List<Integer>> byPrimaryAndOutput = new LinkedHashMap<>();

        for (Recipe recipe : Recipes.all()) {
            final String pair = recipe.getPrimary().getItemId() + " -> " + recipe.getOutput().getItemId();
            byPrimaryAndOutput.computeIfAbsent(pair, k -> new ArrayList<>()).add(recipe.getId());
        }

        byPrimaryAndOutput.forEach((pair, recipeIds) -> assertEquals(
                "recipes " + recipeIds + " all turn " + pair, 1, recipeIds.size()));
    }

    /**
     * Two routes may only meet at a dead end. Super antifire and extended antifire both make
     * extended super antifire, and torstol and torstol unf both make super combat - but nothing
     * consumes either, so no recipe sits on two rows. One that did would be counted on both, and
     * the item where they met would hold a single step for two rows that each chose it.
     * <p>
     * This covers routes where one primary can become the other, too. Torstol becomes torstol unf,
     * but a row taking torstol straight to a product leaves banked unf vials to root a row of
     * their own, which is why r86 is left out of the table.
     */
    @Test
    public void whereTwoRoutesMeetNothingFollows() {
        final RecipeGraph graph = new RecipeGraph(Recipes.all());

        final Map<Integer, List<Integer>> producerIdsByItemId = new LinkedHashMap<>();
        for (Recipe recipe : Recipes.all()) {
            producerIdsByItemId.computeIfAbsent(recipe.getOutput().getItemId(), k -> new ArrayList<>())
                    .add(recipe.getId());
        }

        producerIdsByItemId.forEach((itemId, producerIds) -> {
            if (producerIds.size() < 2) return;

            assertTrue("item " + itemId + " is made by " + producerIds + " and feeds "
                    + graph.recipeOptionsFor(itemId), graph.recipeOptionsFor(itemId).isEmpty());
        });
    }

    /**
     * Picking a product writes the shortest route to it, and a longer route cannot be picked unless
     * it is already the default. That only loses nothing while every route to a product is worth the
     * same xp - torstol to super combat direct, or by way of the unf vial, is 150 either way.
     */
    @Test
    public void everyRouteToAProductIsWorthTheSameXp() {
        assertEveryRouteToAProductIsWorthTheSameXp(Recipes.all());
    }

    /**
     * The goggles save torstol on one route to super combat and the unf vial on the other, so both
     * gain alike. Saving on only one would make the longer route worth more.
     */
    @Test
    public void everyRouteToAProductIsWorthTheSameXpWithPrescriptionGoggles() {
        assertEveryRouteToAProductIsWorthTheSameXp(Recipes.all().stream()
                .map(RecipeModifiers.inputScaling(PrescriptionGoggles.savedItemsByRecipeId(),
                        1 - PrescriptionGoggles.SAVE_CHANCE))
                .collect(Collectors.toList()));
    }

    private static void assertEveryRouteToAProductIsWorthTheSameXp(List<Recipe> recipes) {
        final RecipeGraph graph = new RecipeGraph(recipes);

        for (int from : everyItemInTheTable()) {
            final Map<Integer, Map<List<Integer>, Double>> xpByRouteByProduct = new LinkedHashMap<>();
            walkEveryRoute(graph, from, 1, 0, new ArrayList<>(), xpByRouteByProduct);

            xpByRouteByProduct.forEach((product, xpByRoute) -> {
                final double first = xpByRoute.values().iterator().next();

                for (double xp : xpByRoute.values()) {
                    assertEquals("item " + from + " reaches " + product + " by routes worth " + xpByRoute,
                            first, xp, 1e-6);
                }
            });
        }
    }

    /**
     * Records the xp of every route out of an item, per one of that item. The table is acyclic, as
     * RecipeGraph enforces, so this terminates.
     */
    private static void walkEveryRoute(RecipeGraph graph, int item, double held, double xp, List<Integer> route,
                                       Map<Integer, Map<List<Integer>, Double>> xpByRouteByProduct) {
        for (Recipe recipe : graph.recipeOptionsFor(item)) {
            final double runs = held / recipe.getPrimary().getQuantity();
            final double xpSoFar = xp + runs * recipe.getXp();
            final int output = recipe.getOutput().getItemId();

            final List<Integer> next = new ArrayList<>(route);
            next.add(recipe.getId());

            xpByRouteByProduct.computeIfAbsent(output, k -> new LinkedHashMap<>()).put(next, xpSoFar);
            walkEveryRoute(graph, output, runs * recipe.getOutput().getQuantity(), xpSoFar, next, xpByRouteByProduct);
        }
    }

    private static Set<Integer> everyItemInTheTable() {
        final Set<Integer> items = new LinkedHashSet<>();

        for (Recipe recipe : Recipes.all()) {
            items.add(recipe.getPrimary().getItemId());
            items.add(recipe.getOutput().getItemId());
        }

        return items;
    }
}
