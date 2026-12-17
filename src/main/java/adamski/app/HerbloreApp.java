package adamski.app;

import adamski.domain.route.RecipeSelection;
import adamski.domain.route.RecipeGraph;
import adamski.domain.route.RecipeSelector;
import adamski.data.AlchemistsAmulet;
import adamski.data.CaviarMixes;
import adamski.domain.ItemQuantities;
import adamski.domain.ItemSource;
import adamski.domain.SecondaryPrecursor;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Orchestrator - receives changes from the adapter, updates state via the store, has
 * {@link HerbloreCalculator} work out the result and publishes to listeners.
 */
@Slf4j
@Singleton
public class HerbloreApp {
    private final List<ResultListener> resultListeners = new CopyOnWriteArrayList<>();
    private final List<SelectionListener> selectionListeners = new CopyOnWriteArrayList<>();
    private final List<AlchemistAmuletListener> amuletListeners = new CopyOnWriteArrayList<>();
    private final List<CaviarListener> caviarListeners = new CopyOnWriteArrayList<>();

    private final HerbloreStore store;
    private final RecipeSelector selector;
    private final HerbloreCalculator calculator;

    @Getter
    private volatile HerbloreResult result;

    @Inject
    public HerbloreApp(HerbloreStore store, RecipeGraph graph, List<SecondaryPrecursor> precursors) {
        this.store = store;
        this.selector = new RecipeSelector(graph);
        this.calculator = new HerbloreCalculator(graph, precursors);
    }

    /**
     * Replaces every setting at once, and republishes against what is already held if any changed.
     */
    public void applySettings(HerbloreSettings settings) {
        if (!store.updateSettings(settings)) return;

        log.debug("settings changed: {}", settings);
        republish();
    }

    /**
     * Points one chain at a product and republishes against what is already held.
     * @param rootItemId    the item this chain starts from
     * @param productItemId the item the chain will end at, {@code rootItemId} itself to make nothing, or
     *                      {@link RecipeSelection#DEFAULT} for its default
     */
    public void selectProduct(int rootItemId, int productItemId) {
        var newSelection = selector.select(store.selection(), rootItemId, productItemId);
        var selectionChanged = store.updateSelection(newSelection);

        if (!selectionChanged) return;

        log.debug("item {} set to make item {}", rootItemId, productItemId);
        publishSelection(newSelection);
        republish();
    }

    /**
     * Replaces the whole selection with one saved earlier, and republishes the result.
     */
    public void restoreSelection(RecipeSelection saved) {
        if (!store.updateSelection(saved)) return;

        log.debug("selection restored: {}", saved);
        republish();
    }

    /**
     * Applies the alchemist's amulet to a recipe and recalculates.
     */
    public void setAmuletDoses(int recipeId, int dosesPerPotion) {
        final List<Integer> options = AlchemistsAmulet.dosesPerPotionOptionsByRecipeId().get(recipeId);
        if (options == null || !options.contains(dosesPerPotion)) return;

        final Map<Integer, Integer> next = new HashMap<>(store.amuletDoses());
        next.put(recipeId, dosesPerPotion);
        updateAmuletDoses(next);
    }

    /**
     * Stops using the alchemist's amulet on one recipe and recalculates.
     */
    public void clearAmuletDoses(int recipeId) {
        final Map<Integer, Integer> next = new HashMap<>(store.amuletDoses());
        next.remove(recipeId);
        updateAmuletDoses(next);
    }

    private void updateAmuletDoses(Map<Integer, Integer> next) {
        if (!store.updateAmuletDoses(next)) return;

        log.debug("amulet doses per potion by recipe: {}", next);
        publishAmulet(store.amuletDoses());
        republish();
    }

    /**
     * Replaces every amulet choice with ones saved earlier, and republishes the result.
     */
    public void restoreAmuletDoses(Map<Integer, Integer> saved) {
        final Map<Integer, Integer> allowed = new HashMap<>();
        saved.forEach((recipeId, dosesPerPotion) -> {
            final List<Integer> options = AlchemistsAmulet.dosesPerPotionOptionsByRecipeId().get(recipeId);
            if (options != null && options.contains(dosesPerPotion)) allowed.put(recipeId, dosesPerPotion);
        });

        if (!store.updateAmuletDoses(allowed)) return;

        log.debug("amulet choices restored: {}", allowed);
        republish();
    }

