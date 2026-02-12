import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.HashMap;

public class InputHandler implements KeyListener, MouseListener {
    private HashMap<Object,Application.BUTTON> buttonMappings;
    private HashMap<Object,Application.REFRESHABLE> displayMappings;
    public InputHandler (Application application, Application.BUTTON[] buttons, Object[] buttonComponents,
                         Application.REFRESHABLE[] displays, Object[] displayComponents, Component... clickables) {
        buttonMappings = new HashMap<>();
        displayMappings = new HashMap<>();
        for (int i = 0; i < buttons.length; i++)
            buttonMappings.put(buttonComponents[i],buttons[i]);
        for (int i = 0; i < displays.length; i++)
            displayMappings.put(displayComponents[i],displays[i]);
        application.addKeyListener(this);
        for (Component clickable : clickables)
            clickable.addMouseListener(this);
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {

    }

    @Override
    public void keyReleased(KeyEvent e) {

    }

    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mousePressed(MouseEvent e) {

    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }
}
