import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.File;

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
    public Application () {
        if (!loadIcons())
            return;

        setSize(new Dimension(1000,800));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setupUI();
        setVisible(true);
    }

    public void renderPress (BUTTON button) {

    }

    public void refresh (REFRESHABLE element) {

    }

    private boolean loadIcons () {
        String dir = System.getProperty("user.dir") + "/src/";
        try {
            Image[] temp = new Image[3];
            temp[0] = ImageIO.read(new File(dir + "paint-brush.png"));
            temp[1] = ImageIO.read(new File(dir + "eraser.png"));
            temp[2] = ImageIO.read(new File(dir + "paint-bucket.png"));
            for (int i = 0; i < 3; i++)
                temp[i] = temp[i].getScaledInstance(24,24,Image.SCALE_AREA_AVERAGING);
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

    private void setupUI () {
        setLayout(new BorderLayout());
        JPanel leftSidebar = JPanelOfSize(200,1000);
        JPanel mainArea = new JPanel();
        leftSidebar.setBackground(BLUE);
        mainArea.setBackground(BLACK);
        mainArea.setBorder(BorderFactory.createMatteBorder(8,16,0,0,BLACK_SHADOW));
        leftSidebar.setBorder(BorderFactory.createMatteBorder(0,0,8,12,BLUE_SHADOW));
        leftSidebar.setLayout(new BoxLayout(leftSidebar,BoxLayout.Y_AXIS));

        JPanel previewArea = JPanelOfSize(150,150);
        previewArea.setBackground(BLACK);
        previewArea.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BLACK_SHADOW,
                2), BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(8,8,
                8,8,GRAY),BorderFactory.createMatteBorder(4,8,0,0,BLACK_SHADOW))));

        char[] charArr = {'@',' ','$',' ','#',' ','M',' ','G',' ','U',' ','L'};
        JPanel charViewer = JPanelOfSize(150,32);
        charViewer.setBorder(BorderFactory.createMatteBorder(8,16,0,0,BLACK_SHADOW));
        charViewer.setBackground(BLACK);
        charViewer.setLayout(null);

        JLabel charsForView = new JLabel(new String(charArr));
        charsForView.setFont(MONOSPACED);
        charsForView.setBounds(20,1,150,32);
        charsForView.setForeground(WHITE);
        charViewer.add(charsForView);

        JPanel selectionSlider = JPanelOfSize(150,16);
        selectionSlider.setBorder(BorderFactory.createMatteBorder(8,16,0,0,BLACK_SHADOW));
        selectionSlider.setBackground(BLACK);
        selectionSlider.setLayout(null);
        JPanel sliderNob = new JPanel();
        sliderNob.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1,1,
                0,0,BLUE_HIGHLIGHT),
                BorderFactory.createMatteBorder(0,0,2,4,BLACK_SHADOW)));
        sliderNob.setBounds(0,0,32,16);
        sliderNob.setBackground(GRAY);
        selectionSlider.add(sliderNob);

        JPanel buttons = JPanelOfSize(150,32);
        buttons.setOpaque(false);
        buttons.setBackground(new Color(0,0,0,0));
        buttons.setLayout(new BoxLayout(buttons,BoxLayout.X_AXIS));
        JPanel[] buttonsArr = new JPanel[3];
        for (int i = 0; i < 3; i++) {
            buttonsArr[i] = JPanelOfSize(32,32);
            buttonsArr[i].setBackground(BLACK);
            buttonsArr[i].setLayout(new BorderLayout());
            JLabel label = new JLabel();
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setVerticalAlignment(SwingConstants.CENTER);
            buttonsArr[i].add(label);
            buttonsArr[i].setBorder(BorderFactory.createMatteBorder(2,2,2,2,BLACK_SHADOW));
        }
        ((JLabel) buttonsArr[0].getComponent(0)).setIcon(paintBrush);
        ((JLabel) buttonsArr[1].getComponent(0)).setIcon(eraser);
        ((JLabel) buttonsArr[2].getComponent(0)).setIcon(paintBucket);
        buttons.add(buttonsArr[0]);
        buttons.add(spacer(27,27));
        buttons.add(buttonsArr[1]);
        buttons.add(spacer(27,27));
        buttons.add(buttonsArr[2]);

        JPanel brushEditor = JPanelOfSize(150,150);
        brushEditor.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BLACK_SHADOW,
                2), BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(8,8,
                8,8,GRAY),BorderFactory.createMatteBorder(4,8,0,0,BLACK_SHADOW))));
        brushEditor.setBackground(BLACK);

        JPanel addBrushButton = JPanelOfSize(150,28);
        addBrushButton.setBorder(BorderFactory.createMatteBorder(1,1,4,8,BLACK_SHADOW));
        addBrushButton.setBackground(GRAY);
        addBrushButton.setLayout(null);
        JLabel addButtonLabel = new JLabel("Save to Presets\t\t+");
        addButtonLabel.setFont(MONOSPACED.deriveFont(12f));
        addButtonLabel.setBounds(8,-2,150,28);
        addButtonLabel.setForeground(BLACK_SHADOW);
        addBrushButton.add(addButtonLabel);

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
        PAINT_BRUSH, PAINT_BUCKET, ERASER
    }

    public enum REFRESHABLE {
        PREVIEW, CHAR_DISPLAY, SLIDER, BRUSH, PRESET_AREA, MAIN
    }
}
