public class Controller {
    private GameManager gameManager;
    private View view;
    private ActionParser parser;
    private Player activePlayer;
    private boolean gameRunning;  // for the run loop; flips false on END_GAME
    private boolean turnOver;     // set true when player ends their turn

    public static void main(String[] args) {
        GameManager gameManager = new GameManager();
        View view = new CLIView();
        Controller controller = new Controller(gameManager, view);
        controller.runGame();
    }

    public Controller(GameManager gameManager, View view) {
        this.gameManager = gameManager;
        this.view = view;
        this.parser = new ActionParser();
    }

    public void runGame() {
        // TODO
    }

    public void handleTurn(Player player) {
        // TODO
    }

    // hand raw user input string to appropriate handler
    public void processAction(String input) {
        Action action = parser.parse(input);
        if (action == Action.UNKNOWN) {
            view.showMessage("Unknown command. Type 'help' for available actions.");
            return;
        }
        // always available actions can skip the legality check
        if (!ALWAYS_AVAILABLE.contains(action) && !getLegalActions(activePlayer).contains(action)) {
            view.showMessage("That action isn't available right now. Type 'help' to see options.");
            return;
        }
        try {
            switch (action) {
                case WHO:       view.displayPlayerInfo(activePlayer); break;
                case PLAYERS:   displayAllPlayers(); break;
                case BOARD:     view.showBoard(gameManager.getBoard()); break;
                case MOVE:      doMove(); break;
                case WORK:      doWork(); break;
                case ACT:       doAct(); break;
                case REHEARSE:  doRehearse(); break;
                case UPGRADE:   doUpgrade(); break;
                case END_TURN:  doEndTurn(); break;
                case END_GAME:
                    gameRunning = false;
                    turnOver = true;
                    endGame();
                    break;
                case HELP:      showHelp(); break;
                default:
                    view.showMessage("Unknown command. Type 'help' for available actions.");
            }
        } catch (IllegalStateException e) {
            view.showMessage(e.getMessage());
        }
    }

    // actions that are always legal
    private static final java.util.Set<Action> ALWAYS_AVAILABLE = java.util.EnumSet.of(
        Action.WHO, Action.PLAYERS, Action.BOARD, Action.END_TURN, Action.END_GAME, Action.HELP
    );

    // compose legal action set for given player
    java.util.Set<Action> getLegalActions(Player player) {
        java.util.Set<Action> legal = java.util.EnumSet.copyOf(player.getLocation().availableActions());
        boolean onRole = player.getCurrentRole() != null;
        if (onRole) {
            legal.remove(Action.MOVE);
            legal.remove(Action.WORK);
        } else {
            legal.remove(Action.ACT);
            legal.remove(Action.REHEARSE);
        }
        if (player.hasMovedThisTurn()) {
            legal.remove(Action.MOVE);
        }
        return legal;
    }

    // action handlers

    private void displayAllPlayers() {
        Player[] players = gameManager.getPlayers();
        int activeIdx = -1;
        for (int i = 0; i < players.length; i++) {
            if (players[i] == activePlayer) {
                activeIdx = i;
                break;
            }
        }
        view.displayLocations(players, activeIdx);
    }

    private void doMove() {
        Area[] adjacent = activePlayer.getLocation().getAdjacentAreas();
        Area destination = view.promptMove(adjacent);
        if (destination == null) return;
        Area source = activePlayer.getLocation();
        activePlayer.move(destination);
        view.showMessage(activePlayer.getName() + " moved from "
            + source.getName() + " to " + destination.getName() + ".");
        String arrivalMsg = destination.onPlayerArrival(activePlayer);
        if (arrivalMsg != null) {
            view.showMessage(arrivalMsg);
        }
    }

