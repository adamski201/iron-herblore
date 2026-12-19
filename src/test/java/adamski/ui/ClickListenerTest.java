package adamski.ui;

import org.junit.Before;
import org.junit.Test;

import javax.swing.JLabel;
import java.awt.event.MouseEvent;

import static org.junit.Assert.assertEquals;

public class ClickListenerTest {
    private final JLabel button = new JLabel();

    private int clicks;

    @Before
    public void listen() {
        button.setSize(100, 20);
        button.addMouseListener(new ClickListener() {
            @Override
            void onClick(MouseEvent release) {
                clicks++;
            }
        });
    }

    @Test
    public void movingBetweenPressAndReleaseIsStillAClick() {
        send(MouseEvent.MOUSE_PRESSED, 30, 5);
        assertEquals("nothing until the release", 0, clicks);

        send(MouseEvent.MOUSE_RELEASED, 60, 5);

        assertEquals(1, clicks);
    }

    @Test
    public void anOrdinaryClickCountsOnce() {
        send(MouseEvent.MOUSE_PRESSED, 30, 5);
        send(MouseEvent.MOUSE_RELEASED, 30, 5);
        send(MouseEvent.MOUSE_CLICKED, 30, 5);

        assertEquals(1, clicks);
    }

    @Test
    public void draggingOffCancels() {
        send(MouseEvent.MOUSE_PRESSED, 30, 5);
        send(MouseEvent.MOUSE_RELEASED, 30, 50);

        assertEquals(0, clicks);
    }

    private void send(int eventId, int x, int y) {
        button.dispatchEvent(new MouseEvent(button, eventId, 0, 0, x, y, 1, false, MouseEvent.BUTTON1));
    }
}
