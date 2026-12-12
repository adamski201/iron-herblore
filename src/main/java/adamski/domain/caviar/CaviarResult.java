package adamski.domain.caviar;

import adamski.domain.ItemQuantities;
import adamski.domain.Recipe;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Caviar spent down the player's list of mixes.
 */
@Getter
@EqualsAndHashCode
@ToString
public final class CaviarResult {
    public static final CaviarResult EMPTY = new CaviarResult(0, 0, List.of(), ItemQuantities.EMPTY);

    private final double caviarHeld;
    private final double caviarFromSturgeon;
    private final List<CaviarMixResult> mixResults;
    private final ItemQuantities potionDosesLeft;
    private final double caviarLeft;
    private final double xp;

    public CaviarResult(double caviarHeld, double caviarFromSturgeon, List<CaviarMixResult> mixResults,
                        ItemQuantities potionDosesLeft) {
        this.caviarHeld = caviarHeld;
        this.caviarFromSturgeon = caviarFromSturgeon;
        this.mixResults = List.copyOf(mixResults);
        this.potionDosesLeft = potionDosesLeft;

        final double used = this.mixResults.stream().mapToDouble(CaviarMixResult::getCaviarUsed).sum();
        this.caviarLeft = Math.max(0, caviarHeld + caviarFromSturgeon - used);
        this.xp = this.mixResults.stream().mapToDouble(CaviarMixResult::getXp).sum();
    }

    public double caviarAvailable() {
        return caviarHeld + caviarFromSturgeon;
    }

    /**
     * Every mix that could go on the end of the list, by level, each with what the list leaves of its potion.
     */
    public List<CaviarMixOption> findOptions(List<Recipe> everyMix) {
        return everyMix.stream()
                .sorted(Comparator.comparingInt(Recipe::getLevel))
                .map(mix -> {
                    final int potionItemId = CaviarAllocator.potionOf(mix).getItemId();
                    return new CaviarMixOption(mix.getId(), mix.getOutput().getItemId(), potionItemId,
                            potionDosesLeft.get(potionItemId));
                })
                .collect(Collectors.toList());
    }
}
