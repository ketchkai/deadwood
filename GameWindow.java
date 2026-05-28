import java.awt.Color;

import javax.swing.*;
import java.awt.event.*;

import org.w3c.dom.events.MouseEvent;

public class GameWindow extends JFrame{
    
    JLabel boardl;
    JLabel[] cardls;
    JLabel[] playerls;
    JLabel buttonMenu;
    
    JButton actB;
    JButton rehearseB;
    JButton moveB;

    JLayeredPane pane;

    public GameWindow(int playerCount){
        super("Deadwood");

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        pane = getLayeredPane();

        boardl = new JLabel();
        // update the string to have the actual file name
        ImageIcon icon = new ImageIcon("");
        boardl.setIcon(icon);
        boardl.setBounds(0, 0, icon.getIconWidth(), icon.getIconHeight());

        pane.add(boardl, 0);

        //this makes the window the hight of the board
        //and the width of the board + 200
        setSize(icon.getIconWidth()+200, icon.getIconHeight());

        //adding cards
        cardls = new JLabel[10];
        for(int i = 0; i < cardls.length;i++){
            //need to configer this so it selects cards 1 after another
            ImageIcon cIcon = new ImageIcon("");
            cardls[i].setIcon(cIcon);
            // this will need to be changed so it lands accuratly
            cardls[i].setBounds(i, i, i, i);
            cardls[i].setOpaque(true);

            pane.add(cardls[i],1);
        }

        playerls = new JLabel[playerCount];
        for(int i = 0; i < playerls.length;i++){
            //configure this to cycle between colors
            ImageIcon pIcon = new ImageIcon(""); 
            playerls[i].setIcon(pIcon);
            // this will need to be changed so it lands accuratly
            playerls[i].setBounds(i, i, i, i);
            playerls[i].setVisible(false);
            pane.add(playerls[i], 3);
        }
        
        buttonMenu = new JLabel("MENU");
        buttonMenu.setBounds(icon.getIconWidth()+40, 0, 100, 20);
        pane.add(buttonMenu, 2);

        actB = new JButton("ACT");
        actB.setBackground(Color.white);
        actB.setBounds(icon.getIconWidth()+10, 30,100, 20);
        actB.addMouseListener(new boardMouseListener());

        rehearseB = new JButton("REHEARSE");
        rehearseB.setBackground(Color.white);
        rehearseB.setBounds(icon.getIconWidth()+10, 60,100, 20);
        rehearseB.addMouseListener(new boardMouseListener());

        moveB = new JButton("MOVE");
        moveB.setBackground(Color.white);
        moveB.setBounds(icon.getIconWidth()+10, 90,100, 20);
        moveB.addMouseListener(new boardMouseListener());

        pane.add(actB, 2);
        pane.add(rehearseB, 2);
        pane.add(moveB, 2);
    }

    class boardMouseListener implements MouseListener{
  
      // Code for the different button clicks
      public void mouseClicked(MouseEvent e) {
           
      }
      public void mousePressed(MouseEvent e) {
      }
      public void mouseReleased(MouseEvent e) {
      }
      public void mouseEntered(MouseEvent e) {
      }
      public void mouseExited(MouseEvent e) {
      }
   }
}
