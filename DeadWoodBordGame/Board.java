package DeadWoodBordGame;

public class Board {
    private Area[] areas;
    
    public Board(Area[] areas) {
        this.areas = areas;
    }

    public Area[] getAreas() { return areas; }
    public void setAreas(Area[] areas) { this.areas = areas; }
}