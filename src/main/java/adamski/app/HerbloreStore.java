package adamski.app;

import adamski.domain.ItemQuantities;
import adamski.domain.ItemSource;
import adamski.domain.route.RecipeSelection;

import javax.inject.Singleton;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Singleton
public class HerbloreStore {
    private final Map<ItemSource, ItemQuantities> itemsBySource = new EnumMap<>(ItemSource.class);
    private RecipeSelection selection = RecipeSelection.ALL_DEFAULT;
    private Map<Integer, Integer> amuletDosesByRecipeId = Map.of();
    private List<Integer> caviarMixRecipeIds = List.of();
    private HerbloreSettings settings = HerbloreSettings.DEFAULT;
    private int currentXp;

    /**
     * @return true if any source differs from what is already held
     */
    public boolean updateItems(Map<ItemSource, ItemQuantities> incoming) {
        boolean changed = false;

        for (Map.Entry<ItemSource, ItemQuantities> entry : incoming.entrySet()) {
            final ItemQuantities previous = itemsBySource.put(entry.getKey(), entry.getValue());
            if (!entry.getValue().equals(previous)) changed = true;
        }

        return changed;
    }

    /**
     * Forgets every source read, so the next reading of each counts as a change.
     */
    public void clearItems() {
        itemsBySource.clear();
    }

    /**
     * @return an immutable snapshot of what is held, per source
     */
    public Map<ItemSource, ItemQuantities> itemsBySource() {
        return Collections.unmodifiableMap(new EnumMap<>(itemsBySource));
    }

    /**
     * @return true if it differs from what is already held
     */
    public boolean updateSelection(RecipeSelection next) {
        if (next.equals(selection)) return false;

        selection = next;

        return true;
    }

    /**
     * @return which recipe each item feeds. Immutable, so it is a snapshot by construction.
     */
    public RecipeSelection selection() {
        return selection;
    }

    /**
     * @return true if it differs from what is already held
     */
    public boolean updateAmuletDoses(Map<Integer, Integer> next) {
        if (next.equals(amuletDosesByRecipeId)) return false;

        amuletDosesByRecipeId = Map.copyOf(next);

        return true;
    }

    /**
     * @return the size of potion each recipe the amulet is used on is made in. Immutable.
     */
    public Map<Integer, Integer> amuletDoses() {
        return amuletDosesByRecipeId;
    }

    /**
     * @return true if it differs from what is already held
     */
    public boolean updateCaviarMixes(List<Integer> next) {
        if (next.equals(caviarMixRecipeIds)) return false;

        caviarMixRecipeIds = List.copyOf(next);

        return true;
    }

    /**
     * @return the mixes caviar is spent on, in the order it is spent. Immutable.
     */
    public List<Integer> caviarMixes() {
        return caviarMixRecipeIds;
    }

    /**
     * @return true if it differs from what is already held
     */
    public boolean updateSettings(HerbloreSettings next) {
        if (next.equals(settings)) return false;

        settings = next;

        return true;
    }

    /**
     * @return the player's settings. Immutable, so it is a snapshot by construction.
     */
    public HerbloreSettings settings() {
        return settings;
    }

    /**
     * @return true if it differs from what is already held
     */
    public boolean updateCurrentXp(int next) {
        if (next == currentXp) return false;

        currentXp = next;

        return true;
    }

    /**
     * @return the player's Herblore xp, or 0 before it has been read
     */
    public int currentXp() {
        return currentXp;
    }
}
