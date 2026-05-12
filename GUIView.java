import javax.swing.JFrame;

public class GUIView implements View {
    private JFrame window;

    public GUIView() {
        this.window = new JFrame();
        // TODO: configure window
    }

    @Override
    public void showBoard(Board board) {}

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
    public void showOptions(Object[] options) {}

    @Override
    public String promptAction() { return null; }

    @Override
    public void showScores(Player[] players) {}

    @Override
    public void showMessage(String message) {}

    @Override
    public int promptPlayerCount() { return 0; }
 
    @Override
    public String promptPlayerName(int i) { return null; }
 
    @Override
    public Area promptMove(Area[] choices) { return null; }
 
    @Override
    public Role promptRole(Role[] choices) { return null; }
 
    @Override
    public int promptUpgradeRank() { return 0; }
 
    @Override
    public String promptCurrency() { return null; }

    public JFrame getWindow() { return window; }
}