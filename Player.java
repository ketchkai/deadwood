package DeadWoodBordGame;
public class Player{
    private String name;
    private String dieColor;
    private int rank;
    private int dollars;
    private int credits;
    private Role currentRole;
    private Area location;
    private int finalScore;
    
    public String getDieColor() {
        return dieColor;
    }
    public void setDieColor(String dieColor) {
        this.dieColor = dieColor;
    }
    public int getRank() {
        return rank;
    }
    public int getDollars() {
        return dollars;
    }
    public void setDollars(int dollars) {
        this.dollars = dollars;
    }
    public int getCredits() {
        return credits;
    }
    public void setCredits(int credits) {
        this.credits = credits;
    }
    public Role getCurrentRole() {
        return currentRole;
    }
    public Area getLocation() {
        return location;
    }
    public void setLocation(Area location) {
        this.location = location;
    }
    public int getFinalScore() {
        return finalScore;
    }
    public void setFinalScore(int finalScore) {
        this.finalScore = finalScore;
    }
    public void move(Area target){}
    public void takeRole(Role role){
        currentRole = role;
    }
    public void act(){}
    public void rehearse(){}
    public void upgrade(int level, String payMethod){}
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
}