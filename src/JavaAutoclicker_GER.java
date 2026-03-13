import javax.swing.*;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class JavaAutoclicker_GER {

    private static volatile boolean stopClicking = false;
    private static Robot robot;

    private static JTextField etX, etY, etAmount, etDuration, etPause;
    private static JLabel lbXOut, lbYOut, lbAmountOut, lbDuration, lbPause;
    private static JFrame window;

    public static void main(String[] args) throws AWTException {
        robot = new Robot();
        robot.setAutoDelay(0);

        SwingUtilities.invokeLater(JavaAutoclicker_GER::buildGUI);
        startEscListener();
    }

    private static void buildGUI() {
        window = new JFrame("Autoclicker");
        window.setSize(700, 400);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 8, 4, 8);
        c.fill = GridBagConstraints.HORIZONTAL;

        addLabel(window, c, "Koordinaten:", 0, 0, Color.DARK_GRAY);
        etX = addEntry(window, c, 1, 0);
        etY = addEntry(window, c, 2, 0);

        lbXOut = addOutputLabel(window, c, "0", 1, 1);
        lbYOut = addOutputLabel(window, c, "0", 2, 1);

        addLabel(window, c, "Wie viele Klicks:", 3, 0, Color.DARK_GRAY);
        etAmount = addEntry(window, c, 4, 0);
        lbAmountOut = addOutputLabel(window, c, "0", 4, 1);

        addLabel(window, c, "Wie viele Sekunden:", 5, 0, Color.DARK_GRAY);
        etDuration = addEntry(window, c, 6, 0);
        lbDuration = addOutputLabel(window, c, "0", 6, 1);

        addLabel(window, c, "Pause zwischen Klicks:", 7, 0, Color.DARK_GRAY);
        etPause = addEntry(window, c, 8, 0);
        lbPause = addOutputLabel(window, c, "0.0", 8, 1);

        JButton btStartAmount   = new JButton("Start Anzahl");
        JButton btStartDuration = new JButton("Start Dauer");
        JButton btTransfer      = new JButton("Übertragen");
        JButton btGetCoords     = new JButton("Koordinaten per Klick");
        JButton btStop          = new JButton("Stop mit ESC (experimentell)");

        btStartAmount  .addActionListener(e -> clickByAmount());
        btStartDuration.addActionListener(e -> clickByDuration());
        btTransfer     .addActionListener(e -> transfer());
        btGetCoords    .addActionListener(e -> captureNextClick());
        btStop         .addActionListener(e -> stopClicking = true);

        btStop.setForeground(Color.RED);

        addButton(window, c, btStartAmount,   9, 0);
        addButton(window, c, btStartDuration, 9, 1);
        addButton(window, c, btTransfer,      10, 0);
        addButton(window, c, btGetCoords,     10, 1);
        addButton(window, c, btStop,          11, 0);

        window.setVisible(true);
    }

    private static void addLabel(JFrame f, GridBagConstraints c, String text, int row, int col, Color fg) {
        c.gridx = col; c.gridy = row;
        JLabel l = new JLabel(text);
        l.setForeground(fg);
        f.add(l, c);
    }

    private static JTextField addEntry(JFrame f, GridBagConstraints c, int row, int col) {
        c.gridx = col; c.gridy = row;
        JTextField tf = new JTextField(10);
        f.add(tf, c);
        return tf;
    }

    private static JLabel addOutputLabel(JFrame f, GridBagConstraints c, String text, int row, int col) {
        c.gridx = col; c.gridy = row;
        JLabel l = new JLabel(text);
        l.setForeground(new Color(0, 0, 139));
        f.add(l, c);
        return l;
    }

    private static void addButton(JFrame f, GridBagConstraints c, JButton btn, int row, int col) {
        c.gridx = col; c.gridy = row;
        f.add(btn, c);
    }

    private static void transfer() {
        lbXOut    .setText(etX       .getText().isEmpty() ? "0"   : etX.getText());
        lbYOut    .setText(etY       .getText().isEmpty() ? "0"   : etY.getText());
        lbAmountOut.setText(etAmount .getText().isEmpty() ? "0"   : etAmount.getText());
        lbDuration.setText(etDuration.getText().isEmpty() ? "0"   : etDuration.getText());
        lbPause   .setText(etPause   .getText().isEmpty() ? "0.0" : etPause.getText());
    }

    private static void clickByAmount() {
        int x      = parseInt(lbXOut.getText());
        int y      = parseInt(lbYOut.getText());
        int clicks = parseInt(lbAmountOut.getText());
        long pauseMs = parsePauseMs();

        new Thread(() -> {
            stopClicking = false;
            for (int i = 0; i < clicks && !stopClicking; i++) {
                doClick(x, y);
                System.out.println("Klick: " + i);
                sleep(pauseMs);
            }
            System.out.println("Fertig oder gestoppt");
        }, "click-amount").start();
    }

    private static void clickByDuration() {
        int x            = parseInt(lbXOut.getText());
        int y            = parseInt(lbYOut.getText());
        double durationS = parseDouble(lbDuration.getText());
        long pauseMs     = parsePauseMs();

        new Thread(() -> {
            stopClicking = false;
            long endTime = System.currentTimeMillis() + (long)(durationS * 1000);
            int count = 0;
            while (System.currentTimeMillis() < endTime && !stopClicking) {
                doClick(x, y);
                System.out.println("click: " + count++);
                sleep(pauseMs);
            }
            System.out.println("Fertig oder gestoppt");
        }, "click-duration").start();
    }

    private static void captureNextClick() {
        JOptionPane.showMessageDialog(window,
                "Klicke irgendwo auf deinen primären Bildschirm.\nDie Koordinaten werden automatisch übernommen.",
                "Koordinaten per Klick", JOptionPane.INFORMATION_MESSAGE);

        new Thread(() -> {
            sleep(500);
            SwingUtilities.invokeLater(JavaAutoclicker_GER::showClickCatcher);
        }, "coord-capture").start();
    }

    private static void showClickCatcher() {
        JFrame catcher = new JFrame();
        catcher.setUndecorated(true);
        catcher.setOpacity(0.01f);
        catcher.setExtendedState(JFrame.MAXIMIZED_BOTH);
        catcher.setAlwaysOnTop(true);
        catcher.setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));

        catcher.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int sx = e.getXOnScreen();
                int sy = e.getYOnScreen();
                SwingUtilities.invokeLater(() -> {
                    etX.setText(String.valueOf(sx));
                    etY.setText(String.valueOf(sy));
                    System.out.printf("x=%d y=%d%n", sx, sy);
                });
                catcher.dispose();
            }
        });
        catcher.setVisible(true);
    }

    private static void startEscListener() {
        KeyboardFocusManager.getCurrentKeyboardFocusManager()
                .addKeyEventDispatcher(e -> {
                    if (e.getID() == KeyEvent.KEY_PRESSED && e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                        stopClicking = true;
                    }
                    return false;
                });
    }

    private static void doClick(int x, int y) {
        robot.mouseMove(x, y);
        robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
        robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
    }

    private static void sleep(long ms) {
        if (ms <= 0) return;
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException e) { return 0; }
    }

    private static double parseDouble(String s) {
        try { return Double.parseDouble(s.trim()); } catch (NumberFormatException e) { return 0.0; }
    }

    private static long parsePauseMs() {
        double pauseS = parseDouble(lbPause.getText());
        return Math.max(1L, (long)(pauseS * 1000));
    }
}