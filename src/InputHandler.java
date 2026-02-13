import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;

public class InputHandler implements KeyListener, MouseListener, MouseMotionListener{
    private HashMap<Object,Application.BUTTON> buttonMappings;
    private HashMap<Object,Application.REFRESHABLE> displayMappings;
    private Application application;
    private boolean[] buttonIsPressed;
    public InputHandler (Application application, Application.BUTTON[] buttons, Object[] buttonComponents,
                         Application.REFRESHABLE[] displays, Object[] displayComponents, Container[] clickables,
                         Container[] dragables) {
        buttonMappings = new HashMap<>();
        displayMappings = new HashMap<>();
        for (int i = 0; i < buttons.length; i++)
            buttonMappings.put(buttonComponents[i],buttons[i]);
        for (int i = 0; i < displays.length; i++)
            displayMappings.put(displayComponents[i],displays[i]);
        application.addKeyListener(this);
        for (Container clickable : clickables)
            clickable.addMouseListener(this);
        for (Container dragable : dragables)
            dragable.addMouseMotionListener(this);
        this.application = application;
        buttonIsPressed = new boolean[buttons.length];
        for (int i = 0; i < buttonIsPressed.length; i++)
            buttonIsPressed[i] = false;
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
        System.out.println("Pressed");

        if (buttonMappings.containsKey(e.getSource()) && !buttonIsPressed[buttonMappings.get(e.getSource())
                .ordinal()]) {
            application.renderPress(buttonMappings.get(e.getSource()));
            buttonIsPressed[buttonMappings.get(e.getSource()).ordinal()] = true;
        }

//        if (!buttonMappings.containsKey(e.getSource())) {
//            System.out.println(e.getX());
//        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        System.out.println("Released");
        if (buttonMappings.containsKey(e.getSource())) {
            application.renderButtonUnpressed(buttonMappings.get(e.getSource()));
            buttonIsPressed[buttonMappings.get(e.getSource()).ordinal()] = false;
        }
    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (!buttonMappings.containsKey(e.getSource())) {
            int x = e.getX()-16;
            x = (x >= 0 && x <= 150-32) ? x : ((x < 0) ? 0 : 150-32);
            application.setSliderPos(x);
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {

    }
}
