import java.awt.Color;
import java.awt.event.MouseListener;
import java.awt.event.MouseEvent;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;

public class GameWindow extends JFrame {

    private static final int LAYER_BOARD   = 0;
    private static final int LAYER_CARDS   = 1;
    private static final int LAYER_MENU    = 2;
    private static final int LAYER_PLAYERS = 3;

    private static final int MENU_PANEL_WIDTH = 200;

    private static final String BOARD_IMAGE = "board.jpg";

    private final JLabel boardLabel;
    private final JLabel menuLabel;

    private final JButton actButton;
    private final JButton rehearseButton;
    private final JButton moveButton;

    private final JLayeredPane pane;

    public GameWindow() {
        super("Deadwood");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        pane = getLayeredPane();

        ImageIcon boardIcon = new ImageIcon(BOARD_IMAGE);
        boardLabel = new JLabel(boardIcon);
        boardLabel.setBounds(0, 0, boardIcon.getIconWidth(), boardIcon.getIconHeight());
        pane.add(boardLabel, Integer.valueOf(LAYER_BOARD));

        int boardWidth  = Math.max(boardIcon.getIconWidth(), 0);
        int boardHeight = Math.max(boardIcon.getIconHeight(), 0);
        setSize(boardWidth + MENU_PANEL_WIDTH, Math.max(boardHeight, 400));

        int menuX = boardWidth + 10;

        menuLabel = new JLabel("MENU");
        menuLabel.setBounds(boardWidth + 40, 0, 100, 20);
        pane.add(menuLabel, Integer.valueOf(LAYER_MENU));

        actButton      = makeButton("ACT",      menuX, 30);
        rehearseButton = makeButton("REHEARSE", menuX, 60);
        moveButton     = makeButton("MOVE",     menuX, 90);

        pane.add(actButton,      Integer.valueOf(LAYER_MENU));
        pane.add(rehearseButton, Integer.valueOf(LAYER_MENU));
        pane.add(moveButton,     Integer.valueOf(LAYER_MENU));
    }

    private JButton makeButton(String text, int x, int y) {
        JButton button = new JButton(text);
        button.setBackground(Color.white);
        button.setBounds(x, y, 100, 20);
        button.addMouseListener(new BoardMouseListener());
        return button;
    }

    public JButton getActButton()      { return actButton; }
    public JButton getRehearseButton() { return rehearseButton; }
    public JButton getMoveButton()     { return moveButton; }
    public JLayeredPane getBoardPane() { return pane; }

    private static class BoardMouseListener implements MouseListener {
        public void mouseClicked(MouseEvent e)  {}
        public void mousePressed(MouseEvent e)  {}
        public void mouseReleased(MouseEvent e) {}
        public void mouseEntered(MouseEvent e)  {}
        public void mouseExited(MouseEvent e)   {}
    }
}
