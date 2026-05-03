package DeadWoodBordGame;

import java.util.Currency;

public class Player {
    private String name;
    private String dieColor;
    private int rank;
    private int dollars;
    private int credits;
    private Role currentRole;
    private Area location;
    private int finalScore;

    public Player(String name, String dieColor) {
        this.name = name;
        this.dieColor = dieColor;
        this.rank = 1;
        this.dollars = 0;
        this.credits = 0;
        this.currentRole = null;
    }

    public void move(Player player, Area area) {}

    public void takeRole(Player player, Role role) {}

    public void act(Player player) {}

    public void rehearse(Player player) {}

    public void upgrade(Player player, int newRank, String currency) {}

    public int calculateScore() {
        return dollars + credits + 5 * rank;
    }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDieColor() { return dieColor; }
    public void setDieColor(String dieColor) { this.dieColor = dieColor; }
    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }
    public int getDollars() { return dollars; }
    public void setDollars(int dollars) { this.dollars = dollars; }
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
    public Role getCurrentRole() { return currentRole; }
    public void setCurrentRole(Role currentRole) { this.currentRole = currentRole; }
    public Area getLocation() { return location; }
    public void setLocation(Area location) { this.location = location; }
    public int getFinalScore() { return finalScore; }
    public void setFinalScore(int finalScore) { this.finalScore = finalScore; }
}