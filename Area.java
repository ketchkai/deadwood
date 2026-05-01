package DeadWoodBordGame;

public abstract class Area{
    protected String name;
    protected Area[] adjacentAreas;
    public abstract String getName();
    public abstract void setName(String name);
    public abstract boolean isAdjacent(Area toCheck);
    public abstract Area[] getadjacentAreas();
}