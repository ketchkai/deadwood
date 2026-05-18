import java.util.Scanner;

public class CLIView implements View{
    private Scanner scanner;

    // column widths for tabular displays
    private static final String INDENT = "    ";
    private static final String SUB_INDENT = "        ";
    private static final String LINE_INDENT = "            ";

    public CLIView() {
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void showBoard(Board board) {
        System.out.println();
        System.out.println("DEADWOOD STUDIOS BACKLOT");
        System.out.println();
        for (Area area : board.getAreas()) {
            String status = "";
            if (area instanceof Set) {
                Set set = (Set) area;
                SceneCard card = set.getSceneCard();
                if (card == null) {
                    status = "scene wrapped";
                } else if (card.isFaceUp()) {
                    status = card.getTitle() + ", $" + card.getBudget() + "M, "
                        + set.getShotMarkers() + " shots left";
                } else {
                    status = "scene face down, "
                        + set.getShotMarkers() + (set.getShotMarkers() == 1 ? " shot" : " shots");
                }
            }
            // conditional formatting
            if (status.isEmpty()) {
                System.out.println(INDENT + area.getName());
            } else {
                System.out.printf(INDENT + "%-20s%s%n", area.getName(), status);
            }
        }
    }

    @Override
    public void displayPlayerInfo(Player player) {
        System.out.println();
        System.out.println(player.getName());
        System.out.println(INDENT + "Rank " + player.getRank());
        System.out.println(INDENT + "$" + player.getDollars());
        System.out.println(INDENT + player.getCredits() + "cr");
        System.out.println(INDENT + player.getLocation().getName());
        Role r = player.getCurrentRole();
        if (r != null) {
            System.out.println(INDENT + roleSummary(r));
            if (r.getRehearsalChips() > 0) {
                System.out.println(INDENT + r.getRehearsalChips()
                    + (r.getRehearsalChips() == 1 ? " chip" : " chips"));
            }
        }
    }

    private String roleSummary(Role r) {
        String line = r.getLine();
        if (line == null || line.isEmpty()) return r.getName();
        return r.getName() + ", \"" + line + "\"";
    }

    @Override
    public void displayLocations(Player[] players, int active) {
        System.out.println();
        System.out.println("PLAYER LOCATIONS");
        System.out.println();
        for (int i = 0; i < players.length; i++) {
            String marker = (i == active) ? "* " : "  ";
            String role = (players[i].getCurrentRole() != null)
                ? "    " + players[i].getCurrentRole().getName()
                : "";
            // fixed-width columns; role column conditional so no trailing whitespace
            String row = String.format("  %s%-14s %-8s %-7s %-7s %-15s",
                marker,
                players[i].getName(),
                "Rank " + players[i].getRank(),
                "$" + players[i].getDollars(),
                players[i].getCredits() + "cr",
                players[i].getLocation().getName());
            System.out.println((row + role).replaceAll("\\s+$", ""));
        }
        System.out.println();
        System.out.println("(* = active player)");
    }

    @Override
    public void displayRoleInfo(Role role) {
        String occupancy = (role.getOccupant() == null)
            ? "available"
            : "occupied by " + role.getOccupant().getName();
        // fixed-width columns: name(22) rank(8) occupancy(rest)
        System.out.printf(SUB_INDENT + "%-22s %-8s %s%n",
            role.getName(),
            "Rank " + role.getRankRequired(),
            occupancy);
        if (role.getLine() != null && !role.getLine().isEmpty()) {
            System.out.println(LINE_INDENT + "\"" + role.getLine() + "\"");
        }
    }

    @Override
    public void displaySetInfo(Set set) {
        System.out.println();
        System.out.println(set.getName().toUpperCase());
        SceneCard card = set.getSceneCard();
        if (card == null) {
            System.out.println(INDENT + "Scene wrapped, no card here.");
            return;
        }
        System.out.println();
        if (card.isFaceUp()) {
            System.out.println(INDENT + card.getTitle());
            System.out.println(INDENT + "Budget $" + card.getBudget() + "M");
        } else {
            System.out.println(INDENT + "Scene face down");
            System.out.println(INDENT + "Budget unknown");
        }
        System.out.println(INDENT + "Shots " + set.getShotMarkers() + " / " + set.getMaxShots());
        System.out.println();
        System.out.println(INDENT + "Off-card roles");
        for (Role role : set.getOffCardRoles()) {
            displayRoleInfo(role);
        }
        if (card.isFaceUp()) {
            System.out.println();
            System.out.println(INDENT + "On-card roles");
            for (Role role : card.getOnCardRoles()) {
                displayRoleInfo(role);
            }
        }
    }

    @Override
    public void displayUpgradeTable(Integer[][] upgradeTable) {
        System.out.println();
        System.out.println("UPGRADE COSTS");
        System.out.println();
        System.out.printf(INDENT + "%-8s %-10s %s%n", "Rank", "Dollars", "Credits");
        for (int r = 0; r < upgradeTable.length; r++) {
            int rank = r + 2;
            Integer dollars = upgradeTable[r][0];
            Integer credits = upgradeTable[r][1];
            System.out.printf(INDENT + "%-8d %-10s %s%n",
                rank,
                (dollars == null ? "-" : "$" + dollars),
                (credits == null ? "-" : credits + "cr"));
        }
    }


    @Override
    public String promptAction() {
        System.out.println();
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

        System.out.println();
        System.out.println(players[0].getName() + " wins with " + players[0].getFinalScore() + " points.");
        System.out.println();
        System.out.println("Final standings");
        System.out.println();
        for (int i = 0; i < players.length; i++) {
            System.out.printf(INDENT + "%-14s %d%n", players[i].getName(), players[i].getFinalScore());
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
        System.out.println();
        System.out.println("Adjacent areas");
        for (int i = 0; i < choices.length; i++) {
            System.out.println(INDENT + (i + 1) + ". " + choices[i].getName());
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
        System.out.println();
        System.out.println("Available roles");
        for (int i = 0; i < choices.length; i++) {
            System.out.printf(INDENT + "%d. %-22s Rank %d  %s%n",
                (i + 1),
                choices[i].getName(),
                choices[i].getRankRequired(),
                choices[i].getRoleType());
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