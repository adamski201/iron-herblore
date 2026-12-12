package adamski.domain.caviar;

import lombok.Value;

/**
 * What one mix on the list makes from the caviar that reached it.
 */
@Value
public class CaviarMixResult {
    int recipeId;
    int mixItemId;
    int potionItemId;

    double runs;
    double xp;
    double caviarUsed;
    double potionDosesUsed;
    double potionDosesAvailable;

    /**
     * Whether the potion ran out before the caviar did.
     */
    boolean limitedByPotion;
}
