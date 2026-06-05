import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.JOptionPane;

public class GUIView implements View, GameObserver {

    private GameWindow window;
    private GUIController controller;
    private GameManager model;   // last model seen, for re-render

    public GUIView() {}

    public void setController(GUIController controller) {
        this.controller = controller;
    }

    private GameWindow ensureWindow() {
        if (window == null) {
            window = new GameWindow();
            window.setVisible(true);
        }
        return window;
    }

    @Override
    public void update(GameManager model) {
        this.model = model;
        GameWindow w = ensureWindow();
        w.render(model);
        w.setActivePlayer(model.getActivePlayer());
        if (model.getPlayers() != null) {
            w.setDayText("Day " + model.getCurrentDay() + " of " + model.getMaxDays());
        }
    }

    public void showMenu(String prompt, List<String> labels, Consumer<Integer> onChoice) {
        ensureWindow().setMenuOptions(prompt, labels, onChoice);
    }

    public void showActionMenu(java.util.Set<Action> actions, Consumer<Action> onAction) {
        List<Action> ordered = orderActions(actions);
        List<String> labels = new ArrayList<>();
        for (Action a : ordered) labels.add(prettyAction(a));
        showMenu("Your turn \u2014 choose an action", labels, idx -> onAction.accept(ordered.get(idx)));
    }

    public void showMoveOptions(Area[] choices, Consumer<Area> onChoice) {
        List<String> labels = new ArrayList<>();
        for (Area a : choices) labels.add(a.getName());
        showMenu("Move where?", labels, idx -> onChoice.accept(choices[idx]));
    }

    public void showRoleOptions(Role[] choices, Consumer<Role> onChoice) {
        List<String> labels = new ArrayList<>();
        for (Role r : choices) {
            labels.add(r.getName() + " (Rank " + r.getRankRequired() + ", " + r.getRoleType() + ")");
        }
        showMenu("Take which role?", labels, idx -> onChoice.accept(choices[idx]));
    }

    public void showUpgradeOptions(List<Controller.UpgradeOption> options,
                                   Consumer<Controller.UpgradeOption> onChoice) {
        List<String> labels = new ArrayList<>();
        for (Controller.UpgradeOption o : options) labels.add(o.toString());
        showMenu("Upgrade to...", labels, idx -> onChoice.accept(options.get(idx)));
    }

    public void clearMenu() {
        ensureWindow().clearMenu();
    }

    public void setActivePlayerOnWindow(Player p) {
        ensureWindow().setActivePlayer(p);
    }

    public void showPlayerCountMenu(Consumer<Integer> onChoice) {
        List<String> labels = new ArrayList<>();
        for (int n = 2; n <= 8; n++) labels.add(n + " players");
        showMenu("How many players?", labels, idx -> onChoice.accept(idx + 2));
    }

    public String askPlayerName(int i) {
        while (true) {
            String name = JOptionPane.showInputDialog(window, "Player " + i + " name:");
            if (name == null) return "Player " + i;
            if (!name.trim().isEmpty()) return name.trim();
        }
    }

    @Override
    public void showBoard(Board board) {
        ensureWindow().setVisible(true);
    }

    @Override
    public void displayPlayerInfo(Player player) {}

    @Override
    public void displayLocations(Player[] players, int active) {}

    @Override
    public void displayRoleInfo(Role role) {}

    @Override
    public void displaySetInfo(Set set) {}

    @Override
    public void displayUpgradeTable(Integer[][] upgradeTable) {}

    @Override
    public void showScores(Player[] players) {
        // sort descending by final score
        Player[] sorted = players.clone();
        for (int i = 1; i < sorted.length; i++) {
            for (int c = i - 1; c >= 0; c--) {
                if (sorted[c + 1].getFinalScore() > sorted[c].getFinalScore()) {
                    Player tmp = sorted[c + 1]; sorted[c + 1] = sorted[c]; sorted[c] = tmp;
                } else break;
            }
        }
        StringBuilder sb = new StringBuilder();
        sb.append(sorted[0].getName()).append(" wins with ")
          .append(sorted[0].getFinalScore()).append(" points!\n\nFinal standings:\n");
        for (Player p : sorted) {
            sb.append("    ").append(p.getName()).append(": ").append(p.getFinalScore()).append('\n');
        }
        JOptionPane.showMessageDialog(window, sb.toString(), "Game Over",
            JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void showMessage(String message) {
        if (message == null || message.isEmpty()) return;
        if (window != null) window.showMessage(message);
    }

    @Override
    public String promptAction() {
        throw new UnsupportedOperationException("GUIView uses the push menu, not blocking prompts");
    }
    @Override
    public int promptPlayerCount() {
        throw new UnsupportedOperationException("GUIView uses showPlayerCountMenu");
    }
    @Override
    public String promptPlayerName(int i) {
        throw new UnsupportedOperationException("GUIView uses askPlayerName");
    }
    @Override
    public Area promptMove(Area[] choices) {
        throw new UnsupportedOperationException("GUIView uses showMoveOptions");
    }
    @Override
    public Role promptRole(Role[] choices) {
        throw new UnsupportedOperationException("GUIView uses showRoleOptions");
    }
    @Override
    public int promptUpgradeRank() {
        throw new UnsupportedOperationException("GUIView uses showUpgradeOptions");
    }
    @Override
    public String promptCurrency() {
        throw new UnsupportedOperationException("GUIView uses showUpgradeOptions");
    }

    private List<Action> orderActions(java.util.Set<Action> actions) {
        Action[] order = { Action.MOVE, Action.WORK, Action.ACT, Action.REHEARSE,
                           Action.UPGRADE, Action.END_TURN };
        List<Action> out = new ArrayList<>();
        for (Action a : order) if (actions.contains(a)) out.add(a);
        if (!out.contains(Action.END_TURN)) out.add(Action.END_TURN);
        return out;
    }

    private String prettyAction(Action a) {
        switch (a) {
            case MOVE: return "Move";
            case WORK: return "Take a role";
            case ACT: return "Act";
            case REHEARSE: return "Rehearse";
            case UPGRADE: return "Upgrade rank";
            case END_TURN: return "End turn";
            default: return a.name();
        }
    }

    public GameWindow getWindow() { return window; }
}
