package adamski.app;

import adamski.data.DegrimeMethod;
import adamski.data.SecondaryPrecursors;
import adamski.domain.ItemSource;
import lombok.Value;
import lombok.With;

import java.util.Map;
import java.util.Set;

@Value
@With
public class HerbloreSettings {
    public static final HerbloreSettings DEFAULT = new HerbloreSettings(true, true,
            SecondaryPrecursors.DEFAULT_LAVA_SHARDS_PER_SCALE, true, true, 1, Map.of(), true, false, false, DegrimeMethod.MANUAL,
            Set.of(ItemSource.values()));

    /**
     * Whether secondaries made by a recipe chain count towards the secondaries other chains need
     * e.g. super attacks and super combat potions.
     */
    boolean chainProductsCounted;

    /**
     * Whether items that are refined into secondaries - bird nests for crushed nests - are considered
     * alongside the secondary itself.
     */
    boolean precursorsCounted;

    /**
     * How many lava shards one lava scale grinds into.
     */
    double lavaShardsPerScale;

    /**
     * Whether caviar is spent on the player's list of mixes. Off, the list is kept but makes nothing.
     */
    boolean caviarCounted;

    /**
     * Whether held leaping sturgeon count as the caviar they cut into.
     */
    boolean sturgeonCounted;

    /**
     * How often cutting a leaping sturgeon gives caviar, from 0 to 1.
     */
    double caviarSuccessRate;

    /**
     * Yield overrides for harvesting seeds.
     */
    Map<Integer, Double> seedYieldByItemId;

    /**
     * Whether held seeds and coral frags are considered in calculations.
     */
    boolean seedsCounted;

    /**
     * Whether prescription goggles are worn.
     */
    boolean prescriptionGogglesUsed;

    /**
     * Whether the alchemist's amulet is used.
     */
    boolean alchemistsAmuletUsed;

    /**
     * How grimy herbs are cleaned, which decides the xp of the cleaning step.
     */
    DegrimeMethod degrimeMethod;

    /**
     * Where held items are counted from. A source left out is still read and kept, so putting it back
     * counts it at once.
     */
    Set<ItemSource> countedSources;
}
