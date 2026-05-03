package DeadWoodBordGame;

public abstract class Role {
    private String name;
    private int rankRequred;
    private Player occupant;
    private int rehearsalChips;

    public Role(String name, int rankRequired) {
        this.name = name;
        this.rankRequred = rankRequired;
        this.rehearsalChips = 0;
    }

    public abstract void payAct(boolean success);

    public void addRehearsalChip() {
        this.rehearsalChips++;
    }

    public void clearRehearsalChips() {
        this.rehearsalChips = 0;
    }

    public boolean isAvailable() {
        return occupant == null;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getRankRequired() { return rankRequred; }
    public void setRankRequired(int rankRequired) { this.rankRequred = rankRequired; }
    public Player getOccupant() { return occupant; }
    public void setOccupant(Player occupant) { this.occupant = occupant; }
    public int getRehearsalChips() { return rehearsalChips; }
    public void setRehearsalChips(int rehearsalChips) { this.rehearsalChips = rehearsalChips; }
}