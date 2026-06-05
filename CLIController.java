public class CLIController extends Controller {
    private final CLIView cliView;
    private final ActionParser parser;
    private boolean gameRunning;
    private boolean turnOver;

    public CLIController(GameManager gameManager, View view) {
        super(gameManager, view);
        this.cliView = (CLIView) view;
        this.parser = new ActionParser();
    }

    @Override
    public void startGame() {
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

    private void handleTurn(Player player) {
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

    private void processAction(String input) {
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
                case MOVE:      cliMove(active); break;
                case WORK:      cliWork(active); break;
                case ACT:       performAct(active); break;
                case REHEARSE:  performRehearse(active); break;
                case UPGRADE:   cliUpgrade(active); break;
                case END_TURN:  active.endTurn(); turnOver = true; break;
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

    private void cliMove(Player active) {
        Area[] adjacent = active.getLocation().getAdjacentAreas();
        Area destination = view.promptMove(adjacent);
        if (destination == null) return;
        performMove(active, destination);
    }

    private void cliWork(Player active) {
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
        performWork(active, chosen);
    }

    private void cliUpgrade(Player active) {
        if (!(active.getLocation() instanceof CastingOffice)) {
            throw new IllegalStateException("You are not at the Casting Office.");
        }
        CastingOffice office = (CastingOffice) active.getLocation();
        view.displayUpgradeTable(office.getUpgradeTable());
        view.showMessage("");
        view.showMessage(active.getName() + "  Rank " + active.getRank()
            + "  $" + active.getDollars() + "  " + active.getCredits() + "cr");
            
        java.util.List<UpgradeOption> options = getUpgradeOptions(active);
        if (options.isEmpty()) {
            view.showMessage("No upgrades available (none affordable above your rank).");
            return;
        }
        int targetRank = view.promptUpgradeRank();
        String currency = view.promptCurrency();
        // validate the chosen pair is among the affordable options
        boolean valid = false;
        for (UpgradeOption o : options) {
            if (o.rank == targetRank && o.currency.equals(currency)) { valid = true; break; }
        }
        if (!valid) {
            view.showMessage("That upgrade isn't available (rank too low or not affordable).");
            return;
        }
        performUpgrade(active, targetRank, currency);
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
}
