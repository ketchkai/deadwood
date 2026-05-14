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
    public String promptAction() { 
        
        return scanner.nextLine(); 
    }

    @Override
    public void showScores(Player[] players) {
        //sorting players by their final score
        for(int i = 1; i < players.length; i++){
            for(int c = i-1; c >= 0; c--){
                if(players[i].getFinalScore() > players[c].getFinalScore()){
                    //swap
                    Player temp = players[i];
                    players[i] = players[c];
                    players[c] = temp;
                }else{
                    break;
                }
            }
        }

        //printing out placeing 
        System.out.println("The winner is... " + players[0].getName() + " with a score of " + players[0].getFinalScore());
        System.out.println("Second place goes to " + players[1].getName() + " with a score of " + players[0].getFinalScore());
        System.out.println("The rest of the scores are as fallows");
        for(int i = 2; i < players.length; i++){
            System.out.println(players[i].getName() + ": " + players[i].getFinalScore());
        }
    }

    @Override
    public void showMessage(String message) {}

    @Override
    public int promptPlayerCount() { 
        boolean invalid = true;
        while(invalid){
            int count = scanner.nextInt();
            if(count >= 2 && count >= 8){
                return count;
            }
            System.out.println("Sorry that is not a valid player count please try again");
        }
        return 0; 
    }
 
    @Override
    public String promptPlayerName(int i) { 
        //what is the int for?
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
        System.out.println("the avalible spaces are:");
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
    public int promptUpgradeRank() { return 0; }
 
    @Override
    public String promptCurrency() { return null; }

    public Scanner getScanner() { return scanner; }
}