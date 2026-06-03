import javax.swing.JOptionPane;

public class GUIView implements View {

    private GameWindow window;

    public GUIView() {}

    private GameWindow ensureWindow() {
        if (window == null) {
            window = new GameWindow();
            window.setVisible(true);
        }
        return window;
    }

    @Override
    public void showBoard(Board board) {
        ensureWindow().setVisible(true);
    }

    @Override
    public void displayPlayerInfo(Player player) {
        showMessage(player.getName() + " - Rank " + player.getRank()
            + ", $" + player.getDollars() + ", " + player.getCredits() + "cr, "
            + player.getLocation().getName());
    }

    @Override
    public void displayLocations(Player[] players, int active) {
        StringBuilder sb = new StringBuilder("Player locations:\n");
        for (int i = 0; i < players.length; i++) {
            sb.append(i == active ? "* " : "  ")
              .append(players[i].getName())
              .append(" - ")
              .append(players[i].getLocation().getName())
              .append('\n');
        }
        showMessage(sb.toString());
    }

    @Override
    public void displayRoleInfo(Role role) {
        StringBuilder sb = new StringBuilder(role.getName() + ": ");
        sb.append("requires rank " + role.getRankRequired());
        sb.append(role.isAvailable() ? ", curnetly not occupied" : ", occupied by " + role.getOccupant().getName());
        showMessage(sb.toString());
    }

    @Override
    public void displaySetInfo(Set set) {}

    @Override
    public void displayUpgradeTable(Integer[][] upgradeTable) {}

    @Override
    public String promptAction() { 
        // this method should activate the buttons then wait for a responce
        return "end"; 
    }

    @Override
    public void showScores(Player[] players) {
        StringBuilder sb = new StringBuilder("Final scores:\n");
        for (Player p : players) {
            sb.append(p.getName()).append(": ").append(p.getFinalScore()).append('\n');
        }
        showMessage(sb.toString());
    }

    @Override
    public void showMessage(String message) {
        if (message == null || message.isEmpty()) return;
        JOptionPane.showMessageDialog(window, message);
    }

    @Override
    public int promptPlayerCount() {
        while (true) {
            String input = JOptionPane.showInputDialog(window, "How many players? (2-8)");
            if (input == null) return 2;
            try {
                int count = Integer.parseInt(input.trim());
                if (count >= 2 && count <= 8) return count;
            } catch (NumberFormatException ignored) {
                // fall through to retry
            }
            showMessage("Please enter a number between 2 and 8.");
        }
    }

    @Override
    public String promptPlayerName(int i) {
        while (true) {
            String name = JOptionPane.showInputDialog(window, "Player " + i + " name:");
            if (name != null && !name.trim().isEmpty()) return name.trim();
            showMessage("Name cannot be empty.");
        }
    }

    @Override
    public Area promptMove(Area[] choices) {
        if (choices == null || choices.length == 0) return null;
        Area choice = (Area) JOptionPane.showInputDialog(
            window, "Move where?", "Move",
            JOptionPane.QUESTION_MESSAGE, null, choices, choices[0]);
        return choice;
    }

    @Override
    public Role promptRole(Role[] choices) {
        if (choices == null || choices.length == 0) return null;
        Role choice = (Role) JOptionPane.showInputDialog(
            window, "Take which role?", "Work",
            JOptionPane.QUESTION_MESSAGE, null, choices, choices[0]);
        return choice;
    }

    @Override
    public int promptUpgradeRank() {
        while (true) {
            String input = JOptionPane.showInputDialog(window, "Upgrade to which rank? (2-6)");
            if (input == null) return 0;
            try {
                int rank = Integer.parseInt(input.trim());
                if (rank >= 2 && rank <= 6) return rank;
            } catch (NumberFormatException ignored) {
                // fall through
            }
            showMessage("Please enter a rank between 2 and 6.");
        }
    }

    @Override
    public String promptCurrency() {
        Object[] options = {"dollars", "credits"};
        int choice = JOptionPane.showOptionDialog(
            window, "Pay with dollars or credits?", "Upgrade",
            JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
            null, options, options[0]);
        return choice == 1 ? "credits" : "dollars";
    }

    public GameWindow getWindow() { return window; }
}
