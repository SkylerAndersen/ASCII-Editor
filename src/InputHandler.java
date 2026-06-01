import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import javax.swing.JPanel;
import java.util.HashMap;
import java.util.HashSet;

public class InputHandler implements KeyListener, MouseListener, MouseMotionListener{
    private HashMap<Object,Application.BUTTON> buttonMappings;
    private HashMap<Object,Application.REFRESHABLE> displayMappings;
    private Application application;
    private HashSet<Object> pressedButtons;
    private HashMap<Character, Integer> drawableIndicies;
    private boolean[] hasBeenPressed;
    private final char[] drawables = {'`', '.', '-', '\'', ':', '_', ',', '^', '=', ';', '>', '<', '+',
            '!', 'r', 'c', '*', '/', 'z', '?', 's', 'L', 'T', 'v', ')', 'J', '7', '(', '|', 'F', 'i',
            '{', 'C', '}', 'f', 'I', '3', '1', 't', 'l', 'u', '[', 'n', 'e', 'o', 'Z', '5', 'Y', 'x',
            'j', 'y', 'a', ']', '2', 'E', 'S', 'w', 'q', 'k', 'P', '6', 'h', '9', 'd', '4', 'V', 'p',
            'O', 'G', 'b', 'U', 'A', 'K', 'X', 'H', 'm', '8', 'R', 'D', '#', '$', 'B', 'g', '0', 'M',
            'N', 'W', 'Q', '%', '&', '@'};
    private boolean hasBeenPressedCtrlC;
    public InputHandler (Application application) {
        this.application = application;
        buttonMappings = new HashMap<>();
        displayMappings = new HashMap<>();
        pressedButtons = new HashSet<>();
        drawableIndicies = new HashMap<>();

        application.addKeyListener(this);

        hasBeenPressed = new boolean[drawables.length];
        for (int i = 0; i < hasBeenPressed.length; i++) {
            drawableIndicies.put(drawables[i],i);
            hasBeenPressed[i] = false;
        }
        hasBeenPressedCtrlC = false;
    }

    public void addButton (Container realObject, Application.BUTTON mappingValue) {
        buttonMappings.put(realObject,mappingValue);
        realObject.addMouseListener(this);
    }

    public void addDraggable (Container realObject, Application.REFRESHABLE display) {
        displayMappings.put(realObject,display);
        realObject.addMouseMotionListener(this);
    }

    @Override
    public void keyTyped(KeyEvent e) {

    }

    @Override
    public void keyPressed(KeyEvent e) {
        boolean isControlC = (e.isControlDown() || e.isMetaDown()) && (e.getKeyChar() == 'c' || e.getKeyChar() == 'C');
        if (isControlC && !hasBeenPressedCtrlC) {
            // get copy content
            String content = application.toString();

            // copy to clipboard
            java.awt.datatransfer.StringSelection selection = new StringSelection(content);
            java.awt.datatransfer.Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            clipboard.setContents(selection,null);

            // say has been pressed
            hasBeenPressedCtrlC = true;
            return;
        }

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
        boolean isControlC = (e.isControlDown() || e.isMetaDown()) && (e.getKeyChar() == 'c' || e.getKeyChar() == 'C');
        if (isControlC)
            hasBeenPressedCtrlC = false;

        // general case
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
//        System.out.println("Pressed");

        if (buttonMappings.containsKey(e.getSource()) && !pressedButtons.contains(e.getSource())) {
            if (buttonMappings.get(e.getSource()) != Application.BUTTON.OTHER)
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
                    break;
                case ADD_BRUSH:
                    application.addPreset();
                    break;
                case OTHER:
                    application.renderPressOnDynamicButton((JPanel) e.getSource());
                    application.answerDynamicButton((JPanel) e.getSource());
            }
            pressedButtons.add(e.getSource());
        }

//        if (!buttonMappings.containsKey(e.getSource())) {
//            System.out.println(e.getX());
//        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
//        System.out.println("Released");
        if (buttonMappings.containsKey(e.getSource())) {
            Application.BUTTON mapping = buttonMappings.get(e.getSource());
            if (mapping != Application.BUTTON.OTHER)
                application.renderButtonUnpressed(buttonMappings.get(e.getSource()));
            else
                application.renderDynamicButtonUnpressed((JPanel) e.getSource());
            pressedButtons.remove(e.getSource());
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
//                System.out.println("Can't find container.");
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
                case MAIN:
                    x = e.getX();
                    y = e.getY();
                    application.draw(x,y);
                    application.scheduleMainRefresh();
                    break;
            }
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {

    }
}
