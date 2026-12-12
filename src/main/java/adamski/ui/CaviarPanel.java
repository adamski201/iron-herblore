package adamski.ui;

import adamski.ui.icon.CrossIcon;
import adamski.ui.icon.ScaledSpriteIcon;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.DynamicGridLayout;
import net.runelite.client.ui.FontManager;
import net.runelite.client.util.AsyncBufferedImage;

import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntFunction;

/**
 * The mixes caviar is spent on, top first, a card each: its icon, the potion it used of what was left,
 * its xp, and buttons to move it up, down or off the list. Below them, a menu to add a mix and the
 * caviar used. Rebuilt for every result.
 */
class CaviarPanel extends JPanel {
    private static final Color BUTTON = new Color(0x8C, 0x8C, 0x8C);
    private static final Color BUTTON_HOVER = Color.WHITE;

    private static final int MENU_MAX_HEIGHT = 240;
    private static final int MENU_OPTION_HEIGHT = 36;

    CaviarPanel(CaviarView caviar, Consumer<List<Integer>> onChange, IntFunction<AsyncBufferedImage> spriteOf) {
        // a card per mix, spaced as the rows are, and one for the footer; the hint sits outside them
        setLayout(new DynamicGridLayout(0, 1, 0, 3));
        setOpaque(false);

        final List<CaviarView.Line> lines = caviar.getLines();
        if (lines.isEmpty()) {
            final JLabel hint = smallLabel("Add mixes to spend caviar on, in order", ColorScheme.LIGHT_GRAY_COLOR);
            hint.setBorder(new EmptyBorder(0, 2, 0, 2));
            add(hint);
        }

        for (int i = 0; i < lines.size(); i++) {
            add(lineOf(caviar, i, onChange, spriteOf));
        }

        add(footerOf(caviar, onChange, spriteOf));
    }

    private static JPanel lineOf(CaviarView caviar, int index, Consumer<List<Integer>> onChange,
                                 IntFunction<AsyncBufferedImage> spriteOf) {
        final CaviarView.Line line = caviar.getLines().get(index);

        final ScaledSpriteIcon sprite = new ScaledSpriteIcon(spriteOf.apply(line.getIconItemId()), 1);
        final JLabel icon = new JLabel(sprite);
        sprite.repaintWhenLoaded(icon);

        final JLabel potion = smallLabel(Amounts.abbreviate(line.getPotionUsed()) + " / "
                        + Amounts.abbreviate(line.getPotionAvailable()) + " " + line.getPotionName(),
                ColorScheme.LIGHT_GRAY_COLOR);

        final JPanel buttons = new JPanel(new GridLayout(1, 3, 2, 0));
        buttons.setOpaque(false);
        final int last = caviar.getLines().size() - 1;
        buttons.add(index > 0
                ? textButton("▲", () -> onChange.accept(moved(caviar, index, -1)))
                : new JLabel());
        buttons.add(index < last
                ? textButton("▼", () -> onChange.accept(moved(caviar, index, 1)))
                : new JLabel());
        buttons.add(crossButton(() -> onChange.accept(removed(caviar, index))));

        final JPanel title = new JPanel(new BorderLayout(6, 0));
        title.setOpaque(false);
        title.add(smallLabel(line.getName(), Color.WHITE), BorderLayout.CENTER);
        title.add(buttons, BorderLayout.EAST);

        final JPanel usage = new JPanel(new BorderLayout(6, 0));
        usage.setOpaque(false);
        usage.add(potion, BorderLayout.CENTER);
        usage.add(smallLabel(Amounts.abbreviate(line.getXp()), Color.WHITE), BorderLayout.EAST);

        final JPanel lines = new JPanel(new GridLayout(2, 1, 0, 0));
        lines.setOpaque(false);
        lines.add(title);
        lines.add(usage);

        final JPanel card = new JPanel(new BorderLayout(6, 0));
        card.setBackground(RowPanel.ROOT_SHADE);
        card.setBorder(new EmptyBorder(2, 4, 2, 6));
        card.add(icon, BorderLayout.WEST);
        card.add(lines, BorderLayout.CENTER);

        return card;
    }

