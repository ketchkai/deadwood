import java.util.ArrayList;
import java.util.List;

public class GUIController extends Controller {
    private final GUIView gui;

    // setup state
    private int pendingCount;
    private List<String> collectedNames;

    public GUIController(GameManager gameManager, GUIView view) {
        super(gameManager, view);
        this.gui = view;
    }

    @Override
    public void startGame() {
        gui.showBoard(gameManager.getBoard());   // make the window visible
        gui.setController(this);
        // setup: ask player count, then names, then begin
        gui.showPlayerCountMenu(this::onPlayerCountChosen);
    }

    private void onPlayerCountChosen(int count) {
        this.pendingCount = count;
        this.collectedNames = new ArrayList<>();
        collectNextName();
    }

    private void collectNextName() {
        if (collectedNames.size() < pendingCount) {
            String name = gui.askPlayerName(collectedNames.size() + 1);
            collectedNames.add(name);
            collectNextName();
            return;
        }
        // all names gathered -> start the game
        try {
            gameManager.newGame(collectedNames.toArray(new String[0]));
        } catch (Exception e) {
            gui.showMessage("Failed to start: " + e.getMessage());
            return;
        }
        gameManager.addObserver(gui);
        gui.update(gameManager);
        beginTurn();
    }

    // present the legal actions for the active player
    private void beginTurn() {
        if (gameManager.isGameEnded()) { endGame(); return; }
        Player active = gameManager.getActivePlayer();
        gui.setActivePlayerOnWindow(active);
        gui.showActionMenu(getLegalActions(active), this::onAction);
    }

    // an action button was clicked
    private void onAction(Action action) {
        Player active = gameManager.getActivePlayer();
        if (!ALWAYS_AVAILABLE.contains(action) && !getLegalActions(active).contains(action)) {
            // stale option; re-present
            beginTurn();
            return;
        }
        try {
            switch (action) {
                case MOVE:      onMoveSelected(active); return;
                case WORK:      onWorkSelected(active); return;
                case ACT:       performAct(active); afterAction(); return;
                case REHEARSE:  performRehearse(active); afterAction(); return;
                case UPGRADE:   onUpgradeSelected(active); return;
                case END_TURN:  advanceTurn(); return;
                default:        beginTurn(); return;
            }
        } catch (IllegalStateException e) {
            gui.showMessage(e.getMessage());
            beginTurn();
        }
    }

    // after a non-turn-ending action, re-present remaining legal actions
    private void afterAction() {
        if (gameManager.isGameEnded()) { endGame(); return; }
        if (gameManager.isDayJustEnded()) {
            gameManager.clearDayJustEnded();
            advanceTurn();
            return;
        }
        beginTurn();
    }

    private void onMoveSelected(Player active) {
        Area[] adjacent = active.getLocation().getAdjacentAreas();
        gui.showMoveOptions(adjacent, dest -> {
            try {
                performMove(active, dest);
            } catch (IllegalStateException e) {
                gui.showMessage(e.getMessage());
            }
            afterAction();
        });
    }

    private void onWorkSelected(Player active) {
        if (!(active.getLocation() instanceof Set)) {
            gui.showMessage("You are not on a set.");
            beginTurn();
            return;
        }
        Set here = (Set) active.getLocation();
        Role[] available = filterTakeableRoles(here.getAllRoles(), active);
        if (available.length == 0) {
            gui.showMessage("No roles available for your rank.");
            beginTurn();
            return;
        }
        gui.showRoleOptions(available, role -> {
            try {
                performWork(active, role);
            } catch (IllegalStateException e) {
                gui.showMessage(e.getMessage());
            }
            afterAction();
        });
    }

    private void onUpgradeSelected(Player active) {
        List<UpgradeOption> options = getUpgradeOptions(active);   // Fix 1.5
        if (options.isEmpty()) {
            gui.showMessage("No affordable upgrades above your rank.");
            beginTurn();
            return;
        }
        gui.showUpgradeOptions(options, opt -> {
            try {
                performUpgrade(active, opt.rank, opt.currency);
            } catch (IllegalStateException e) {
                gui.showMessage(e.getMessage());
            }
            afterAction();
        });
    }

    // end the current turn and move to the next player (or end the game)
    private void advanceTurn() {
        Player active = gameManager.getActivePlayer();
        if (active != null) active.endTurn();
        if (gameManager.isGameEnded()) { endGame(); return; }
        if (gameManager.isDayJustEnded()) {
            gameManager.clearDayJustEnded();
        }
        gameManager.nextPlayer();
        gameManager.notifyObservers();
        beginTurn();
    }
}
