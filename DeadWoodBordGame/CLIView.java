package DeadWoodBordGame;

import java.util.Scanner;

public class CLIView implements View{
    private Scanner scanner;

    public CLIView() {
        this.scanner = new Scanner(System.in);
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

    public Scanner getScanner() { return scanner; }
}