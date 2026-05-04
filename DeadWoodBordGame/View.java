package DeadWoodBordGame;

public interface View {
    void showBoard(Board board);
    void displayPlayerInfo(Player player);
    void displayLocations(Player[] players, int active);
    void displayRoleInfo(Role role);
    void displaySetInfo(Set set);
    void displayUpgradeTable(Integer[][] upgradeTable);
    void showOptions(Object[] options);
    String promptAction();
    void showScores(Player[] players);
    void showMessage(String message);
}