    private void doWork() {
        if (!(activePlayer.getLocation() instanceof Set)) {
            throw new IllegalStateException("You are not on a set.");
        }
        Set here = (Set) activePlayer.getLocation();
        view.displaySetInfo(here);
        Role[] available = filterTakeableRoles(here.getAllRoles(), activePlayer);
        if (available.length == 0) {
            view.showMessage("No roles available for your rank.");
            return;
        }
        Role chosen = view.promptRole(available);
        if (chosen == null) return;
        activePlayer.takeRole(chosen);
        view.showMessage(activePlayer.getName() + " is now playing " + chosen.getName() + ".");
    }

    private void doAct() {
        ActResult result = activePlayer.act();
        view.showMessage(activePlayer.getName() + " rolled " + result.getRollValue()
            + " (total with chips: " + result.getTotalWithChips()
            + ", budget needed: " + result.getBudget() + ") — "
            + (result.isSuccess() ? "SUCCESS" : "FAIL"));
        if (result.isSceneWrapped()) {
            view.showMessage("That was the last shot! Scene wraps.");
            GameManager.endScene((Set) activePlayer.getLocation());
        }
    }

    private void doRehearse() {
        activePlayer.rehearse();
        view.showMessage(activePlayer.getName() + " rehearsed. Chips now: "
            + activePlayer.getCurrentRole().getRehearsalChips());
    }

    private void doUpgrade() {
        if (!(activePlayer.getLocation() instanceof CastingOffice)) {
            throw new IllegalStateException("You are not at the Casting Office.");
        }
        CastingOffice office = (CastingOffice) activePlayer.getLocation();
        view.displayUpgradeTable(office.getUpgradeTable());
        view.showMessage("Your current rank: " + activePlayer.getRank()
            + "  |  Dollars: $" + activePlayer.getDollars()
            + "  |  Credits: " + activePlayer.getCredits());
        int targetRank = view.promptUpgradeRank();
        String currency = view.promptCurrency();
        activePlayer.upgrade(targetRank, currency);
        view.showMessage(activePlayer.getName() + " is now rank " + targetRank + "!");
    }

    private void doEndTurn() {
        activePlayer.endTurn();
        turnOver = true;
    }

    private void showHelp() {
        view.showMessage("Available commands:");
        view.showMessage("  who / active     - show active player info");
        view.showMessage("  players          - show all player locations");
        view.showMessage("  board            - show the board");
        view.showMessage("  move             - move to an adjacent area");
        view.showMessage("  work             - take a role on the current set");
        view.showMessage("  act              - act on your current role");
        view.showMessage("  rehearse         - add a rehearsal chip");
        view.showMessage("  upgrade          - upgrade rank (at Casting Office)");
        view.showMessage("  end / end turn   - end your turn");
        view.showMessage("  end game         - end the game (testing)");
        view.showMessage("  help             - show this list");
    }

    // helpers

    // filter roles down to those the player is eligible for and that are available
    private Role[] filterTakeableRoles(Role[] all, Player player) {
        int count = 0;
        for (Role r : all) {
            if (r.canBeTakenBy(player)) count++;
        }
        Role[] filtered = new Role[count];
        int idx = 0;
        for (Role r : all) {
            if (r.canBeTakenBy(player)) filtered[idx++] = r;
        }
        return filtered;
    }

    public void nextTurn() {
        view.showMessage(gameManager.getActivePlayer().getName() + "'s turn is over.");
        gameManager.nextPlayer();
        activePlayer = gameManager.getActivePlayer();
        view.showMessage("It is now " + activePlayer.getName() + "'s turn.");
    }

    public void endGame() {
        view.showMessage("=== Game Over ===");
        view.showScores(gameManager.getPlayers());
    }

    public GameManager getGameManager() { return gameManager; }
    public View getView() { return view; }
    public Player getActivePlayer() { return activePlayer; }
    public void setActivePlayer(Player activePlayer) { this.activePlayer = activePlayer; }
    public boolean isGameRunning() { return gameRunning; }
    public boolean isTurnOver() { return turnOver; }
    public void setTurnOver(boolean turnOver) { this.turnOver = turnOver; }
    public void setGameRunning(boolean gameRunning) { this.gameRunning = gameRunning; }
}