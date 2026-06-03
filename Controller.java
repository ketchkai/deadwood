public class Controller {
    private GameManager gameManager;
    private View view;
    private ActionParser parser;
    private boolean gameRunning;   // controls the runGame() main loop
    private boolean turnOver;      // set true when current player's turn ends

    // actions that are always legal regardless of location or player state
    private static final java.util.Set<Action> ALWAYS_AVAILABLE = java.util.EnumSet.of(
        Action.WHO, Action.PLAYERS, Action.BOARD, Action.END_TURN, Action.END_GAME, Action.HELP
    );

    public static void main(String[] args) {
        GameManager gameManager = new GameManager();
        View view = null;
        String mode = (args.length > 0) ? args[0] : "gui";
        if (mode.equals("text")) {
            view = new CLIView();
            Controller controller = new Controller(gameManager, view);
            controller.runGameTextBased();
        } else {
            view = new GUIView();
            Controller controller = new Controller(gameManager, view);
            controller.runGameGUI(); 
        }
        
    }

    public Controller(GameManager gameManager, View view) {
        this.gameManager = gameManager;
        this.view = view;
        this.parser = new ActionParser();
    }
    
    public void runGameGUI() {
        try {
            String[] names = collectPlayerNames();
            gameManager.newGame(names);
        } catch (Exception e) {
            view.showMessage("Failed to start game: " + e.getMessage());
            return;
        }
        System.out.println("=== WELCOME TO DEADWOOD STUDIOS ===");
        System.out.println("Day 1 begins. " + gameManager.getPlayers().length
            + " players, " + gameManager.getMaxDays() + " days total.");
        
        while (gameRunning && !gameManager.isGameEnded()) {
            handleTurn(gameManager.getActivePlayer());
            if (gameManager.isGameEnded() || !gameRunning) break;
            if (gameManager.isDayJustEnded()) {
                view.showMessage("");
                view.showMessage("=== DAY " + gameManager.getCurrentDay() + " BEGINS ===");
                gameManager.clearDayJustEnded();
            }
            gameManager.nextPlayer();
        }

        endGame();
    }


    public void runGameTextBased() {
        view.showMessage("=== WELCOME TO DEADWOOD STUDIOS ===");
        try {
            String[] names = collectPlayerNames();
            gameManager.newGame(names);
        } catch (Exception e) {
            view.showMessage("Failed to start game: " + e.getMessage());
            return;
        }
        view.showMessage("");
        view.showMessage("Day 1 begins. " + gameManager.getPlayers().length
            + " players, " + gameManager.getMaxDays() + " days total.");

        gameRunning = true;
        while (gameRunning && !gameManager.isGameEnded()) {
            handleTurn(gameManager.getActivePlayer());
            if (gameManager.isGameEnded() || !gameRunning) break;
            if (gameManager.isDayJustEnded()) {
                view.showMessage("");
                view.showMessage("=== DAY " + gameManager.getCurrentDay() + " BEGINS ===");
                gameManager.clearDayJustEnded();
            }
            gameManager.nextPlayer();
        }

        endGame();
    }

    private String[] collectPlayerNames() {
        int count = view.promptPlayerCount();
        String[] names = new String[count];
        for (int i = 0; i < count; i++) {
            names[i] = view.promptPlayerName(i + 1);
        }
        return names;
    }

    public void handleTurn(Player player) {
        view.showMessage("");
        view.showMessage("=== " + player.getName().toUpperCase() + "'S TURN (DAY "
            + gameManager.getCurrentDay() + ") ===");
        view.displayPlayerInfo(player);
        turnOver = false;
        while (!turnOver) {
            java.util.Set<Action> legal = getLegalActions(player);
            if (legal.isEmpty()) {
                view.showMessage("");
                view.showMessage("No actions available. Type 'end' to end your turn.");
            }
            String input = view.promptAction();
            processAction(input);
            if (gameManager.isDayJustEnded()) {
                turnOver = true;
            }
        }
    }

    public void processAction(String input) {
        Action action = parser.parse(input);
        if (action == Action.UNKNOWN) {
            view.showMessage("Unknown command. Type 'help' for available actions.");
            return;
        }
        Player active = gameManager.getActivePlayer();
        if (!ALWAYS_AVAILABLE.contains(action) && !getLegalActions(active).contains(action)) {
            view.showMessage("That action isn't available right now. Type 'help' to see options.");
            return;
        }
        try {
            switch (action) {
                case WHO:       view.displayPlayerInfo(active); break;
                case PLAYERS:   displayAllPlayers(); break;
                case BOARD:     view.showBoard(gameManager.getBoard()); break;
                case MOVE:      doMove(active); break;
                case WORK:      doWork(active); break;
                case ACT:       doAct(active); break;
                case REHEARSE:  doRehearse(active); break;
                case UPGRADE:   doUpgrade(active); break;
                case END_TURN:  doEndTurn(active); break;
                case END_GAME:
                    gameRunning = false;
                    turnOver = true;
                    view.showMessage("");
                    view.showMessage("Ending game...");
                    break;
                case HELP:      showHelp(); break;
                default:
                    view.showMessage("Unknown command. Type 'help' for available actions.");
            }
        } catch (IllegalStateException e) {
            view.showMessage(e.getMessage());
        }
    }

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
            legal.remove(Action.ACT);
            legal.remove(Action.REHEARSE);
        }
        if (player.hasWorkedThisTurn()) {
            legal.remove(Action.ACT);
            legal.remove(Action.REHEARSE);
        }
        if (player.hasUpgradedThisTurn()) {
            legal.remove(Action.UPGRADE);
        }
        return legal;
    }

    // action handlers

    private void displayAllPlayers() {
        Player[] players = gameManager.getPlayers();
        Player active = gameManager.getActivePlayer();
        int activeIdx = -1;
        for (int i = 0; i < players.length; i++) {
            if (players[i] == active) {
                activeIdx = i;
                break;
            }
        }
        view.displayLocations(players, activeIdx);
    }

    private void doMove(Player active) {
        Area[] adjacent = active.getLocation().getAdjacentAreas();
        Area destination = view.promptMove(adjacent);
        if (destination == null) return;
        Area source = active.getLocation();
        active.move(destination);
        view.showMessage(active.getName() + " moved from " + source.getName() + " to " + destination.getName() + ".");
        String arrivalMsg = destination.onPlayerArrival(active);
        if (arrivalMsg != null) {
            view.showMessage(arrivalMsg);
        }
    }

    private void doWork(Player active) {
        if (!(active.getLocation() instanceof Set)) {
            throw new IllegalStateException("You are not on a set.");
        }
        Set here = (Set) active.getLocation();
        view.displaySetInfo(here);
        Role[] available = filterTakeableRoles(here.getAllRoles(), active);
        if (available.length == 0) {
            view.showMessage("No roles available for your rank.");
            return;
        }
        Role chosen = view.promptRole(available);
        if (chosen == null) return;
        active.takeRole(chosen);
        String line = chosen.getLine();
        if (line != null && !line.isEmpty()) {
            view.showMessage(active.getName() + " takes the role of "
                + chosen.getName() + ", \"" + line + "\"");
        } else {
            view.showMessage(active.getName() + " takes the role of " + chosen.getName() + ".");
        }
    }

    private void doAct(Player active) {
        ActResult result = active.act();
        String chipPart = (result.getTotalWithChips() != result.getRollValue())
            ? result.getTotalWithChips() + " with chips, "
            : "";
        view.showMessage(active.getName() + " rolled " + result.getRollValue()
            + " (" + chipPart + "need " + result.getBudget() + "). "
            + (result.isSuccess() ? "SUCCESS." : "FAIL."));
        if (result.isSceneWrapped()) {
            view.showMessage("That was the last shot. Scene wraps.");
            gameManager.endScene((Set) active.getLocation());
        }
    }

    private void doRehearse(Player active) {
        active.rehearse();
        int chips = active.getCurrentRole().getRehearsalChips();
        view.showMessage(active.getName() + " rehearsed. "
            + chips + (chips == 1 ? " chip." : " chips."));
    }

    private void doUpgrade(Player active) {
        if (!(active.getLocation() instanceof CastingOffice)) {
            throw new IllegalStateException("You are not at the Casting Office.");
        }
        CastingOffice office = (CastingOffice) active.getLocation();
        view.displayUpgradeTable(office.getUpgradeTable());
        view.showMessage("");
        view.showMessage(active.getName() + "  Rank " + active.getRank()
            + "  $" + active.getDollars() + "  " + active.getCredits() + "cr");
        int targetRank = view.promptUpgradeRank();
        String currency = view.promptCurrency();
        active.upgrade(targetRank, currency);
        view.showMessage(active.getName() + " is now Rank " + targetRank + ".");
    }

    private void doEndTurn(Player active) {
        active.endTurn();
        turnOver = true;
    }

    private void showHelp() {
        view.showMessage("");
        view.showMessage("COMMANDS");
        view.showMessage("    who / active     show active player info");
        view.showMessage("    players          show all player locations");
        view.showMessage("    board            show the board");
        view.showMessage("    move             move to an adjacent area");
        view.showMessage("    work             take a role on the current set");
        view.showMessage("    act              act on your current role");
        view.showMessage("    rehearse         add a rehearsal chip");
        view.showMessage("    upgrade          upgrade rank (at Casting Office)");
        view.showMessage("    end              end your turn");
        view.showMessage("    end game         end the game");
        view.showMessage("    help             show this list");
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
        Player prev = gameManager.getActivePlayer();
        if (prev != null) {
            view.showMessage(prev.getName() + "'s turn is over.");
        }
        gameManager.nextPlayer();
        Player next = gameManager.getActivePlayer();
        if (next != null) {
            view.showMessage("It is now " + next.getName() + "'s turn.");
        }
    }

    public void endGame() {
        if (!gameManager.isGameEnded()) {
            gameManager.endGame();
        }
        view.showMessage("");
        view.showMessage("=== GAME OVER ===");
        view.showScores(gameManager.getPlayers());
    }

    public GameManager getGameManager() { return gameManager; }
    public View getView() { return view; }
    public Player getActivePlayer() { return gameManager.getActivePlayer(); }
    public boolean isGameRunning() { return gameRunning; }
    public boolean isTurnOver() { return turnOver; }
    public void setTurnOver(boolean turnOver) { this.turnOver = turnOver; }
    public void setGameRunning(boolean gameRunning) { this.gameRunning = gameRunning; }
}
