package adamski.ui.icon;

import javax.swing.Icon;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;

/**
 * Three bars, for the button that sorts the rows highest first: longest to shortest while sorted, out
 * of order while not.
 */
public final class SortIcon implements Icon {
    private static final int SIZE = 14;
    private static final int BAR_HEIGHT = 2;
    private static final int[] SORTED_WIDTHS = {12, 8, 4};
    // not all one length, which would read as a menu button
    private static final int[] UNSORTED_WIDTHS = {4, 12, 8};

    private final Color color;
    private final int[] barWidths;

    public SortIcon(Color color, boolean sorted) {
        this.color = color;
        this.barWidths = sorted ? SORTED_WIDTHS : UNSORTED_WIDTHS;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        g.setColor(color);
        for (int i = 0; i < barWidths.length; i++) {
            g.fillRect(x + 1, y + 2 + i * BAR_HEIGHT * 2, barWidths[i], BAR_HEIGHT);
        }
    }

    @Override
    public int getIconWidth() {
        return SIZE;
    }

    @Override
    public int getIconHeight() {
        return SIZE;
    }
}
