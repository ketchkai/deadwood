package DeadWoodBordGame;

interface View {
    public void showBoard(Board board);
    public void displayPlayerInfo(Player player);
    public void displayLocations(Player[] players, int active);
    public void displayRoleInfo(Role role);
    public void displaySetInfo(Set set);
    public void displayUpgradeTable(Integer[][] UpTable);
    public void showOptions(Object[] actions);
    public String promptAction();
    public void showScores(Player[] players);
    public void showMessage(String message);
    
}