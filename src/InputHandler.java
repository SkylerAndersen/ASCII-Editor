import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;

public class InputHandler implements KeyListener, MouseListener, MouseMotionListener{
    private HashMap<Object,Application.BUTTON> buttonMappings;
    private HashMap<Object,Application.REFRESHABLE> displayMappings;
    private Application application;
    private boolean[] buttonIsPressed;
    private HashMap<Character, Integer> drawableIndicies;
    private boolean[] hasBeenPressed;
    private final char[] drawables = {'`', '.', '-', '\'', ':', '_', ',', '^', '=', ';', '>', '<', '+',
            '!', 'r', 'c', '*', '/', 'z', '?', 's', 'L', 'T', 'v', ')', 'J', '7', '(', '|', 'F', 'i',
            '{', 'C', '}', 'f', 'I', '3', '1', 't', 'l', 'u', '[', 'n', 'e', 'o', 'Z', '5', 'Y', 'x',
            'j', 'y', 'a', ']', '2', 'E', 'S', 'w', 'q', 'k', 'P', '6', 'h', '9', 'd', '4', 'V', 'p',
            'O', 'G', 'b', 'U', 'A', 'K', 'X', 'H', 'm', '8', 'R', 'D', '#', '$', 'B', 'g', '0', 'M',
            'N', 'W', 'Q', '%', '&', '@'};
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
        drawableIndicies = new HashMap<>();
        hasBeenPressed = new boolean[drawables.length];
        for (int i = 0; i < hasBeenPressed.length; i++)
            hasBeenPressed[i] = false;
        for (int i = 0; i < drawables.length; i++)
            drawableIndicies.put(drawables[i],i);
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (!drawableIndicies.containsKey(e.getKeyChar()))
            return;

        char character = e.getKeyChar();
        int index = drawableIndicies.get(character);
        if (hasBeenPressed[index])
            return;

        // get slider pos for char
        int pos = application.getSliderPosOf(character);
        if (pos == -1)
            return;

        // move slider to that pos
        application.setSliderPos(pos);
        hasBeenPressed[index] = true;
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (!drawableIndicies.containsKey(e.getKeyChar()))
            return;

        int index = drawableIndicies.get(e.getKeyChar());
        hasBeenPressed[index] = false;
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
            switch (buttonMappings.get(e.getSource())) {
                case PAINT_BRUSH:
                    application.selectTool(Application.TOOL.BRUSH);
                    break;
                case ERASER:
                    application.selectTool(Application.TOOL.ERASER);
                    break;
                case PAINT_BUCKET:
                    application.selectTool(Application.TOOL.BUCKET);
            }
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
            Container displayObject = (Container) e.getSource();
            while (!displayMappings.containsKey(displayObject) && displayObject.getParent() != null) {
                displayObject = displayObject.getParent();
            }
            if (!displayMappings.containsKey(displayObject)) {
                System.out.println("Can't find container.");
                return;
            }

            switch (displayMappings.get(displayObject)) {
                case SLIDER:
                    int x = e.getX() - 16;
                    x = (x >= 0 && x <= 150 - 32) ? x : ((x < 0) ? 0 : 150 - 32);
                    application.setSliderPos(x);
                    break;
                case BRUSH:
                    x = e.getX();
                    int y = e.getY();
                    x = (x >= 0 && x <= 150) ? x : ((x < 0) ? 0 : 150);
                    y = (y >= 0 && y <= 150) ? y : ((y < 0) ? 0 : 150);
                    application.drawPaintBrush(x,y);
                    application.refresh(Application.REFRESHABLE.BRUSH);
                    break;
            }
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {

    }
}
