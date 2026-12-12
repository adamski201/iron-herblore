package adamski.app;

import java.util.List;

/**
 * Told when the user changes the mixes caviar is spent on, or their order.
 */
public interface CaviarListener {
    /**
     * @param mixRecipeIds the mixes, in the order caviar is spent on them
     */
    void onCaviarMixesChanged(List<Integer> mixRecipeIds);
}
