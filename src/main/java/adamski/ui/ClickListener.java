package adamski.ui;

import javax.swing.JComponent;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Clicks as a button takes them: on the release, if the mouse is still over what was pressed, however
 * far it moved in between. Swing's mouseClicked is lost if the mouse moves at all far.
 * <p>
 * For actions worth being able to drag off and cancel. Folding and toggles act on the press instead,
 * since a quick click is often released past a thin heading, and a second click undoes it.
 */
abstract class ClickListener extends MouseAdapter {
    private boolean pressed;

    /**
     * @param release the release that ended the click
     */
    abstract void onClick(MouseEvent release);

    @Override
    public final void mousePressed(MouseEvent e) {
        pressed = true;
    }

    @Override
    public final void mouseReleased(MouseEvent e) {
        if (!pressed) return;

        pressed = false;
        // the visible part only: a menu's list runs on past the edge it scrolls under
        if (((JComponent) e.getComponent()).getVisibleRect().contains(e.getPoint())) onClick(e);
    }
}
