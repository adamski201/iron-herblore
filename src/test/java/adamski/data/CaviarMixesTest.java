package adamski.data;

import adamski.domain.Recipe;
import adamski.domain.RecipeTag;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CaviarMixesTest {
    /**
     * The allocator spends caviar against one potion per mix.
     */
    @Test
    public void everyMixIsCaviarAndOnePotion() {
        for (Recipe mix : CaviarMixes.all()) {
            assertEquals(CaviarMixes.CAVIAR_ITEM_ID, mix.getPrimary().getItemId());
            assertEquals("mix " + mix.getId(), 1, mix.getSecondaries().size());
            assertEquals(RecipeTag.CAVIAR, mix.getTag());
        }
    }

    /**
     * Nothing in the row table may start from caviar or sturgeon, or banked caviar would root a row
     * and count twice.
     */
    @Test
    public void noRowRecipeStartsFromCaviarOrSturgeon() {
        for (Recipe recipe : Recipes.all()) {
            assertFalse(recipe.getPrimary().getItemId() == CaviarMixes.CAVIAR_ITEM_ID);
            assertFalse(recipe.getPrimary().getItemId() == CaviarMixes.STURGEON_ITEM_ID);
        }
    }

    /**
     * Nothing uses a mix, which is what lets the caviar run after every row.
     */
    @Test
    public void noRecipeUsesAMix() {
        final List<Integer> mixItemIds = CaviarMixes.all().stream()
                .map(mix -> mix.getOutput().getItemId())
                .collect(Collectors.toList());

        for (Recipe recipe : Recipes.all()) {
            assertFalse(mixItemIds.contains(recipe.getPrimary().getItemId()));
            recipe.getSecondaries().forEach(secondary ->
                    assertFalse(mixItemIds.contains(secondary.getItemId())));
        }
    }

    @Test
    public void caviarSturgeonAndPotionsAreReadFromTheBank() {
        assertTrue(CaviarMixes.isRelevantItem(ItemID.BRUT_CAVIAR));
        assertTrue(CaviarMixes.isRelevantItem(ItemID.BRUT_STURGEON));
        assertTrue(CaviarMixes.isRelevantItem(ItemID._1DOSEPRAYERRESTORE));
        assertFalse(CaviarMixes.isRelevantItem(ItemID.COINS));
    }

    @Test
    public void theMixesAreInLevelOrder() {
        final List<Integer> levels = CaviarMixes.all().stream().map(Recipe::getLevel).collect(Collectors.toList());
        final List<Integer> sorted = levels.stream().sorted().collect(Collectors.toList());

        assertEquals(sorted, levels);
        assertEquals(23, levels.size());
    }
}
