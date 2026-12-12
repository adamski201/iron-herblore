package adamski.domain.caviar;

import adamski.domain.Ingredient;
import adamski.domain.ItemQuantities;
import adamski.domain.Recipe;
import adamski.domain.RecipeTag;
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CaviarAllocatorTest {
    private static final double DELTA = 1e-9;

    private static final int CAVIAR = 1;
    private static final int ENERGY = 10;
    private static final int PRAYER = 20;

    // 1 caviar + 2 doses -> 2 doses of mix
    private static final Recipe ENERGY_MIX = mix(95, ENERGY, 100, 23f, 29);
    private static final Recipe PRAYER_MIX = mix(99, PRAYER, 200, 29f, 42);
    // a second mix on the same potion, to see the list share it
    private static final Recipe OTHER_ENERGY_MIX = mix(103, ENERGY, 300, 39f, 56);

    private static final List<Recipe> EVERY_MIX = List.of(OTHER_ENERGY_MIX, ENERGY_MIX, PRAYER_MIX);

    @Test
    public void anEmptyListMakesNothingAndLeavesEveryCaviar() {
        final CaviarResult result = allocate(10, 0, List.of(), potions(ENERGY, 100));

        assertEquals(0, result.getXp(), DELTA);
        assertEquals(10, result.getCaviarLeft(), DELTA);
        assertTrue(result.getMixResults().isEmpty());
    }

    @Test
    public void theFirstMixTakesAsMuchAsItsPotionAllows() {
        // 6 doses make 3 mixes; 7 of 10 caviar are left over for the next
        final CaviarResult result = allocate(10, 0, List.of(ENERGY_MIX, PRAYER_MIX),
                potions(ENERGY, 6, PRAYER, 100));

        final CaviarMixResult energy = result.getMixResults().get(0);
        assertEquals(3, energy.getRuns(), DELTA);
        assertEquals(69, energy.getXp(), DELTA);
        assertTrue(energy.isLimitedByPotion());

        final CaviarMixResult prayer = result.getMixResults().get(1);
        assertEquals(7, prayer.getRuns(), DELTA);
        assertFalse(prayer.isLimitedByPotion());

        assertEquals(69 + 7 * 29, result.getXp(), DELTA);
        assertEquals(0, result.getCaviarLeft(), DELTA);
    }

    @Test
    public void caviarRunningOutLeavesTheMixesBelowWithNothing() {
        final CaviarResult result = allocate(4, 0, List.of(ENERGY_MIX, PRAYER_MIX),
                potions(ENERGY, 100, PRAYER, 100));

        assertEquals(4, result.getMixResults().get(0).getRuns(), DELTA);
        assertEquals(0, result.getMixResults().get(1).getRuns(), DELTA);
        assertEquals(2, result.getMixResults().size()); // still listed, so its line can show it
    }

    @Test
    public void theOrderDecidesWhichMixGetsTheCaviar() {
        final ItemQuantities potions = potions(ENERGY, 100, PRAYER, 100);

        assertEquals(4 * 23, allocate(4, 0, List.of(ENERGY_MIX, PRAYER_MIX), potions).getXp(), DELTA);
        assertEquals(4 * 29, allocate(4, 0, List.of(PRAYER_MIX, ENERGY_MIX), potions).getXp(), DELTA);
    }

    @Test
    public void mixesOnOnePotionShareWhatIsLeftOfIt() {
        final CaviarResult result = allocate(100, 0, List.of(ENERGY_MIX, OTHER_ENERGY_MIX), potions(ENERGY, 10));

        assertEquals(5, result.getMixResults().get(0).getRuns(), DELTA);
        assertEquals(0, result.getMixResults().get(1).getRuns(), DELTA);
        assertEquals(0, result.getMixResults().get(1).getPotionDosesAvailable(), DELTA);
        assertEquals(10, result.getMixResults().get(0).getPotionDosesUsed(), DELTA);
    }

    @Test
    public void runsAreFractional() {
        // 5 doses are two and a half mixes
        final CaviarResult result = allocate(10, 0, List.of(ENERGY_MIX), potions(ENERGY, 5));

        assertEquals(2.5, result.getMixResults().get(0).getRuns(), DELTA);
        assertEquals(7.5, result.getCaviarLeft(), DELTA);
    }

    @Test
    public void sturgeonCountsAsTheCaviarItCutsInto() {
        final CaviarResult result = allocate(2, 3, List.of(ENERGY_MIX), potions(ENERGY, 100));

        assertEquals(5, result.getMixResults().get(0).getRuns(), DELTA);
        assertEquals(5, result.caviarAvailable(), DELTA);
        assertEquals(3, result.getCaviarFromSturgeon(), DELTA);
    }

    @Test
    public void aShortfallTheRowsLeaveIsNoPotionAtAll() {
        final CaviarResult result = allocate(10, 0, List.of(ENERGY_MIX), potions(ENERGY, -20));

        assertEquals(0, result.getMixResults().get(0).getRuns(), DELTA);
        assertEquals(0, result.getMixResults().get(0).getPotionDosesAvailable(), DELTA);
        assertEquals(0, result.getMixResults().get(0).getPotionDosesUsed(), DELTA);
    }

    @Test
    public void savedCaviarMakesMoreMixesFromTheSameCaviar() {
        // as the goggles leave it: 0.9 caviar a run
        final Recipe saving = ENERGY_MIX.withIngredientScaled(CAVIAR, 0.9);
        final CaviarResult result = allocate(9, 0, List.of(saving), potions(ENERGY, 100));

        assertEquals(10, result.getMixResults().get(0).getRuns(), DELTA);
        assertEquals(20, result.getMixResults().get(0).getPotionDosesUsed(), DELTA);
    }

    @Test
    public void everyMixIsOfferedByLevelWithWhatTheRowsLeave() {
        final CaviarResult result = allocate(0, 0, List.of(), potions(ENERGY, 8));

        final List<CaviarMixOption> options = result.findOptions(EVERY_MIX);
        assertEquals(List.of(95, 99, 103), options.stream()
                .map(CaviarMixOption::getRecipeId).collect(Collectors.toList()));
        assertEquals(8, options.get(0).getPotionDosesAvailable(), DELTA);
        assertEquals(0, options.get(1).getPotionDosesAvailable(), DELTA);
    }

    @Test
    public void anOptionOffersOnlyWhatTheListLeavesOfItsPotion() {
        // the energy mix uses 6 of 10 doses, so a second energy mix added below it could only have 4
        final CaviarResult result = allocate(3, 0, List.of(ENERGY_MIX), potions(ENERGY, 10, PRAYER, -5));

        final List<CaviarMixOption> options = result.findOptions(EVERY_MIX);
        assertEquals(4, optionFor(options, 103).getPotionDosesAvailable(), DELTA);
        assertEquals(0, optionFor(options, 99).getPotionDosesAvailable(), DELTA);
    }

    private static CaviarMixOption optionFor(List<CaviarMixOption> options, int recipeId) {
        return options.stream().filter(option -> option.getRecipeId() == recipeId).findFirst().orElseThrow();
    }

    private static CaviarResult allocate(double held, double fromSturgeon, List<Recipe> list, ItemQuantities potions) {
        return CaviarAllocator.allocate(held, fromSturgeon, list, potions);
    }

    private static ItemQuantities potions(int itemId, double doses) {
        return ItemQuantities.of(Map.of(itemId, doses));
    }

    private static ItemQuantities potions(int itemId, double doses, int otherItemId, double otherDoses) {
        return ItemQuantities.of(Map.of(itemId, doses, otherItemId, otherDoses));
    }

    private static Recipe mix(int id, int potionItemId, int mixItemId, float xp, int level) {
        return new Recipe(id, new Ingredient(CAVIAR, 1), new Ingredient[]{new Ingredient(potionItemId, 2)},
                new Ingredient(mixItemId, 2), RecipeTag.CAVIAR, xp, level);
    }
}
