public abstract class Controller {
    protected final GameManager gameManager;
    protected final View view;

    // actions that are always legal regardless of location or player state
    protected static final java.util.Set<Action> ALWAYS_AVAILABLE = java.util.EnumSet.of(
        Action.WHO, Action.PLAYERS, Action.BOARD, Action.END_TURN, Action.END_GAME, Action.HELP
    );

    protected Controller(GameManager gameManager, View view) {
        this.gameManager = gameManager;
        this.view = view;
    }

    public abstract void startGame();

    public java.util.Set<Action> getLegalActions(Player player) {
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

    // Move the player to an adjacent destination
    protected String performMove(Player active, Area destination) {
        Area source = active.getLocation();
        active.move(destination);
        String arrival = destination.onPlayerArrival(active);
        gameManager.notifyObservers();
        view.showMessage(active.getName() + " moved from " + source.getName()
            + " to " + destination.getName() + ".");
        if (arrival != null) view.showMessage(arrival);
        return arrival;
    }

    // Take a role on the current set.
    protected void performWork(Player active, Role chosen) {
        active.takeRole(chosen);
        gameManager.notifyObservers();
        String line = chosen.getLine();
        if (line != null && !line.isEmpty()) {
            view.showMessage(active.getName() + " takes the role of "
                + chosen.getName() + ", \"" + line + "\"");
        } else {
            view.showMessage(active.getName() + " takes the role of " + chosen.getName() + ".");
        }
    }

    // Act on the current role
    protected ActResult performAct(Player active) {
        Area location = active.getLocation();     // capture before a wrap clears roles
        ActResult result = active.act();
        gameManager.notifyObservers();
        String chipPart = (result.getTotalWithChips() != result.getRollValue())
            ? result.getTotalWithChips() + " with chips, "
            : "";
        view.showMessage(active.getName() + " rolled " + result.getRollValue()
            + " (" + chipPart + "need " + result.getBudget() + "). "
            + (result.isSuccess() ? "SUCCESS." : "FAIL."));
        if (result.isSceneWrapped()) {
            view.showMessage("That was the last shot. Scene wraps.");
            gameManager.endScene((Set) location);   // pays bonuses, notifies again
        }
        return result;
    }

    // Add a rehearsal chip to the current role.
    protected void performRehearse(Player active) {
        active.rehearse();
        gameManager.notifyObservers();
        int chips = active.getCurrentRole().getRehearsalChips();
        view.showMessage(active.getName() + " rehearsed. "
            + chips + (chips == 1 ? " chip." : " chips."));
    }

    // Upgrade rank at the Casting Office.
    protected void performUpgrade(Player active, int targetRank, String currency) {
        active.upgrade(targetRank, currency);
        gameManager.notifyObservers();
        view.showMessage(active.getName() + " is now Rank " + targetRank + ".");
    }

    protected void displayAllPlayers() {
        Player[] players = gameManager.getPlayers();
        Player active = gameManager.getActivePlayer();
        int activeIdx = -1;
        for (int i = 0; i < players.length; i++) {
            if (players[i] == active) { activeIdx = i; break; }
        }
        view.displayLocations(players, activeIdx);
    }

    // valid upgrade options (rank strictly above current, affordable)
    protected java.util.List<UpgradeOption> getUpgradeOptions(Player player) {
        java.util.List<UpgradeOption> options = new java.util.ArrayList<>();
        if (!(player.getLocation() instanceof CastingOffice)) return options;
        CastingOffice office = (CastingOffice) player.getLocation();
        Integer[][] table = office.getUpgradeTable();
        // table rows are ranks 2..6 (row r -> rank r+2)
        for (int r = 0; r < table.length; r++) {
            int rank = r + 2;
            if (rank <= player.getRank()) continue;     // must be strictly higher
            Integer dollarCost = table[r][0];
            Integer creditCost = table[r][1];
            if (dollarCost != null && player.getDollars() >= dollarCost) {
                options.add(new UpgradeOption(rank, "dollars", dollarCost));
            }
            if (creditCost != null && player.getCredits() >= creditCost) {
                options.add(new UpgradeOption(rank, "credits", creditCost));
            }
        }
        return options;
    }

    // filter roles down to those available and within the player's rank
    protected Role[] filterTakeableRoles(Role[] all, Player player) {
        int count = 0;
        for (Role r : all) if (r.canBeTakenBy(player)) count++;
        Role[] filtered = new Role[count];
        int idx = 0;
        for (Role r : all) if (r.canBeTakenBy(player)) filtered[idx++] = r;
        return filtered;
    }

    protected void endGame() {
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

    public static void main(String[] args) {
        String mode = (args.length > 0) ? args[0] : "gui";
        if (mode.equals("text")) {
            GameManager gm = new GameManager();
            new CLIController(gm, new CLIView()).startGame();
        } else {
            javax.swing.SwingUtilities.invokeLater(() -> {
                GameManager gm = new GameManager();
                GUIView v = new GUIView();
                GUIController c = new GUIController(gm, v);
                v.setController(c);
                c.startGame();
            });
        }
    }

    public static class UpgradeOption {
        public final int rank;
        public final String currency;
        public final int cost;

        public UpgradeOption(int rank, String currency, int cost) {
            this.rank = rank;
            this.currency = currency;
            this.cost = cost;
        }

        @Override
        public String toString() {
            return "Rank " + rank + " \u2014 " + cost + " " + currency;
        }
    }
}
