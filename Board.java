public class Board {
    private Area[] areas;
    private Trailers trailers;
    private Set[] sets;
    private CastingOffice castingOffice;
    
    public Board(Area[] areas) {
        this.areas = areas;
        int setCount = 0;
        for (Area a : areas) {
            if (a instanceof Set) setCount++;
            else if (a instanceof Trailers) trailers = (Trailers) a;
            else if (a instanceof CastingOffice) castingOffice = (CastingOffice) a;
        }
        sets = new Set[setCount];
        int i = 0;
        for (Area a : areas) {
            if (a instanceof Set) sets[i++] = (Set) a;
        }
    }

    public Trailers getTrailers() { return trailers; }
    public Set[] getSets() { return sets; }
    public CastingOffice getCastingOffice() { return castingOffice; }
    public Area[] getAreas() { return areas; }
    public void setAreas(Area[] areas) { this.areas = areas; }
}
