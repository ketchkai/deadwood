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

    public void processAction(String action) {
        try {
            switch (action.trim().toLowerCase()) {
                case "act":
                    view.showMessage("you chose to act");
                    try {
                        ActResult result = activePlayer.act();
                        view.showMessage(activePlayer.getName() + " rolled " + result.getRollValue()
                            + " (total with chips: " + result.getTotalWithChips()
                            + ", budget: " + result.getBudget() + ") — "
                            + (result.isSuccess() ? "SUCCESS" : "FAIL"));
                        if (result.isSceneWrapped()) {
                            view.showMessage("That was the last shot! Scene wraps.");
                            GameManager.endScene((Set) activePlayer.getLocation());
                        }
                    } catch (IllegalStateException e) {
                        view.showMessage(e.getMessage());
                    }
                    break;
                case "move":
                    view.showMessage("you chose to move");
                    try {
                       activePlayer.move(view.promptMove(activePlayer.getLocation().getAdjacentAreas()));
                    } catch (IllegalStateException e) {
                        view.showMessage(e.getMessage());
                    }
                    break;
                case "rehearse":
                    view.showMessage("you chose to rehearse");
                    try {
                       activePlayer.rehearse();
                    } catch (IllegalStateException e) {
                        view.showMessage(e.getMessage());
                    }
                    break;
                case "upgrade":
                    view.showMessage("you chose to upgrade");
                    try {
                        if(activePlayer.getLocation() instanceof CastingOffice){
                            CastingOffice castOff = (CastingOffice)activePlayer.getLocation();
                            view.displayUpgradeTable(castOff.getUpgradeTable());
                            int rank = view.promptUpgradeRank();
                            String curency = view.promptCurrency();
                            activePlayer.upgrade(rank, curency);
                        }
                        else{
                            throw new IllegalStateException("you are not on the casting Office");
                        }
                    } catch (IllegalStateException e) {
                        view.showMessage(e.getMessage());
                    }
                    break;
                case "take role":
                    view.showMessage("you chose to take a role");
                    try {
                        if(activePlayer.getLocation() instanceof Set){
                            Set here = (Set)activePlayer.getLocation();
                            view.displaySetInfo(here);
                            Role[] allRoles = here.getAllRoles();
                            activePlayer.takeRole(view.promptRole(allRoles));
                        }
                        else{
                            throw new IllegalStateException("you are not on a set");
                        }
                    } catch (IllegalStateException e) {
                        view.showMessage(e.getMessage());
                    }
                    break;
                case "end turn":
                    nextTurn();
                    activePlayer = gameManager.getActivePlayer();
                    break;
                default:
                    //view.promptAction();
            }
        }catch (IllegalStateException e) {
            view.showMessage(e.getMessage());
            //view.promptAction();
        }
    }

    public void nextTurn() {
        view.showMessage(gameManager.getActivePlayer() + "'s turn is over");
        gameManager.nextPlayer();
        view.showMessage("it is now " + gameManager.getActivePlayer() + "'s turn");
    }

    public void endGame() {
        view.showMessage("and thats the game!");
        view.showScores(gameManager.getPlayers());

    }

    public GameManager getGameManager() { return gameManager; }
    public View getView() { return view; }
    public Player getActivePlayer() { return activePlayer; }
    public void setActivePlayer(Player activePlayer) { this.activePlayer = activePlayer; }
}