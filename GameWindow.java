import java.awt.Color;
import java.awt.event.MouseListener;
import java.awt.event.MouseEvent;

import javax.swing.Icon;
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

    //these are for card and player placment
    //these arrays will store the x and y locations
    //first two ints place the cards the rest place
    //players that arn't in roles
    //trailers and casting ofice don't have cards
    //and thus it skips to player locations
    private static final int[] TRAIN_STATION_LOCATION ={};
    private static final int[] JAIL_LOCATION ={};
    private static final int[] MAIN_STREET_LOCATION ={};
    private static final int[] GENERAL_STORE_LOCATION ={};
    private static final int[] SALOON_LOCATION ={};
    private static final int[] RANCH_LOCATION ={};
    private static final int[] BANK_LOCATION ={};
    private static final int[] SECRET_HIDEOUT_LOCATION ={};
    private static final int[] CHURCH_LOCATION ={};
    private static final int[] HOTEL_LOCATION ={};
    private static final int[] TRAILERS_LOCATION ={};
    private static final int[] CASTUNG_OFFICE_LOCATION ={};

    private JLabel[] players;

    private JLabel tranStationCard;
    private JLabel jailCard;
    private JLabel mainStreetCard;
    private JLabel generalStoreCard;
    private JLabel saloonCard;
    private JLabel ranchCard;
    private JLabel bankCard;
    private JLabel secrectHideotCard;
    private JLabel churchCard;
    private JLabel hotelCard;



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


    public class BoardMouseListener implements MouseListener {
        public void mouseClicked(MouseEvent e)  {
            if(e.getComponent() == actButton){
                //return act to prompt action
            }else if(e.getComponent() == moveButton){
               //return move to prompt action 
            }else if(e.getComponent() == rehearseButton){
                //return rehearse to prompt action
            }
        }
        public void mousePressed(MouseEvent e)  {}
        public void mouseReleased(MouseEvent e) {}
        public void mouseEntered(MouseEvent e)  {}
        public void mouseExited(MouseEvent e)   {}
    }
    //this will be done by the controler through the view
    //after the move has alredy been validated and prefomed 
    //by the game manager
    public void movePlayer(int playNum, String location){
        JLabel player = players[playNum];
        switch(location){
            case "train station":
                player.setLocation(TRAIN_STATION_LOCATION[2], TRAIN_STATION_LOCATION[3]);
                break;
            case "jail":
                player.setLocation(JAIL_LOCATION[2], JAIL_LOCATION[3]);
                break;
            case "main street":
                player.setLocation(MAIN_STREET_LOCATION[2], MAIN_STREET_LOCATION[3]);
                break;
            case "general store":
                player.setLocation(GENERAL_STORE_LOCATION[2], GENERAL_STORE_LOCATION[3]);
                break;
            case "saloon":
                player.setLocation(SALOON_LOCATION[2], SALOON_LOCATION[3]);
                break;
            case "ranch":
                player.setLocation(RANCH_LOCATION[2], RANCH_LOCATION[3]);
                break;
            case "bank":
                player.setLocation(BANK_LOCATION[2], BANK_LOCATION[3]);
                break;
            case "secret hideout":
                player.setLocation(SECRET_HIDEOUT_LOCATION[2], SECRET_HIDEOUT_LOCATION[3]);
                break;
            case "church":
                player.setLocation(CHURCH_LOCATION[2], CHURCH_LOCATION[3]);
                break;
            case "hotel":
                player.setLocation(HOTEL_LOCATION[2], HOTEL_LOCATION[3]);
                break;
        }
    }

    public void addPlayer(String name){
        //name curntly doen't do anythign 
        // but might be nessicary if we want a score board
        char color;
        int count = 0;
        while(count < players.length){
            if(players[count] == null){
                break;
            }
            count++;
        }
        switch (count) {
            case 0:
                color = 'b';
                break;
            case 1:
                color = 'c';
                break;
            case 2:
                color = 'g';
                break;
            case 3:
                color = 'o';
                break;
            case 4:
                color = 'p';
                break;
            case 5:
                color = 'r';
                break;
            case 6:
                color = 'v';
                break;
            case 7:
                color = 'w';
                break;
            case 8:
                color = 'y';
                break;
            default:
                color = 'b';
        }
        ImageIcon die = new ImageIcon("Dice\\" + color + "1.png");
        JLabel player = new JLabel(die);
        player.setBounds(TRAILERS_LOCATION[0], TRAILERS_LOCATION[1], die.getIconWidth(), die.getIconHeight());
        pane.add(player, LAYER_PLAYERS);

    }

    public void setPlayerCount(int count){
        players = new JLabel[count];
    }
    
    public void removeSceneCard(String location){
        switch(location){
            case "train station":
                pane.remove(tranStationCard);
                break;
            case "jail":
                pane.remove(jailCard);
                break;
            case "main street":
                pane.remove(mainStreetCard);
                break;
            case "general store":
                pane.remove(generalStoreCard);
                break;
            case "saloon":
                pane.remove(saloonCard);
                break;
            case "ranch":
                pane.remove(ranchCard);
                break;
            case "bank":
                pane.remove(bankCard);
                break;
            case "secret hideout":
                pane.remove(secrectHideotCard);
                break;
            case "church":
                pane.remove(churchCard);
                break;
            case "hotel":
                pane.remove(hotelCard);
                break;
        }
        
    }

    public void addSceneCard(String image, String destination){
        ImageIcon cardImage = new ImageIcon(image);
        JLabel newCard = new JLabel(cardImage);
        switch(destination){
            case "train station":
                newCard.setBounds(TRAIN_STATION_LOCATION[0], TRAIN_STATION_LOCATION[1], 
                    cardImage.getIconWidth(), cardImage.getIconHeight()
                );
                tranStationCard = newCard;
                break;
            case "jail":
                newCard.setBounds(JAIL_LOCATION[0], JAIL_LOCATION[1], 
                    cardImage.getIconWidth(), cardImage.getIconHeight()
                );
                jailCard = newCard;
                break;
            case "main street":
                newCard.setBounds(MAIN_STREET_LOCATION[0], MAIN_STREET_LOCATION[1], 
                    cardImage.getIconWidth(), cardImage.getIconHeight()
                );
                mainStreetCard = newCard;
                break;
            case "general store":
                newCard.setBounds(GENERAL_STORE_LOCATION[0], GENERAL_STORE_LOCATION[1], 
                    cardImage.getIconWidth(), cardImage.getIconHeight()
                );
                generalStoreCard = newCard;
                break;
            case "saloon":
                newCard.setBounds(SALOON_LOCATION[0], SALOON_LOCATION[1], 
                    cardImage.getIconWidth(), cardImage.getIconHeight()
                );
                saloonCard = newCard;
                break;
            case "ranch":
                newCard.setBounds(RANCH_LOCATION[0], RANCH_LOCATION[1], 
                    cardImage.getIconWidth(), cardImage.getIconHeight()
                );
                ranchCard = newCard;
                break;
            case "bank":
                newCard.setBounds(BANK_LOCATION[0], BANK_LOCATION[1], 
                    cardImage.getIconWidth(), cardImage.getIconHeight()
                );
                bankCard = newCard;
                break;
            case "secret hideout":
                newCard.setBounds(SECRET_HIDEOUT_LOCATION[0], SECRET_HIDEOUT_LOCATION[1], 
                    cardImage.getIconWidth(), cardImage.getIconHeight()
                );
                secrectHideotCard = newCard;
                break;
            case "church":
                newCard.setBounds(CHURCH_LOCATION[0], CHURCH_LOCATION[1], 
                    cardImage.getIconWidth(), cardImage.getIconHeight()
                );
                churchCard = newCard;
                break;
            case "hotel":
                newCard.setBounds(HOTEL_LOCATION[0], HOTEL_LOCATION[1], 
                    cardImage.getIconWidth(), cardImage.getIconHeight()
                );
                hotelCard = newCard;
                break;
        }
        pane.add(newCard, LAYER_CARDS);
    }
}
