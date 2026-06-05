public abstract class Role {
    private final String name;
    private final int rankRequired;
    private final String line;
    private Player occupant;
    private int rehearsalChips;
    private java.awt.Rectangle area;

    public Role(String name, int rankRequired, String line) {
        this.name = name;
        this.rankRequired = rankRequired;
        this.line = line;
        this.occupant = null;
        this.rehearsalChips = 0;
    }

    public abstract void payAct(boolean success);

    public abstract String getRoleType();

    public void addRehearsalChip() {
        this.rehearsalChips++;
    }

    public void clearRehearsalChips() {
        this.rehearsalChips = 0;
    }

    public boolean isAvailable() {
        return occupant == null;
    }

    public boolean canBeTakenBy(Player player) {
        if (player == null) return false;
        return isAvailable() && player.getRank() >= this.rankRequired;
    }

    public void assign(Player player) {
        if (!canBeTakenBy(player)) {
            throw new IllegalStateException("Cannot assign " + player + " to role.");
        }
        this.occupant = player;
    }

    public void vacate() { this.occupant = null; }

    @Override
    public String toString() { return name + " (Rank " + rankRequired + ")"; }

    public String getName() { return name; }
    public int getRankRequired() { return rankRequired; }
    public String getLine() { return line; }
    public Player getOccupant() { return occupant; }
    public int getRehearsalChips() { return rehearsalChips; }
    public java.awt.Rectangle getArea() { return area; }
    public void setArea(java.awt.Rectangle area) { this.area = area; }
}
