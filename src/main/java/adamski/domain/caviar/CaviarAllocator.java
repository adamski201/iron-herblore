package adamski.domain.caviar;

import adamski.domain.Ingredient;
import adamski.domain.ItemQuantities;
import adamski.domain.Recipe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Spends caviar down an ordered list of mixes: as much as mix 1's potion allows, then mix 2, and so on.
 */
public final class CaviarAllocator {
    private CaviarAllocator() {
    }

    /**
     * @param caviarHeld         banked caviar
     * @param caviarFromSturgeon the caviar banked sturgeon will cut into
     * @param mixesInOrder
     * @param potionsAvailable   what the mixes may use of each potion, in doses; below 0 counts as 0
     * @throws IllegalArgumentException if a mix does not take exactly one potion
     */
    public static CaviarResult allocate(double caviarHeld, double caviarFromSturgeon, List<Recipe> mixesInOrder,
                                        ItemQuantities potionsAvailable) {
        final Map<Integer, Double> potionsLeft = new HashMap<>();
        potionsAvailable.forEach((itemId, doses) -> potionsLeft.put(itemId, Math.max(0, doses)));
        double caviarLeft = Math.max(0, caviarHeld) + Math.max(0, caviarFromSturgeon);

        final List<CaviarMixResult> results = new ArrayList<>(mixesInOrder.size());
        for (Recipe mix : mixesInOrder) {
            final Ingredient potion = potionOf(mix);
            final double available = potionsLeft.getOrDefault(potion.getItemId(), 0.0);

            final double byCaviar = caviarLeft / mix.getPrimary().getQuantity();
            final double byPotion = available / potion.getQuantity();
            final double made = Math.min(byCaviar, byPotion);

            final double caviarUsed = made * mix.getPrimary().getQuantity();
            final double potionDosesUsed = made * potion.getQuantity();
            caviarLeft = Math.max(0, caviarLeft - caviarUsed);
            potionsLeft.put(potion.getItemId(), Math.max(0, available - potionDosesUsed));

            results.add(new CaviarMixResult(mix.getId(), mix.getOutput().getItemId(), potion.getItemId(),
                    made, made * mix.getXp(), caviarUsed, potionDosesUsed, available, byPotion < byCaviar));
        }

        return new CaviarResult(Math.max(0, caviarHeld), Math.max(0, caviarFromSturgeon), results,
                ItemQuantities.of(potionsLeft));
    }

    static Ingredient potionOf(Recipe mix) {
        if (mix.getSecondaries().size() != 1) {
            throw new IllegalArgumentException("mix " + mix.getId() + " does not take exactly one potion");
        }
        return mix.getSecondaries().get(0);
    }
}
