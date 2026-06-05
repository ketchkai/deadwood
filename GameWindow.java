import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

public class GameWindow extends JFrame {

    private static final int LAYER_BOARD   = 0;
    private static final int LAYER_CARDS   = 1;
    private static final int LAYER_SHOTS   = 2;
    private static final int LAYER_PLAYERS = 3;

    private static final int BOARD_W = 1200;
    private static final int BOARD_H = 900;
    private static final int MENU_PANEL_WIDTH = 260;

    private static final int DIE_SIZE = 40;
    private static final String BOARD_IMAGE = "board.jpg";

    private final JLayeredPane boardPane;
    private final JLabel boardLabel;

    private final List<JLabel> cardLabels   = new ArrayList<>();
    private final List<JLabel> shotLabels    = new ArrayList<>();
    private final List<JLabel> playerLabels  = new ArrayList<>();

    private final JLabel statDieLabel;
    private final JLabel statTextLabel;
    private final JLabel dayLabel;
    private final JLabel menuPrompt;
    private final JPanel menuButtons;
    private final javax.swing.JTextArea messageArea;

    public GameWindow() {
        super("Deadwood");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        boardPane = new JLayeredPane();
        boardPane.setPreferredSize(new Dimension(BOARD_W, BOARD_H));

        ImageIcon boardIcon = loadIcon(BOARD_IMAGE, BOARD_W, BOARD_H);
        boardLabel = new JLabel(boardIcon);
        boardLabel.setBounds(0, 0, BOARD_W, BOARD_H);
        boardPane.add(boardLabel, Integer.valueOf(LAYER_BOARD));

        JScrollPane scroll = new JScrollPane(boardPane);
        scroll.setPreferredSize(new Dimension(900, 760));
        add(scroll, BorderLayout.CENTER);

        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(MENU_PANEL_WIDTH, BOARD_H));
        side.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        side.setBackground(new Color(0x2b, 0x20, 0x16));

        dayLabel = new JLabel("Deadwood Studios");
        dayLabel.setForeground(Color.WHITE);
        dayLabel.setFont(dayLabel.getFont().deriveFont(Font.BOLD, 16f));
        dayLabel.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        side.add(dayLabel);
        side.add(Box.createVerticalStrut(10));

        JPanel statPanel = new JPanel();
        statPanel.setLayout(new BorderLayout(8, 0));
        statPanel.setBackground(new Color(0x3a, 0x2c, 0x1e));
        statPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        statPanel.setMaximumSize(new Dimension(MENU_PANEL_WIDTH, 70));
        statPanel.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        statDieLabel = new JLabel();
        statDieLabel.setPreferredSize(new Dimension(DIE_SIZE, DIE_SIZE));
        statPanel.add(statDieLabel, BorderLayout.WEST);
        statTextLabel = new JLabel();
        statTextLabel.setForeground(Color.WHITE);
        statTextLabel.setVerticalAlignment(SwingConstants.TOP);
        statPanel.add(statTextLabel, BorderLayout.CENTER);
        side.add(statPanel);
        side.add(Box.createVerticalStrut(14));

        menuPrompt = new JLabel("Welcome");
        menuPrompt.setForeground(Color.WHITE);
        menuPrompt.setFont(menuPrompt.getFont().deriveFont(Font.BOLD, 13f));
        menuPrompt.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        side.add(menuPrompt);
        side.add(Box.createVerticalStrut(8));

        menuButtons = new JPanel();
        menuButtons.setLayout(new BoxLayout(menuButtons, BoxLayout.Y_AXIS));
        menuButtons.setBackground(new Color(0x2b, 0x20, 0x16));
        menuButtons.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        side.add(menuButtons);
        side.add(Box.createVerticalStrut(16));

        messageArea = new javax.swing.JTextArea();
        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setBackground(new Color(0x3a, 0x2c, 0x1e));
        messageArea.setForeground(new Color(0xcc, 0xbb, 0x99));
        messageArea.setFont(messageArea.getFont().deriveFont(12f));
        messageArea.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        messageArea.setAlignmentX(JLabel.LEFT_ALIGNMENT);
        messageArea.setMaximumSize(new Dimension(MENU_PANEL_WIDTH, 200));
        side.add(messageArea);
        side.add(Box.createVerticalGlue());

        add(side, BorderLayout.EAST);

