import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;

public class Application extends JFrame {
    boolean[][][] brushPatterns;
    private final Color BLUE = new Color(52,160,235);
    private final Color BLACK = new Color(45,56,65);
    private final Color WHITE = new Color(229,236,242);
    private final Color GRAY = new Color(100,105,109);
    private final Color BLUE_HIGHLIGHT = new Color(141,202,244);
    private final Color BLUE_SHADOW = new Color(34,108,160);
    private final Color BLACK_SHADOW = new Color(32,43,51);
    private final Font MONOSPACED = new Font("Monospaced",Font.PLAIN,18);
    private ImageIcon paintBrush, eraser, paintBucket;
    private final SimpleScheduler scheduler;
    private HashMap<Application.BUTTON,Long> timeOfLastPress;
    private HashMap<Application.BUTTON,JPanel> buttonMappings;
    private HashMap<Application.REFRESHABLE,JPanel> displayMappings;
    private final Border unpressedButton = BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(
                    1,1, 0,0,BLUE_HIGHLIGHT),
            BorderFactory.createMatteBorder(0,0,2,4,BLACK_SHADOW));
    private final Border pressedButton = BorderFactory.createMatteBorder(2,4,0,0,BLACK_SHADOW);
    private final Border altUnpressedButton = BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(
            1,1,0,0,BLUE_HIGHLIGHT),
            BorderFactory.createMatteBorder(0,0,3,4,BLACK_SHADOW));
    private final Border altPressedButton = BorderFactory.createMatteBorder(3,4,0,0,
            BLACK_SHADOW);
    private JPanel sliderNob;
    private JPanel selectionSlider, brushEditor;
    private JLabel charsForView, previewChar;
    private BufferedImage brushPreviewImage;
    private char[] sliderDisplay;
    private final char[] chars = {'`', ' ', '.', ' ', '-', ' ', '\'', ' ', ':', ' ', '_', ' ', ',', ' ', '^', ' ',
            '=', ' ', ';', ' ', '>', ' ', '<', ' ', '+', ' ', '!', ' ', 'r', ' ', 'c', ' ', '*', ' ', '/', ' ', 'z',
            ' ', '?', ' ', 's', ' ', 'L', ' ', 'T', ' ', 'v', ' ', ')', ' ', 'J', ' ', '7', ' ', '(', ' ', '|', ' ',
            'F', ' ', 'i', ' ', '{', ' ', 'C', ' ', '}', ' ', 'f', ' ', 'I', ' ', '3', ' ', '1', ' ', 't', ' ', 'l',
            ' ', 'u', ' ', '[', ' ', 'n', ' ', 'e', ' ', 'o', ' ', 'Z', ' ', '5', ' ', 'Y', ' ', 'x', ' ', 'j', ' ',
            'y', ' ', 'a', ' ', ']', ' ', '2', ' ', 'E', ' ', 'S', ' ', 'w', ' ', 'q', ' ', 'k', ' ', 'P', ' ', '6',
            ' ', 'h', ' ', '9', ' ', 'd', ' ', '4', ' ', 'V', ' ', 'p', ' ', 'O', ' ', 'G', ' ', 'b', ' ', 'U', ' ',
            'A', ' ', 'K', ' ', 'X', ' ', 'H', ' ', 'm', ' ', '8', ' ', 'R', ' ', 'D', ' ', '#', ' ', '$', ' ', 'B',
            ' ', 'g', ' ', '0', ' ', 'M', ' ', 'N', ' ', 'W', ' ', 'Q', ' ', '%', ' ', '&', ' ', '@'};
    public Application () {
        scheduler = new SimpleScheduler();
        if (!scheduler.ok() || !loadIcons())
            return;

        timeOfLastPress = new HashMap<>();
        for (Application.BUTTON button : Application.BUTTON.values())
            timeOfLastPress.put(button,0L);

        buttonMappings = new HashMap<>();
        displayMappings = new HashMap<>();
        selectionSlider = JPanelOfSize(150,16);
        sliderNob = new JPanel();
        sliderDisplay = new char[]{'@',' ','$',' ','#',' ','M',' ','G',' ','U',' '};
        setSize(new Dimension(1000,800));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setTitle("ASCII Painter");
        setupUI();
        setVisible(true);
        setupInputHandler();
        setSliderPos(0);
        scheduler.runInXMillis(1000,() -> {
            drawPaintBrush(36,1);
            drawPaintBrush(36,15);
            drawPaintBrush(36,24);
            drawPaintBrush(36,33);
            drawPaintBrush(72,1);
            drawPaintBrush(72,15);
            drawPaintBrush(72,24);
            drawPaintBrush(72,32);
            drawPaintBrush(20,50);
            drawPaintBrush(28,64);
            drawPaintBrush(32,64);
            drawPaintBrush(40,64);
            drawPaintBrush(48,64);
            drawPaintBrush(56,64);
            drawPaintBrush(64,64);
            drawPaintBrush(72,64);
            drawPaintBrush(80,64);
            drawPaintBrush(88,50);

            refresh(REFRESHABLE.BRUSH);
        });
    }

    public void drawPaintBrush (int x, int y) {
        int redColor = 0xFFFF0000;
        x = (x - 11) / 8; // scale x from JLabel internal coordinate to 16x16 panel coordinate
        y = (y - 11) / 8; // scale y from JLabel internal coordinate to 16x16 panel coordinate
        if (x < 0 || x > 15 || y < 0 || y > 15)
            return;

        brushPreviewImage.setRGB(x,y,redColor);
    }

    public void refresh (REFRESHABLE element) {
        if (element == REFRESHABLE.BRUSH && brushEditor != null) {
            brushPreviewImage.flush();
            ((ImageIcon) ((JLabel) brushEditor.getComponent(0)).getIcon()).setImage(resizeBrush());
            brushEditor.repaint();
        }
    }

    public void renderPress (BUTTON button) {
        // just render press
        Border border = (button == BUTTON.ADD_BRUSH) ? altPressedButton : pressedButton;
        buttonMappings.get(button).setBorder(border);
        buttonMappings.get(button).repaint();
        timeOfLastPress.put(button,System.currentTimeMillis());
    }

    public synchronized void renderButtonUnpressed (BUTTON button) {
        System.out.println("render method called");
        // compute time since press
        long longTimeSincePress = System.currentTimeMillis() - timeOfLastPress.get(button);
        int timeSincePress = (longTimeSincePress > Integer.MAX_VALUE) ? Integer.MAX_VALUE : (int) longTimeSincePress;

        // if time sine press was less than 0.5 seconds, keep button down for remainder of second
        if (timeSincePress < 500) {
            scheduler.runInXMillis(500-timeSincePress,() -> {renderButtonUnpressed(button);});
            return;
        }

        // render press undoing
        Border border = (button == BUTTON.ADD_BRUSH) ? altUnpressedButton : unpressedButton;
        buttonMappings.get(button).setBorder(border);
        buttonMappings.get(button).repaint();
    }

    public int getSliderPosOf (char character) {
        int i;
        for (i = 0; i < chars.length; i++) {
            if (chars[i] == character)
                break;
        }
        if (i == chars.length)
            return -1;

        // convert index to slider pos
        int pos = (int) ((double) i / chars.length * 118);

        // check if it's off by one. Check correctness and return
        int testIndex;
        char testResult;
        for (int testPos = pos - 2; testPos < pos + 3; testPos++) {
            testIndex = (int) ((testPos / 118.0) * chars.length);
            testResult = (chars[testIndex] != ' ') ? chars[testIndex] : chars[testIndex+1];

            if (testResult == character)
                return testPos;
        }

        // unsuccessful somehow
        return -1;
    }

    public void setSliderPos (int offset) {
        System.out.println("Pos set to: " + offset);
        sliderNob.setBounds(offset,0,32,16);
        selectionSlider.add(sliderNob);
        int offsetIntoChars = (int) ((offset / 118.0) * chars.length);
        for (int i = 0; i < sliderDisplay.length; i++)
            sliderDisplay[i] = (i+offsetIntoChars < chars.length) ? chars[i+offsetIntoChars] : ' ';

        charsForView.setText(new String(sliderDisplay));
        previewChar.setText("" + ((sliderDisplay[0] != ' ') ? sliderDisplay[0] : sliderDisplay[1]));
        charsForView.repaint();
        selectionSlider.repaint();
    }

    private void setupInputHandler () {
        Application.BUTTON[] buttons = Application.BUTTON.values();
        Object[] buttonComponents = new Object[buttons.length];
        for (int i = 0; i < buttonComponents.length; i++)
            buttonComponents[i] = buttonMappings.get(buttons[i]);
        Application.REFRESHABLE[] displays = Application.REFRESHABLE.values();
        Object[] displayComponents = new Object[displays.length];
        for (int i = 0; i < displayComponents.length; i++)
            displayComponents[i] = displayMappings.get(displayComponents[i]);
        JPanel[] clickables = new JPanel[buttonComponents.length];
        for (int i = 0; i < clickables.length; i++)
            clickables[i] = (JPanel) buttonComponents[i];
        JPanel[] dragables = {selectionSlider};


        InputHandler inputHandler = new InputHandler(this,buttons,buttonComponents,displays,
                displayComponents,clickables,dragables);
    }

    private boolean loadIcons () {
        String dir = System.getProperty("user.dir") + "/src/res/";
        try {
            Image[] temp = new Image[3];
            temp[0] = ImageIO.read(new File(dir + "paint-brush.png"));
            temp[1] = ImageIO.read(new File(dir + "eraser.png"));
            temp[2] = ImageIO.read(new File(dir + "paint-bucket.png"));
            for (int i = 0; i < 3; i++) {
                BufferedImage currImage = (BufferedImage) temp[i];
                for (int x = 0; x < currImage.getWidth(); x++) {
                    for (int y = 0; y < currImage.getHeight(); y++) {
                        if ((currImage.getRGB(x,y) >> 24 & 0xFF) == 0)
                            continue;
                        int newColor = (currImage.getRGB(x,y) & 0xFF000000) | (BLACK_SHADOW.getRGB() & 0x00FFFFFF);
                        currImage.setRGB(x,y,newColor);
                    }
                }
                currImage.flush();
                temp[i] = currImage.getScaledInstance(24, 24, Image.SCALE_AREA_AVERAGING);
            }
            paintBrush = new ImageIcon(temp[0]);
            eraser = new ImageIcon(temp[1]);
            paintBucket = new ImageIcon(temp[2]);
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("Failed read");
            return false;
        }
        return true;
    }

    private JPanel spacer (int width, int height) {
        JPanel spacer = JPanelOfSize(width,height);
        spacer.setOpaque(false);
        spacer.setBackground(new Color(0,0,0,0));

        return spacer;
    }

    private JPanel JPanelOfSize (int width, int height) {
        JPanel output = new JPanel();
        output.setSize(new Dimension(width,height));
        output.setPreferredSize(new Dimension(width,height));
        output.setMinimumSize(new Dimension(width,height));
        output.setMaximumSize(new Dimension(width,height));

        return output;
    }

    private BufferedImage resizeBrush () {
        BufferedImage scaleUp = new BufferedImage(128,128,BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < 128; x++) {
            for (int y = 0; y < 128; y++) {
                scaleUp.setRGB(x,y,brushPreviewImage.getRGB(x/8,y/8));
            }
        }
        return scaleUp;
    }

    private void setupUI () {
        setLayout(new BorderLayout());
        JPanel leftSidebar = JPanelOfSize(200,1000);
        JPanel mainArea = new JPanel();
        leftSidebar.setBackground(BLUE);
        mainArea.setBackground(BLACK);
        mainArea.setBorder(BorderFactory.createMatteBorder(8,16,0,0,BLACK_SHADOW));
        displayMappings.put(REFRESHABLE.MAIN,mainArea);
        leftSidebar.setBorder(BorderFactory.createMatteBorder(0,0,8,12,BLUE_SHADOW));
        leftSidebar.setLayout(new BoxLayout(leftSidebar,BoxLayout.Y_AXIS));

        JPanel previewArea = JPanelOfSize(150,150);
        previewArea.setBackground(BLACK);
        previewArea.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BLACK_SHADOW,
                2), BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(8,8,
                8,8,GRAY),BorderFactory.createMatteBorder(4,8,0,0,
                BLACK_SHADOW))));
        previewArea.setLayout(null);
        previewChar = new JLabel("@");
        previewChar.setBounds(0,0,150,150);
        previewChar.setHorizontalAlignment(SwingConstants.CENTER);
        previewChar.setVerticalAlignment(SwingConstants.CENTER);
        previewChar.setFont(MONOSPACED.deriveFont(112f));
        previewChar.setForeground(WHITE);
        previewArea.add(previewChar);
        displayMappings.put(REFRESHABLE.PREVIEW,previewArea);

        JPanel charViewer = JPanelOfSize(150,32);
        charViewer.setBorder(BorderFactory.createMatteBorder(8,16,0,0,BLACK_SHADOW));
        charViewer.setBackground(BLACK);
        charViewer.setLayout(null);
        displayMappings.put(REFRESHABLE.CHAR_DISPLAY,charViewer);

        charsForView = new JLabel(new String(sliderDisplay));
        charsForView.setFont(MONOSPACED);
        charsForView.setBounds(10,1,140,32);
        charsForView.setForeground(WHITE);
        charViewer.add(charsForView);

        selectionSlider.setBorder(BorderFactory.createMatteBorder(8,16,0,0,BLACK_SHADOW));
        selectionSlider.setBackground(BLACK);
        selectionSlider.setLayout(null);
        sliderNob.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,1,
                0,0,BLUE_HIGHLIGHT),
                BorderFactory.createMatteBorder(0,0,2,4,BLACK_SHADOW)));
        sliderNob.setBackground(GRAY);
        sliderNob.setBounds(0,0,32,16);
        selectionSlider.add(sliderNob);
        displayMappings.put(REFRESHABLE.SLIDER,selectionSlider);

        JPanel buttons = JPanelOfSize(150,32);
        buttons.setOpaque(false);
        buttons.setBackground(new Color(0,0,0,0));
        buttons.setLayout(new BoxLayout(buttons,BoxLayout.X_AXIS));
        JPanel[] buttonsArr = new JPanel[3];
        for (int i = 0; i < 3; i++) {
            buttonsArr[i] = JPanelOfSize(32,32);
            buttonsArr[i].setBackground(GRAY);
            buttonsArr[i].setLayout(new BorderLayout());
            JLabel label = new JLabel();
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setVerticalAlignment(SwingConstants.CENTER);
            buttonsArr[i].add(label);
            buttonsArr[i].setBorder(unpressedButton);
        }
        ((JLabel) buttonsArr[0].getComponent(0)).setIcon(paintBrush);
        ((JLabel) buttonsArr[1].getComponent(0)).setIcon(eraser);
        ((JLabel) buttonsArr[2].getComponent(0)).setIcon(paintBucket);
        buttonMappings.put(BUTTON.PAINT_BRUSH,buttonsArr[0]);
        buttonMappings.put(BUTTON.ERASER,buttonsArr[1]);
        buttonMappings.put(BUTTON.PAINT_BUCKET,buttonsArr[2]);

        buttons.add(buttonsArr[0]);
        buttons.add(spacer(27,27));
        buttons.add(buttonsArr[1]);
        buttons.add(spacer(27,27));
        buttons.add(buttonsArr[2]);

        brushEditor = JPanelOfSize(150,150);
        brushEditor.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BLACK_SHADOW,
                2), BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(8,8,
                8,8,GRAY),BorderFactory.createMatteBorder(4,8,0,0,
                BLACK_SHADOW))));
        brushEditor.setBackground(BLACK);
        JLabel brushPreview = new JLabel();
        brushPreviewImage = new BufferedImage(16,16,BufferedImage.TYPE_INT_ARGB);
        int blankColor = 0x00000000;
        int redColor = 0xFFFF0000;
        for (int i = 0; i < 256; i++) {
            int x = i / 16;
            int y = i % 16;
            brushPreviewImage.setRGB(x,y,blankColor);
        }

        // scale up
        BufferedImage scaleUp = resizeBrush();

        ImageIcon brushPreviewImageIcon = new ImageIcon(scaleUp);
        brushPreview.setIcon(brushPreviewImageIcon);
        brushPreview.setVerticalAlignment(SwingConstants.CENTER);
        brushPreview.setHorizontalAlignment(SwingConstants.CENTER);
        brushEditor.setLayout(null);
        brushPreview.setBounds(11,11,128,128);
        brushEditor.add(brushPreview);
        displayMappings.put(REFRESHABLE.BRUSH,brushEditor);

        JPanel addBrushButton = JPanelOfSize(150,28);
        addBrushButton.setBorder(altUnpressedButton);
        addBrushButton.setBackground(GRAY);
        addBrushButton.setLayout(null);
        JLabel addButtonLabel = new JLabel("Save to Presets\t\t+");
        addButtonLabel.setFont(MONOSPACED.deriveFont(12f));
        addButtonLabel.setBounds(10,-1,150,28);
        addButtonLabel.setForeground(BLACK_SHADOW);
        addBrushButton.add(addButtonLabel);
        buttonMappings.put(BUTTON.ADD_BRUSH,addBrushButton);

        leftSidebar.add(spacer(16,16));
        leftSidebar.add(previewArea);
        leftSidebar.add(spacer(32,32));
        leftSidebar.add(charViewer);
        leftSidebar.add(spacer(16,8));
        leftSidebar.add(selectionSlider);
        leftSidebar.add(spacer(16,16));
        leftSidebar.add(buttons);
        leftSidebar.add(spacer(16,16));
        leftSidebar.add(brushEditor);
        leftSidebar.add(spacer(16,8));
        leftSidebar.add(addBrushButton);

        add(mainArea,BorderLayout.CENTER);
        add(leftSidebar,BorderLayout.WEST);
    }

    public enum BUTTON {
        PAINT_BRUSH, PAINT_BUCKET, ERASER, ADD_BRUSH
    }

    public enum REFRESHABLE {
        PREVIEW, CHAR_DISPLAY, SLIDER, BRUSH, PRESET_AREA, MAIN
    }
}
