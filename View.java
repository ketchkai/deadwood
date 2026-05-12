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
    int promptPlayerCount();
    String promptPlayerName(int i);
    Area promptMove(Area[] choices);
    Role promptRole(Role[] choices);
    int promptUpgradeRank();
    String promptCurrency();
}