package adamski.ui.icon;

import net.runelite.client.util.AsyncBufferedImage;

import javax.swing.Icon;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * An item sprite drawn at a fraction of its size - half as a marker beside text, three quarters where
 * a full sprite would make a line too tall.
 */
public final class ScaledSpriteIcon implements Icon {
    private final AsyncBufferedImage sprite;
    private final int width;
    private final int height;

    public ScaledSpriteIcon(AsyncBufferedImage sprite, double scale) {
        this.sprite = sprite;
        this.width = (int) Math.round(StackIcon.WIDTH * scale);
        this.height = (int) Math.round(StackIcon.HEIGHT * scale);
    }

    // the sprite starts out blank until the client thread draws it
    public void repaintWhenLoaded(Component component) {
        sprite.onLoaded(component::repaint);
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        final Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(sprite, x, y, width, height, null);
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return width;
    }

    @Override
    public int getIconHeight() {
        return height;
    }
}