    /**
     * Replaces the mixes caviar is spent on, in the order it is spent, and recalculates. Anything not a
     * mix, and repeats, are dropped.
     */
    public void setCaviarMixes(List<Integer> mixRecipeIds) {
        final List<Integer> next = onlyMixes(mixRecipeIds);
        if (!store.updateCaviarMixes(next)) return;

        log.debug("caviar mixes: {}", next);
        publishCaviar(next);
        republish();
    }

    /**
     * Replaces the mixes with ones saved earlier, and republishes the result. Saved mixes the table no
     * longer has are dropped.
     */
    public void restoreCaviarMixes(List<Integer> saved) {
        final List<Integer> next = onlyMixes(saved);
        if (!store.updateCaviarMixes(next)) return;

        log.debug("caviar mixes restored: {}", next);
        republish();
    }

    private static List<Integer> onlyMixes(List<Integer> recipeIds) {
        final Set<Integer> mixes = new LinkedHashSet<>();
        for (Integer recipeId : recipeIds) {
            if (recipeId != null && CaviarMixes.isMix(recipeId)) mixes.add(recipeId);
        }
        return List.copyOf(mixes);
    }

    public void updateItems(Map<ItemSource, ItemQuantities> changed) {
        if (!store.updateItems(changed)) return;

        log.debug("sources read: {}", changed.keySet());

        result = calculator.calculate(store);
        publishResult(result);
    }

    /**
     * Resets everything read and the result.
     */
    public void resetItems() {
        store.clearItems();
        result = null;
    }

    public void updateCurrentXp(int xp) {
        if (!store.updateCurrentXp(xp)) return;

        log.debug("herblore xp: {}", xp);
        republish();
    }

    public void addResultListener(ResultListener listener) {
        resultListeners.add(listener);
    }
    public void removeResultListener(ResultListener listener) {
        resultListeners.remove(listener);
    }
    public void addSelectionListener(SelectionListener listener) {
        selectionListeners.add(listener);
    }
    public void removeSelectionListener(SelectionListener listener) {
        selectionListeners.remove(listener);
    }
    public void addAmuletListener(AlchemistAmuletListener listener) {
        amuletListeners.add(listener);
    }
    public void removeAmuletListener(AlchemistAmuletListener listener) {
        amuletListeners.remove(listener);
    }
    public void addCaviarListener(CaviarListener listener) {
        caviarListeners.add(listener);
    }
    public void removeCaviarListener(CaviarListener listener) {
        caviarListeners.remove(listener);
    }

    /**
     * Recalculates and publishes, unless nothing has been read yet - then there is no result to replace.
     */
    private void republish() {
        if (result == null) return;

        result = calculator.calculate(store);
        publishResult(result);
    }

    private void publishSelection(RecipeSelection selection) {
        for (SelectionListener listener : selectionListeners) {
            try {
                listener.onRecipeSelectionChanged(selection);
            } catch (Exception e) {
                log.warn("selection listener {} threw", listener.getClass().getSimpleName(), e);
            }
        }
    }

    private void publishAmulet(Map<Integer, Integer> dosesPerPotionByRecipeId) {
        for (AlchemistAmuletListener listener : amuletListeners) {
            try {
                listener.onAmuletConfigurationChanged(dosesPerPotionByRecipeId);
            } catch (Exception e) {
                log.warn("amulet listener {} threw", listener.getClass().getSimpleName(), e);
            }
        }
    }

    private void publishCaviar(List<Integer> mixRecipeIds) {
        for (CaviarListener listener : caviarListeners) {
            try {
                listener.onCaviarMixesChanged(mixRecipeIds);
            } catch (Exception e) {
                log.warn("caviar listener {} threw", listener.getClass().getSimpleName(), e);
            }
        }
    }

    private void publishResult(HerbloreResult result) {
        for (ResultListener listener : resultListeners) {
            try {
                listener.onResultChanged(result);
            } catch (Exception e) {
                log.warn("listener {} threw", listener.getClass().getSimpleName(), e);
            }
        }
    }
}
