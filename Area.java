public abstract class Area {
    private String name;
    private Area[] adjacentAreas;
    
    public Area(String name) {
        this.name = name;
    }

    public boolean isAdjacent(Area toCheck) {
        if (adjacentAreas == null) return false;
        for (Area a : adjacentAreas) {
            if (a == toCheck) return true;
        }
        return false;
    }

    public String onPlayerArrival(Player player) {
        return null;
    }

    public abstract java.util.Set<Action> availableActions();

    @Override
    public String toString() { return name; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Area[] getAdjacentAreas() { return adjacentAreas; }
    public void setAdjacentAreas(Area[] adjacentAreas) { this.adjacentAreas = adjacentAreas; }
}