        pack();
        setLocationRelativeTo(null);
    }

    public void setDayText(String text) {
        dayLabel.setText(text);
    }

    public void showMessage(String message) {
        if (message == null) return;
        messageArea.setText(message);
    }

    public void setPrompt(String prompt) {
        menuPrompt.setText(prompt == null ? "" : prompt);
    }

    public void setMenuOptions(String prompt, List<String> labels, Consumer<Integer> onChoice) {
        setPrompt(prompt);
        menuButtons.removeAll();
        for (int i = 0; i < labels.size(); i++) {
            final int idx = i;
            JButton b = new JButton(labels.get(i));
            b.setAlignmentX(JButton.LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(MENU_PANEL_WIDTH - 24, 30));
            b.addActionListener(e -> onChoice.accept(idx));
            menuButtons.add(b);
            menuButtons.add(Box.createVerticalStrut(6));
        }
        menuButtons.revalidate();
        menuButtons.repaint();
    }

    public void clearMenu() {
        menuButtons.removeAll();
        menuButtons.revalidate();
        menuButtons.repaint();
    }

    public void setActivePlayer(Player p) {
        if (p == null) {
            statDieLabel.setIcon(null);
            statTextLabel.setText("");
            return;
        }
        statDieLabel.setIcon(loadIcon(diePath(p.getDieColor(), p.getRank()), DIE_SIZE, DIE_SIZE));
        int chips = (p.getCurrentRole() != null) ? p.getCurrentRole().getRehearsalChips() : 0;
        statTextLabel.setText("<html><b>" + p.getName() + "</b><br>"
            + "Rank " + p.getRank() + " &nbsp; $" + p.getDollars()
            + " &nbsp; " + p.getCredits() + "cr<br>"
            + "chips: " + chips + "</html>");
    }

    public void render(GameManager model) {
        if (model == null || model.getBoard() == null) return;
        clearDynamic();
        Board board = model.getBoard();

        for (Set set : board.getSets()) {
            java.awt.Rectangle a = set.getArea();
            SceneCard card = set.getSceneCard();
            if (card != null && a != null) {
                String img = card.isFaceUp()
                    ? "Cards/" + card.getImage()
                    : "Cardback.png";
                addLabel(cardLabels, img, a.x, a.y, a.width, a.height, LAYER_CARDS);
            }
            java.awt.Rectangle[] takes = set.getTakeAreas();
            if (card != null && takes != null) {
                int remaining = set.getShotMarkers();
                for (int i = 0; i < takes.length && i < remaining; i++) {
                    java.awt.Rectangle t = takes[i];
                    addLabel(shotLabels, "shot.png", t.x, t.y, t.width, t.height, LAYER_SHOTS);
                }
            }
        }

        Player[] players = model.getPlayers();
        if (players != null) {
            for (Player p : players) {
                placePlayer(p);
            }
        }

        boardPane.revalidate();
        boardPane.repaint();
    }

    private void placePlayer(Player p) {
        String path = diePath(p.getDieColor(), p.getRank());
        int x, y;
        Role role = p.getCurrentRole();
        if (role != null && role.getArea() != null) {
            java.awt.Rectangle r = role.getArea();
            if (role instanceof OnCardRole) {
                java.awt.Rectangle cardPos = ((Set) p.getLocation()).getArea();
                x = (cardPos != null ? cardPos.x : 0) + r.x;
                y = (cardPos != null ? cardPos.y : 0) + r.y;
            } else {
                x = r.x;
                y = r.y;
            }
        } else {
            java.awt.Rectangle area = p.getLocation() != null ? p.getLocation().getArea() : null;
            int offset = indexBump(p);
            x = (area != null ? area.x : 0) + 8 + offset;
            y = (area != null ? area.y : 0) + 8;
        }
        addLabel(playerLabels, path, x, y, DIE_SIZE, DIE_SIZE, LAYER_PLAYERS);
    }

    private int indexBump(Player p) {
        return Math.abs(p.getName().hashCode() % 5) * 16;
    }

    private void addLabel(List<JLabel> bucket, String imgPath, int x, int y, int w, int h, int layer) {
        ImageIcon icon = loadIcon(imgPath, w, h);
        JLabel label = new JLabel(icon);
        label.setBounds(x, y, w, h);
        boardPane.add(label, Integer.valueOf(layer));
        bucket.add(label);
    }

    private void clearDynamic() {
        removeAll(cardLabels);
        removeAll(shotLabels);
        removeAll(playerLabels);
    }

    private void removeAll(List<JLabel> bucket) {
        for (JLabel l : bucket) boardPane.remove(l);
        bucket.clear();
    }

    private static String diePath(String color, int rank) {
        String c = (color == null || color.isEmpty()) ? "b" : color;
        int r = Math.max(1, Math.min(6, rank));
        return "Dice/" + c + r + ".png";
    }

    private static ImageIcon loadIcon(String path, int w, int h) {
        ImageIcon raw = new ImageIcon(path);
        if (raw.getIconWidth() <= 0) {
            return new ImageIcon();
        }
        if (w <= 0 || h <= 0) return raw;
        Image scaled = raw.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }
}
