package adamski.ui;

import org.junit.Test;

import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class SectionHeadingTest {
    private final List<Boolean> toggles = new ArrayList<>();
    private final SectionHeading heading = new SectionHeading("Recipes", true, toggles::add, null, null);

    /**
     * A quick click is often released past a heading this thin.
     */
    @Test
    public void aPressReleasedPastTheHeadingStillFolds() {
        send(MouseEvent.MOUSE_PRESSED, 5);
        send(MouseEvent.MOUSE_EXITED, -4);
        send(MouseEvent.MOUSE_RELEASED, -100);

        assertEquals(List.of(false), toggles);
    }

    @Test
    public void anOrdinaryClickFoldsOnce() {
        send(MouseEvent.MOUSE_PRESSED, 5);
        send(MouseEvent.MOUSE_RELEASED, 5);
        send(MouseEvent.MOUSE_CLICKED, 5);

        assertEquals(List.of(false), toggles);
    }

    private void send(int eventId, int y) {
        heading.dispatchEvent(new MouseEvent(heading, eventId, 0, 0, 5, y, 1, false, MouseEvent.BUTTON1));
    }
}
