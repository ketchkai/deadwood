import java.util.Scanner;

public class CLIView implements View{
    private Scanner scanner;

    public CLIView() {
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void showBoard(Board board) {}

    @Override
    public void displayPlayerInfo(Player player) {
        System.out.print(player.getName() + "is rank " + player.getRank() + " and has " + player.getDollars());
        System.out.print(" dollars and " + player.getCredits() + " credits");
        System.out.println();
        System.out.print(player.getName() + " is in the " + player.getLocation().getName());
        if(player.getCurrentRole() != null){
            System.out.print("and playing " + player.getCurrentRole().getName());
        }
        System.out.println();
    }

    @Override
    public void displayLocations(Player[] players, int active) {
        //this should be paired with the showBord()
        System.out.println("player locations:");
        for(int i = 0; i < players.length; i++){
            if(i == active){
                System.out.println("A: " + players[i].getName() + ": " + players[i].getLocation());
            }else{
                System.out.println(players[i].getName() + ": " + players[i].getLocation());
            }
        }
    }

    @Override
    public void displayRoleInfo(Role role) {
        System.out.println(role.getName() + ": rank required " + role.getRankRequired() + 
        ((role.getOccupant()==null)?"not occupied": role.getOccupant().getName() + "is occupying this role"));
    }

    @Override
    public void displaySetInfo(Set set) {
        System.out.println("Info for " + set.getName() + ":");
        System.out.println("budget: " + set.getSceneCard().getBudget());
        System.out.println("shot markers: " + set.getShotMarkers());
        System.out.println();
        System.out.println("off card roles:");
        for(Role role : set.getOffCardRoles()){
            displayRoleInfo(role);
        }
        System.out.println();
        System.out.println("on card roles:");
        for(Role role : set.getSceneCard().getOnCardRoles()){
            displayRoleInfo(role);
        }
    }

    @Override
    public void displayUpgradeTable(Integer[][] upgradeTable) {
        // this needs to be tested to make shure colums line up
        System.out.println("Rank    Dollars  Credits");
        for(int r = 0; r < upgradeTable.length; r++){
            for(int c = 0; c < upgradeTable[r].length; c++){
                System.out.print(upgradeTable[r][c] + "      ");
            }
            System.out.println();
        }
    }


    @Override
    public String promptAction(String[] actions) { 
        
        boolean invalid = true;
        while(invalid){
            String action = scanner.nextLine();
            for(String choice : actions){
                if(choice.equalsIgnoreCase(action.trim())){
                    invalid = false;
                    return action;
                }
            }
            System.out.println("Sorry that is not a valid action try again");
        }
        return null; 
    }

    @Override
    public void showScores(Player[] players) {
        // insertion sort, descending by finalScore
        for (int i = 1; i < players.length; i++) {
            for (int c = i - 1; c >= 0; c--) {
                if (players[c + 1].getFinalScore() > players[c].getFinalScore()) {
                    Player temp = players[c + 1];
                    players[c + 1] = players[c];
                    players[c] = temp;
                } else {
                    break;
                }
            }
        }

        System.out.println("The winner is... " + players[0].getName() + " with a score of " + players[0].getFinalScore() + "!");
        if (players.length > 1) {
            System.out.println("Second place goes to " + players[1].getName() + " with a score of " + players[1].getFinalScore());
        }
        if (players.length > 2) {
            System.out.println("The rest of the scores are as follows:");
            for (int i = 2; i < players.length; i++) {
                System.out.println("  " + players[i].getName() + ": " + players[i].getFinalScore());
            }
        }
    }

    @Override
    public void showMessage(String message) {
        System.out.println(message);
    }

    @Override
    public int promptPlayerCount() {
        while (true) {
            System.out.print("How many players? (2-8): ");
            try {
                int count = Integer.parseInt(scanner.nextLine().trim());
                if (count >= 2 && count <= 8) {
                    return count;
                }
            } catch (NumberFormatException e) {
                // fall through to retry message
            }
            System.out.println("Sorry, that is not a valid player count. Please try again.");
        }
    }
 
    @Override
    public String promptPlayerName(int i) {
        return scanner.nextLine(); 
    }
 
    @Override
    public Area promptMove(Area[] choices) { 
        System.out.println("the avalible spaces are:");
        for(Area choice: choices){
            System.out.println(choice.getName());
        }
        boolean invalid = true;
        while(invalid){
            String input = scanner.nextLine();
            for(Area choice: choices){
                if(input.trim().equalsIgnoreCase(choice.getName())){
                    invalid = false;//tecknicaly unessicary
                    return choice;
                }
            }
            System.out.println("Sorry that is not a valid choice please try again");
        }
        return null; //this is unreachable its just here so it compiles
    }
 
    @Override
    public Role promptRole(Role[] choices) { 
        System.out.println("the avalible roles are:");
        for(Role choice: choices){
            System.out.println(choice.getName());
        }
        boolean invalid = true;
        while(invalid){
            String input = scanner.nextLine();
            for(Role choice: choices){
                if(input.trim().equalsIgnoreCase(choice.getName())){
                    invalid = false;//tecknicaly unessicary
                    return choice; //the role method will deal with 
                }
            }
            System.out.println("Sorry that is not a valid answer please try again");
        }
        return null; //this is unreachable its just here so it compiles
     }
 
    @Override
    public int promptUpgradeRank() {
        while (true) {
            System.out.print("Upgrade to which rank? (2-6): ");
            try {
                int rank = Integer.parseInt(scanner.nextLine().trim());
                if (rank >= 2 && rank <= 6) {
                    return rank;
                }
            } catch (NumberFormatException e) {
                // fall through
            }
            System.out.println("Sorry, that is not a valid rank. Please try again.");
        }
    }
 
    @Override
    public String promptCurrency() {
        boolean invalid = true;
        while(invalid){
            String currency = scanner.nextLine();
            if(currency.equalsIgnoreCase("dollar") || currency.equalsIgnoreCase("Credit")){
                invalid = false;
                return currency;
            }
            System.out.println("Sorry that is not a valid curency type try again");
        }
        return null; 
    }

    public Scanner getScanner() { return scanner; }
}