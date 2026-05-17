import java.util.Arrays;

public class GameManager {
    private int currentDay;
    private int maxDays;
    private Player[] players;
    private Board board;
    private Deck deck;
    private int activePlayerIndex;

    public void newGame(int numPlayers) {}

    public void endScene(Set set){
        payWrapBonuses(set);
        set.removeSceneCard();
        int count = 0;
        for(Area location : board.getAreas()){
            if(location instanceof Set){
                Set toCheck = (Set)location;
                count += (toCheck.isWrapped()? 0 : 1);
            }
        }
        if(count <= 1){
            //endDay();  TODO
        }
    }

    public void payWrapBonuses(Set set) {
        Player[] onCardPlayers = new Player[set.getSceneCard().getOnCardRoles().length];
        Player[] offCardPlayers = new Player[set.getOffCardRoles().length];
        int index = 0;
        for(Role role : set.getSceneCard().getOnCardRoles()){
            onCardPlayers[index] = role.getOccupant();
            index++;
        }
        //TODO: roles should always be stored in deceding order of rankRequired or this needs to get sorted that way
        index = 0;
        for(Role role : set.getOffCardRoles()){
            offCardPlayers[index] = role.getOccupant();
            index++;
        }
        //checking if there is a player on the card
        if(set.getSceneCard().isEmpty()){
            //if there isn't no one gets payed
            return;
        }
        //rolling for card bonesses
        int[] cardBonesses = new int[set.getSceneCard().getBudget()];
        for(int i = 0; i < cardBonesses.length; i++){
            cardBonesses[i] = Dice.roll();
        }
        Arrays.sort(cardBonesses);
        //paying out on card bonesses
        index = 0;
        for(int i = cardBonesses.length - 1; i > 0 ; i--){
            if(onCardPlayers[index] != null){
                onCardPlayers[index].setDollars(onCardPlayers[index].getDollars() + cardBonesses[i]);
            }
            if(index > onCardPlayers.length - 1){
                index++;
            }else{
                index = 0;
            }
        }
        //payouts for the offCardPlayers
        for(Player player : offCardPlayers){
            if(player != null){
                player.setDollars(player.getDollars() + player.getCurrentRole().getRankRequired());
            }
        }
    }

    public void endDay() {
        // the ++ increments currentDay befor making the compairisn 
        if(++currentDay != maxDays){
            for(Player player : players){
                player.setLocation(board.getTrailers());
            }
        }else{
            endGame();
        }
    }

    public void setupBoard() {}
    
    public void startDay() {}
    
    public Player getActivePlayer() {
        if (players == null || players.length == 0) return null;
        return players[activePlayerIndex];
    }

    public void nextPlayer() {
        if (players == null || players.length == 0) return;
        activePlayerIndex = (activePlayerIndex + 1) % players.length;
    }

    public void endGame() {}

    public int getCurrentDay() { return currentDay; }
    public void setCurrentDay(int currentDay) { this.currentDay = currentDay; }
    public int getMaxDays() { return maxDays; }
    public void setMaxDays(int maxDays) { this.maxDays = maxDays; }
    public Player[] getPlayers() { return players; }
    public void setPlayers(Player[] players) { this.players = players; }
    public Board getBoard() { return board; }
    public void setBoard(Board board) { this.board = board; }
    public Deck getDeck() { return deck; }
    public void setDeck(Deck deck) { this.deck = deck; }
}