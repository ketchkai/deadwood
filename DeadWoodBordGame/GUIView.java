package DeadWoodBordGame;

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

    public JFrame getWindow() { return window; }
}