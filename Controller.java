public class Controller {
    private GameManager gameManager;
    private View view;
    private Player activePlayer;

    public static void main(String[] args) {
        GameManager gameManager = new GameManager();
        View view = new CLIView();
        Controller controller = new Controller(gameManager, view);
        controller.runGame();
    }

    public Controller(GameManager gameManager, View view) {
        this.gameManager = gameManager;
        this.view = view;
    }
    
    public void runGame() {}

    public void handleTurn(Player player) {}

    public void processAction(String action) {}

    public void nextTurn() {}

    public void endGame() {}

    public GameManager getGameManager() { return gameManager; }
    public View getView() { return view; }
    public Player getActivePlayer() { return activePlayer; }
    public void setActivePlayer(Player activePlayer) { this.activePlayer = activePlayer; }
}