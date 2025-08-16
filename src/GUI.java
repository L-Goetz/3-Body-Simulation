
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class GUI {
    private Simulation simulation;
    private double dt = 0.01;        // Zeitschritt
    private Timer timer;             // Swing‑Timer für Animationsloop
    private static final double DEFAULT_G = 1.0;
    private double G = DEFAULT_G;    // Gravitationskonstante
    private int speedFactor = 1;     // default Geschwindigkeit

    // Panel, auf dem wir die Körper malen
    private DrawPanel simPanel = new DrawPanel();

    // Textfelder für Startwerte
    private JTextField m1 = new JTextField("1", 5);
    private JTextField m2 = new JTextField("4", 5);
    private JTextField m3 = new JTextField("1", 5);
    private JTextField x1 = new JTextField("1", 5);
    private JTextField x2 = new JTextField("0", 5);
    private JTextField x3 = new JTextField("-1", 5);
    private JTextField y1 = new JTextField("0", 5);
    private JTextField y2 = new JTextField("0", 5);
    private JTextField y3 = new JTextField("0", 5);
    private JTextField vx1 = new JTextField("0", 5);
    private JTextField vx2 = new JTextField("0.75", 5);
    private JTextField vx3 = new JTextField("0", 5);
    private JTextField vy1 = new JTextField("0", 5);
    private JTextField vy2 = new JTextField("0.5", 5);
    private JTextField vy3 = new JTextField("0", 5);

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GUI().createAndShowGUI());
    }

    private void createAndShowGUI() {
        JFrame frame = new JFrame("Dreikörperproblem");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 600);
        frame.setLayout(new BorderLayout());

        // Eingabefelder verschönern
        JTextField[] fields = { m1, m2, m3, x1, x2, x3, y1, y2, y3, vx1, vx2, vx3, vy1, vy2, vy3 };
        for (JTextField tf : fields) {
            tf.setHorizontalAlignment(JTextField.CENTER);
            tf.setBackground(new Color(230, 240, 255));
            tf.setForeground(Color.DARK_GRAY);
            tf.setFont(tf.getFont().deriveFont(Font.PLAIN, 18f));
            tf.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(100, 120, 150), 1),
                    BorderFactory.createEmptyBorder(2, 6, 2, 8)
            ));
            tf.setOpaque(true);
            tf.setPreferredSize(new Dimension(40, 40));
        }

        // simPanel initialisieren
        simPanel.setPreferredSize(new Dimension(1500, 600));
        simPanel.setBorder(BorderFactory.createTitledBorder("Simulation"));

        // Buttons
        JButton startButton       = new JButton("Start");
        JButton resetButton       = new JButton("Neustart");
        JButton applyButton       = new JButton("Daten übernehmen");
        JButton speedButton       = new JButton("Geschwindigkeit: x1");
        JButton setGButton        = new JButton("G ändern");

        // Geschwindigkeit ändern
        speedButton.addActionListener(e -> {
            if (speedFactor == 1) {
                speedFactor = 2;
                speedButton.setText("Geschwindigkeit: x2");
            } else if (speedFactor == 2) {
                speedFactor = 4;
                speedButton.setText("Geschwindigkeit: x4");
            } else {
                speedFactor = 1;
                speedButton.setText("Geschwindigkeit: x1");
            }
        });

        // Daten übernehmen: Simulation neu erzeugen + Trails reset
        applyButton.addActionListener(e -> initSimulation());

        // Start/Stop-Button
        startButton.addActionListener(e -> {
            if (timer == null || !timer.isRunning()) {
                timer = new Timer(20, ev -> {
                    for (int i = 0; i < speedFactor; i++) {
                        simulation.step(dt, G);
                        simPanel.addTrailPoints(simulation.getBodies());
                    }
                    simPanel.repaint();
                });
                timer.start();
            } else {
                timer.stop();
            }
        });

        // Neustart-Button
        resetButton.addActionListener(e -> {
            if (timer != null) timer.stop();
            G = DEFAULT_G;
            initSimulation();
        });

        // G ändern
        setGButton.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(frame, "Neuen Wert für G eingeben:", String.valueOf(G));
            if (input != null) {
                try {
                    double newG = Double.parseDouble(input);
                    if (newG > 0) {
                        G = newG;
                    } else {
                        JOptionPane.showMessageDialog(frame, "G muss positiv sein!");
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame, "Ungültige Zahl");
                }
            }
        });

        // Eingabe‑Panel
        JPanel inputPanel = new JPanel(new GridLayout(6, 5, 1, 1));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Startwerte"));
        inputPanel.add(new JLabel(""));
        inputPanel.add(new JLabel("<html><font color='green'>Körper1</font></html>", SwingConstants.CENTER));
        inputPanel.add(new JLabel("<html><font color=#F1C40F>Körper2</font></html>", SwingConstants.CENTER));
        inputPanel.add(new JLabel("<html><font color='blue'>Körper3</font></html>", SwingConstants.CENTER));
        inputPanel.add(new JLabel("Einheit", SwingConstants.CENTER));
        inputPanel.add(new JLabel("m =", SwingConstants.RIGHT));  inputPanel.add(m1);  inputPanel.add(m2);  inputPanel.add(m3);  inputPanel.add(new JLabel("M⊙",SwingConstants.CENTER));
        inputPanel.add(new JLabel("x =", SwingConstants.RIGHT)); inputPanel.add(x1);  inputPanel.add(x2);  inputPanel.add(x3);  inputPanel.add(new JLabel("AE",SwingConstants.CENTER));
        inputPanel.add(new JLabel("y =", SwingConstants.RIGHT)); inputPanel.add(y1);  inputPanel.add(y2);  inputPanel.add(y3);  inputPanel.add(new JLabel("AE",SwingConstants.CENTER));
        inputPanel.add(new JLabel("vx =", SwingConstants.RIGHT));inputPanel.add(vx1); inputPanel.add(vx2); inputPanel.add(vx3); inputPanel.add(new JLabel("km/s",SwingConstants.CENTER));
        inputPanel.add(new JLabel("vy =", SwingConstants.RIGHT));inputPanel.add(vy1); inputPanel.add(vy2); inputPanel.add(vy3); inputPanel.add(new JLabel("km/s",SwingConstants.CENTER));

        // Button‑Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.add(applyButton);
        buttonPanel.add(startButton);
        buttonPanel.add(resetButton);
        buttonPanel.add(speedButton);
        buttonPanel.add(setGButton);

        // Links: Simulation und Buttons
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.add(simPanel, BorderLayout.CENTER);
        leftPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Rechts: Eingaben und Beispiele
        JPanel beispielPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton[] beispielButtons = {
                new JButton("ein schwerer Körper"),
                new JButton("zwei schwere Körper"),
                new JButton("gleichschwere Körper")
        };
        beispielButtons[0].addActionListener(e -> {
            m1.setText("4"); m2.setText("2"); m3.setText("1");
            x1.setText("1"); x2.setText("0"); x3.setText("-1");
            y1.setText("0"); y2.setText("0"); y3.setText("0");
            vx1.setText("0"); vx2.setText("0.75"); vx3.setText("0");
            vy1.setText("0"); vy2.setText("0.5"); vy3.setText("0");
        });
        beispielButtons[1].addActionListener(e -> {
            m1.setText("4"); m2.setText("4"); m3.setText("1");
            x1.setText("0"); x2.setText("1"); x3.setText("-1");
            y1.setText("1"); y2.setText("-1"); y3.setText("0");
            vx1.setText("0.5"); vx2.setText("0.5"); vx3.setText("0");
            vy1.setText("0"); vy2.setText("0"); vy3.setText("0.7");
        });
        beispielButtons[2].addActionListener(e -> {
            m1.setText("3"); m2.setText("3"); m3.setText("3");
            x1.setText("0"); x2.setText("1"); x3.setText("-1");
            y1.setText("0"); y2.setText("0"); y3.setText("0");
            vx1.setText("0"); vx2.setText("0"); vx3.setText("0");
            vy1.setText("0"); vy2.setText("-1"); vy3.setText("1");
        });
        for (JButton b : beispielButtons) {
            beispielPanel.add(b);
        }

        JPanel rightPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        rightPanel.add(inputPanel);
        rightPanel.add(beispielPanel);

        frame.add(leftPanel, BorderLayout.WEST);
        frame.add(rightPanel, BorderLayout.CENTER);

        // Erste Simulation initialisieren
        initSimulation();

        frame.setVisible(true);
    }

    // Initialisiert Simulation und zeichnet die ersten Trails
    private void initSimulation() {
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
        simulation = createSimulationFromInputs();
        simulation.step(0, G);
        simPanel.resetTrails();
        simPanel.addInitialTrailPoints(simulation.getBodies());
        simPanel.repaint();
    }

    // Liest alle Textfelder aus und erstellt eine neue Simulation
    private Simulation createSimulationFromInputs() {
        Body[] bodies = new Body[3];
        double[] masses = {
                Double.parseDouble(m1.getText()),
                Double.parseDouble(m2.getText()),
                Double.parseDouble(m3.getText())
        };
        JTextField[] xs = { x1, x2, x3 }, ys = { y1, y2, y3 };
        JTextField[] vxs = { vx1, vx2, vx3 }, vys = { vy1, vy2, vy3 };
        for (int i = 0; i < 3; i++) {
            bodies[i] = new Body(
                    new Vector2D(Double.parseDouble(xs[i].getText()), Double.parseDouble(ys[i].getText())),
                    new Vector2D(Double.parseDouble(vxs[i].getText()), Double.parseDouble(vys[i].getText())),
                    masses[i]
            );
        }
        return new Simulation(bodies[0], bodies[1], bodies[2]);
    }

    // Inner class für das Zeichnen, Zoom, Pan und Trails
    private class DrawPanel extends JPanel {
        private double zoom = 1.0;
        private int offsetX = 0, offsetY = 0;
        private Point lastMousePos = null;
        private List<List<Vector2D>> trails = new ArrayList<>();

        public DrawPanel() {
            setBackground(Color.BLACK);
            setOpaque(true);
            addMouseWheelListener(e -> {
                zoom *= (e.getWheelRotation() < 0) ? 1.1 : 1/1.1;
                repaint();
            });
            addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    lastMousePos = e.getPoint();
                }
            });
            addMouseMotionListener(new MouseMotionAdapter() {
                public void mouseDragged(MouseEvent e) {
                    Point p = e.getPoint();
                    offsetX += p.x - lastMousePos.x;
                    offsetY += p.y - lastMousePos.y;
                    lastMousePos = p;
                    repaint();
                }
            });
            resetTrails();
        }

        public void resetTrails() {
            trails.clear();
            for (int i = 0; i < 3; i++) {
                trails.add(new ArrayList<>());
            }
        }

        public void addInitialTrailPoints(Body[] bodies) {
            for (int i = 0; i < bodies.length; i++) {
                trails.get(i).add(new Vector2D(bodies[i].getPosition().x, bodies[i].getPosition().y));
            }
        }

        public void addTrailPoints(Body[] bodies) {
            for (int i = 0; i < bodies.length; i++) {
                trails.get(i).add(new Vector2D(bodies[i].getPosition().x, bodies[i].getPosition().y));
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            Body[] bodies = simulation.getBodies();
            Color[] colors = { Color.GREEN, Color.YELLOW, Color.BLUE };

            // Trails zeichnen
            for (int i = 0; i < bodies.length; i++) {
                g2.setColor(colors[i].darker());
                List<Vector2D> trail = trails.get(i);
                for (int j = 1; j < trail.size(); j++) {
                    Vector2D p1 = trail.get(j - 1), p2 = trail.get(j);
                    int x1 = (int)((p1.x * 50 * zoom) + getWidth()/2 + offsetX);
                    int y1 = (int)((-p1.y * 50 * zoom) + getHeight()/2 + offsetY);
                    int x2 = (int)((p2.x * 50 * zoom) + getWidth()/2 + offsetX);
                    int y2 = (int)((-p2.y * 50 * zoom) + getHeight()/2 + offsetY);
                    g2.drawLine(x1, y1, x2, y2);
                }
            }

            // Planeten zeichnen
            for (int i = 0; i < bodies.length; i++) {
                Vector2D p = bodies[i].getPosition();
                int px = (int)((p.x * 50 * zoom) + getWidth()/2 + offsetX);
                int py = (int)((-p.y * 50 * zoom) + getHeight()/2 + offsetY);
                g2.setColor(colors[i]);
                g2.fillOval(px - 5, py - 5, 15, 15);
            }
        }
    }
}
