import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SwingChatClient extends JFrame implements MessageContainer {

    private final Color COLOR_BG = new Color(10, 10, 14);
    private final Color COLOR_PANEL = new Color(18, 18, 24);
    private final Color COLOR_NEON_CYAN = new Color(0, 255, 204);
    private final Color COLOR_NEON_PINK = new Color(255, 0, 127);
    private final Color COLOR_TEXT = new Color(230, 230, 240);
    private final Color COLOR_MUTED = new Color(100, 100, 120);
    private final Font FONT_UI = new Font("Segoe UI", Font.BOLD, 12);
    private final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 13);

    private JTextField txtMessageInput;
    private JTextArea txtChatArea;
    private CyberButton btnSend;

    private MulticastLink link;
    private String nickname;
    private int mouseX, mouseY;

    public SwingChatClient(String nickname) {
        this.nickname = nickname;
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0));
        setSize(800, 600);
        setLocationRelativeTo(null);

        JPanel mainContainer = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_BG);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
                g2.dispose();
            }
        };
        mainContainer.setOpaque(false);
        setContentPane(mainContainer);

        buildHeader();
        buildUI();

        try {
            this.link = new MulticastLink(nickname, this);
            appendLog("[SYSTEM] Multicast Socket vinculado ao grupo 230.0.0.0:4321");
        } catch (IOException e) {
            appendLog("[SYS_ERR] Falha de I/O no Multicast: " + e.getMessage());
        }
    }

    private void buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(0, 40));
        header.setBorder(new EmptyBorder(10, 20, 0, 20));

        JLabel title = new JLabel("P2P :: MULTICAST NODE (" + nickname + ")");
        title.setForeground(COLOR_NEON_CYAN);
        title.setFont(new Font("Consolas", Font.BOLD, 14));
        header.add(title, BorderLayout.WEST);

        JButton btnClose = new JButton("X");
        btnClose.setOpaque(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setBorderPainted(false);
        btnClose.setForeground(COLOR_MUTED);
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 16));
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnClose.setForeground(COLOR_NEON_PINK); }
            public void mouseExited(MouseEvent e) { btnClose.setForeground(COLOR_MUTED); }
        });
        btnClose.addActionListener(e -> System.exit(0));
        header.add(btnClose, BorderLayout.EAST);

        header.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { mouseX = e.getX(); mouseY = e.getY(); }
        });
        header.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                setLocation(getLocation().x + e.getX() - mouseX, getLocation().y + e.getY() - mouseY);
            }
        });

        add(header, BorderLayout.NORTH);
    }

    private void buildUI() {
        JPanel pnlCenter = new JPanel(new BorderLayout(0, 20));
        pnlCenter.setOpaque(false);
        pnlCenter.setBorder(new EmptyBorder(20, 20, 20, 20));

        txtChatArea = new JTextArea();
        txtChatArea.setEditable(false);
        txtChatArea.setBackground(COLOR_PANEL);
        txtChatArea.setForeground(COLOR_TEXT);
        txtChatArea.setFont(FONT_MONO);
        txtChatArea.setLineWrap(true);
        txtChatArea.setBorder(new EmptyBorder(15, 15, 15, 15));

        JScrollPane scrollPane = new JScrollPane(txtChatArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_PANEL, 2));
        scrollPane.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            protected void configureScrollBarColors() { this.thumbColor = COLOR_MUTED; this.trackColor = COLOR_PANEL; }
            protected JButton createDecreaseButton(int orientation) { return new JButton() { public Dimension getPreferredSize() { return new Dimension(0,0); }}; }
            protected JButton createIncreaseButton(int orientation) { return new JButton() { public Dimension getPreferredSize() { return new Dimension(0,0); }}; }
        });
        pnlCenter.add(scrollPane, BorderLayout.CENTER);

        JPanel pnlBottom = new JPanel(new BorderLayout(15, 0));
        pnlBottom.setOpaque(false);

        txtMessageInput = new JTextField() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_PANEL);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                super.paintComponent(g);
                g2.dispose();
            }
        };
        txtMessageInput.setOpaque(false);
        txtMessageInput.setForeground(COLOR_TEXT);
        txtMessageInput.setCaretColor(COLOR_NEON_PINK);
        txtMessageInput.setFont(FONT_MONO);
        txtMessageInput.setBorder(new EmptyBorder(5, 15, 5, 15));
        txtMessageInput.setPreferredSize(new Dimension(0, 45));

        btnSend = new CyberButton("TX >", COLOR_NEON_CYAN);
        btnSend.setPreferredSize(new Dimension(100, 45));

        pnlBottom.add(txtMessageInput, BorderLayout.CENTER);
        pnlBottom.add(btnSend, BorderLayout.EAST);
        pnlCenter.add(pnlBottom, BorderLayout.SOUTH);

        add(pnlCenter, BorderLayout.CENTER);

        btnSend.addActionListener(e -> executeTX());
        txtMessageInput.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) executeTX();
            }
        });
    }

    private class CyberButton extends JButton {
        private Color baseColor;
        private boolean hovered = false;

        public CyberButton(String text, Color baseColor) {
            super(text);
            this.baseColor = baseColor;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(hovered ? baseColor.brighter() : baseColor);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
            g2.setColor(COLOR_BG);
            g2.setFont(FONT_UI);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    private void executeTX() {
        String data = txtMessageInput.getText().trim();
        if (data.isEmpty() || link == null) return;

        try {
            link.send(data);
            txtMessageInput.setText("");
        } catch (IOException ex) {
            appendLog("[SYS_ERR] " + ex.getMessage());
        }
    }

    @Override
    public void newMessage(String message) {
        // Dispatch EDT para evitar Invalid Thread Access (Race Condition no Swing)
        SwingUtilities.invokeLater(() -> {
            if (message == null || message.trim().isEmpty()) return;
            appendLog(message);
        });
    }

    private void appendLog(String log) {
        String ts = new SimpleDateFormat("HH:mm:ss").format(new Date());
        txtChatArea.append(String.format("[%s] %s\n", ts, log));
        txtChatArea.setCaretPosition(txtChatArea.getDocument().getLength());
    }

    public static void main(String[] args) {
        // Interrompe execução na Thread Principal para solicitar entrada de identificador
        String nick = JOptionPane.showInputDialog(null, "Digite seu Nickname:", "Configuração de Node", JOptionPane.QUESTION_MESSAGE);

        if (nick == null || nick.trim().isEmpty()) {
            System.exit(0);
        }

        // Inicializa GUI no Event Dispatch Thread
        SwingUtilities.invokeLater(() -> new SwingChatClient(nick.trim()).setVisible(true));
    }
}