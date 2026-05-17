import java.util.Scanner;

public class CLIView implements View{
    private Scanner scanner;

    public CLIView() {
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void showBoard(Board board) {
        System.out.println("=== Deadwood Studios Backlot ===");
        for (Area area : board.getAreas()) {
            String status = "";
            if (area instanceof Set) {
                Set set = (Set) area;
                SceneCard card = set.getSceneCard();
                if (card == null) {
                    status = "  [wrapped]";
                } else if (card.isFaceUp()) {
                    status = "  [" + card.getTitle() + ", $" + card.getBudget()
                        + "M, " + set.getShotMarkers() + " shots left]";
                } else {
                    status = "  [scene face down, " + set.getShotMarkers() + " shots]";
                }
            }
            System.out.println("  " + area.getName() + status);
        }
    }

    @Override
    public void displayPlayerInfo(Player player) {
        System.out.println("--- " + player.getName() + " ---");
        System.out.println("  Rank: " + player.getRank()
            + "  |  Dollars: $" + player.getDollars()
            + "  |  Credits: " + player.getCredits());
        System.out.println("  Location: " + player.getLocation().getName());
        if (player.getCurrentRole() != null) {
            Role r = player.getCurrentRole();
            System.out.println("  Currently playing: " + r.getName()
                + " (rank " + r.getRankRequired() + ")"
                + "  |  Rehearsal chips: " + r.getRehearsalChips());
        }
    }

    @Override
    public void displayLocations(Player[] players, int active) {
        System.out.println("--- Player Locations ---");
        for (int i = 0; i < players.length; i++) {
            String marker = (i == active) ? "* " : "  ";
            String roleInfo = (players[i].getCurrentRole() != null)
                ? " [on role: " + players[i].getCurrentRole().getName() + "]"
                : "";
            System.out.println(marker + players[i].getName()
                + " (rank " + players[i].getRank() + ")"
                + " — " + players[i].getLocation().getName()
                + roleInfo);
        }
        System.out.println("(* = active player)");
    }

    @Override
    public void displayRoleInfo(Role role) {
        String type = (role instanceof OnCardRole) ? "[on-card]" : "[off-card]";
        String occupancy = (role.getOccupant() == null)
            ? "available"
            : "occupied by " + role.getOccupant().getName();
        System.out.println("  " + type + " " + role.getName()
            + " (rank " + role.getRankRequired() + ") — " + occupancy);
        if (role.getLine() != null && !role.getLine().isEmpty()) {
            System.out.println("      Line: \"" + role.getLine() + "\"");
        }
    }

    @Override
    public void displaySetInfo(Set set) {
        System.out.println("--- " + set.getName() + " ---");
        SceneCard card = set.getSceneCard();
        if (card == null) {
            System.out.println("  (Scene wrapped — no card here)");
            return;
        }
        if (card.isFaceUp()) {
            System.out.println("  Scene: " + card.getTitle() + "  |  Budget: $" + card.getBudget() + "M");
        } else {
            System.out.println("  Scene: (face down)  |  Budget: ?");
        }
        System.out.println("  Shots remaining: " + set.getShotMarkers() + " / " + set.getMaxShots());

        System.out.println("  Off-card roles (extras):");
        for (Role role : set.getOffCardRoles()) {
            displayRoleInfo(role);
        }
        if (card.isFaceUp()) {
            System.out.println("  On-card roles (starring):");
            for (Role role : card.getOnCardRoles()) {
                displayRoleInfo(role);
            }
        }
    }

    @Override
    public void displayUpgradeTable(Integer[][] upgradeTable) {
        System.out.println("--- Upgrade Costs ---");
        System.out.printf("  %-6s %-10s %-10s%n", "Rank", "Dollars", "Credits");
        for (int r = 0; r < upgradeTable.length; r++) {
            int rank = r + 2;
            Integer dollars = upgradeTable[r][0];
            Integer credits = upgradeTable[r][1];
            System.out.printf("  %-6d %-10s %-10s%n",
                rank,
                (dollars == null ? "-" : "$" + dollars),
                (credits == null ? "-" : credits.toString()));
        }
    }


    @Override
    public String promptAction() {
        System.out.print("> ");
        return scanner.nextLine();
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
        while (true) {
            System.out.print("Player " + i + " name: ");
            String name = scanner.nextLine().trim();
            if (!name.isEmpty()) {
                return name;
            }
            System.out.println("Name cannot be empty.");
        }
    }
 
    @Override
    public Area promptMove(Area[] choices) {
        if (choices == null || choices.length == 0) {
            System.out.println("No adjacent areas available.");
            return null;
        }
        System.out.println("Adjacent areas:");
        for (int i = 0; i < choices.length; i++) {
            System.out.println("  " + (i + 1) + ". " + choices[i].getName());
        }
        while (true) {
            System.out.print("Move where? (number or name) ");
            String input = scanner.nextLine().trim();
            // try number first
            try {
                int idx = Integer.parseInt(input);
                if (idx >= 1 && idx <= choices.length) {
                    return choices[idx - 1];
                }
            } catch (NumberFormatException ignored) {
                // fall through to name match
            }
            for (Area choice : choices) {
                if (input.equalsIgnoreCase(choice.getName())) {
                    return choice;
                }
            }
            System.out.println("Sorry, that is not a valid choice. Please try again.");
        }
    }
 
    @Override
    public Role promptRole(Role[] choices) {
        if (choices == null || choices.length == 0) {
            System.out.println("No roles available.");
            return null;
        }
        System.out.println("Available roles:");
        for (int i = 0; i < choices.length; i++) {
            String type = (choices[i] instanceof OnCardRole) ? "on-card" : "off-card";
            System.out.println("  " + (i + 1) + ". " + choices[i].getName()
                + " (rank " + choices[i].getRankRequired() + ", " + type + ")");
        }
        while (true) {
            System.out.print("Take which role? (number or name) ");
            String input = scanner.nextLine().trim();
            try {
                int idx = Integer.parseInt(input);
                if (idx >= 1 && idx <= choices.length) {
                    return choices[idx - 1];
                }
            } catch (NumberFormatException ignored) {
                // fall through to name match
            }
            for (Role choice : choices) {
                if (input.equalsIgnoreCase(choice.getName())) {
                    return choice;
                }
            }
            System.out.println("Sorry, that is not a valid choice. Please try again.");
        }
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
        while (true) {
            System.out.print("Pay with dollars or credits? ");
            String currency = scanner.nextLine().trim().toLowerCase();
            if (currency.equals("dollar") || currency.equals("dollars")) {
                return "dollars";
            }
            if (currency.equals("credit") || currency.equals("credits")) {
                return "credits";
            }
            System.out.println("Sorry, that is not a valid currency. Please type 'dollars' or 'credits'.");
        }
    }

    public Scanner getScanner() { return scanner; }
}