    private static JPanel footerOf(CaviarView caviar, Consumer<List<Integer>> onChange,
                                   IntFunction<AsyncBufferedImage> spriteOf) {
        final JPanel footer = new JPanel(new BorderLayout(6, 0));
        footer.setBackground(RowPanel.ROOT_SHADE);
        footer.setBorder(new EmptyBorder(4, 6, 4, 6));

        if (!caviar.getOptions().isEmpty()) {
            final JLabel add = smallLabel("+ Add mix", ColorScheme.BRAND_ORANGE);
            add.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            add.addMouseListener(new MenuOpener(() -> menuOf(caviar, onChange, spriteOf), add,
                    hovered -> add.setForeground(hovered ? BUTTON_HOVER : ColorScheme.BRAND_ORANGE)));
            footer.add(add, BorderLayout.WEST);
        }

        final double used = caviar.getCaviarAvailable() - caviar.getCaviarLeft();
        final JLabel usage = smallLabel(Amounts.abbreviate(used) + " / "
                + Amounts.abbreviate(caviar.getCaviarAvailable()) + " caviar used", ColorScheme.LIGHT_GRAY_COLOR);
        footer.add(usage, BorderLayout.EAST);

        return footer;
    }

    /**
     * A scrolling list in a popup, as the rows' product menus are: 23 mixes would cover the panel.
     */
    private static JPopupMenu menuOf(CaviarView caviar, Consumer<List<Integer>> onChange,
                                     IntFunction<AsyncBufferedImage> spriteOf) {
        final List<CaviarView.Option> options = caviar.getOptions();
        final JList<CaviarView.Option> list = new JList<>(options.toArray(new CaviarView.Option[0]));

        final List<Icon> icons = new ArrayList<>(options.size());
        for (CaviarView.Option option : options) {
            final AsyncBufferedImage image = spriteOf.apply(option.getIconItemId());
            image.onLoaded(list::repaint);
            icons.add(new ImageIcon(image));
        }

        list.setFixedCellHeight(MENU_OPTION_HEIGHT);
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(l, value, index, isSelected, false);
                final CaviarView.Option option = (CaviarView.Option) value;
                setText("<html>" + escape(option.getName()) + "<br><font color='#8c8c8c'>x"
                        + Amounts.abbreviate(option.getPotionAvailable()) + " " + escape(option.getPotionName())
                        + "</font></html>");
                setIcon(icons.get(index));
                setBorder(new EmptyBorder(2, 4, 2, 8));
                return this;
            }
        });

        final JScrollPane scroll = new JScrollPane(list) {
            @Override
            public Dimension getPreferredSize() {
                final Dimension preferred = list.getPreferredSize();
                if (preferred.height <= MENU_MAX_HEIGHT) return preferred;

                return new Dimension(preferred.width + getVerticalScrollBar().getPreferredSize().width, MENU_MAX_HEIGHT);
            }
        };
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(MENU_OPTION_HEIGHT);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        final JPopupMenu menu = new JPopupMenu();
        menu.setLayout(new BorderLayout());
        menu.add(scroll, BorderLayout.CENTER);

        final MouseAdapter picker = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                list.setSelectedIndex(list.locationToIndex(e.getPoint()));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                list.clearSelection();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                final int index = list.locationToIndex(e.getPoint());
                if (index < 0) return;

                menu.setVisible(false);
                final List<Integer> next = new ArrayList<>(caviar.recipeIds());
                next.add(options.get(index).getRecipeId());
                onChange.accept(next);
            }
        };
        list.addMouseListener(picker);
        list.addMouseMotionListener(picker);

        return menu;
    }

    static List<Integer> moved(CaviarView caviar, int index, int by) {
        final List<Integer> next = new ArrayList<>(caviar.recipeIds());
        Collections.swap(next, index, index + by);
        return next;
    }

    static List<Integer> removed(CaviarView caviar, int index) {
        final List<Integer> next = new ArrayList<>(caviar.recipeIds());
        next.remove(index);
        return next;
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // the default font, since the RuneScape ones may lack the arrows - a little smaller, to sit by the cross
    private static JLabel textButton(String text, Runnable onClick) {
        final JLabel button = new JLabel(text, JLabel.CENTER);
        button.setFont(button.getFont().deriveFont(button.getFont().getSize2D() - 3f));
        button.setForeground(BUTTON);
        listenFor(button, onClick, hovered -> button.setForeground(hovered ? BUTTON_HOVER : BUTTON));
        return button;
    }

    private static JLabel crossButton(Runnable onClick) {
        final JLabel button = new JLabel(new CrossIcon(BUTTON), JLabel.CENTER);
        listenFor(button, onClick, hovered -> button.setIcon(new CrossIcon(hovered ? BUTTON_HOVER : BUTTON)));
        return button;
    }

    private static void listenFor(JComponent button, Runnable onClick, Consumer<Boolean> onHover) {
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onClick.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                onHover.accept(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                onHover.accept(false);
            }
        });
    }

    private static JLabel smallLabel(String text, Color color) {
        final JLabel label = new JLabel(text);
        label.setFont(FontManager.getRunescapeSmallFont());
        label.setForeground(color);
        return label;
    }
}
