public class Board {
    private Area[] areas;
    
    public Board(Area[] areas) {
        this.areas = areas;
    }

    public Trailers getTrailers(){
        //Might just want trailers to be an atribue of board
        for(Area area: areas){
            if(area instanceof Trailers){
                return (Trailers)area;
            }
        }
        //this is just so it compiles
        return new Trailers();
    }
    public Area[] getAreas() { return areas; }
    public void setAreas(Area[] areas) { this.areas = areas; }
}