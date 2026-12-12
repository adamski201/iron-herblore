package adamski.domain.caviar;

import lombok.Value;

/**
 * A mix that can be put on the list.
 */
@Value
public class CaviarMixOption {
    int recipeId;
    int mixItemId;
    int potionItemId;
    double potionDosesAvailable;
}
