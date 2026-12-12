package adamski.ui;

import lombok.Value;

import java.util.List;
import java.util.stream.Collectors;

/**
 * The caviar section: the mixes caviar is spent on, in order, and those that could be added. Amounts
 * are as shown - potions in the size chosen.
 */
@Value
class CaviarView {
    double xp;

    /**
     * Banked caviar plus what the banked sturgeon cuts into.
     */
    double caviarAvailable;

    double caviarLeft;

    List<Line> lines;

    /**
     * Every mix not on the list, by level.
     */
    List<Option> options;

    /**
     * @return the recipe ids on the list, in order - what a change to the list starts from
     */
    List<Integer> recipeIds() {
        return lines.stream().map(Line::getRecipeId).collect(Collectors.toList());
    }

    @Value
    static class Line {
        int recipeId;
        int iconItemId;
        String name;
        double xp;

        String potionName;
        double potionUsed;
        double potionAvailable;
    }

    @Value
    static class Option {
        int recipeId;
        int iconItemId;
        String name;
        String potionName;
        double potionAvailable;
    }
}
