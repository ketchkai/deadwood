package DeadWoodBordGame;

public class GameManager {
    private int currentDay;
    private int maxDays;
    private Player[] players;
    private Board board;
    private Deck deck;

    public void newGame(int numPlayers) {}

    public void endScene(Set set) {}

    public void payWrapBonuses(Set set) {}

    public void endDay() {}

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