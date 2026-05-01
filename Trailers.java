package DeadWoodBordGame;

class Trailers extends Area{
    public String getName(){
        return super.name;
    }
    public void setName(String name){
        super.name = name;
    }
    public boolean isAdjacent(Area toCheck){
        for(Area adj :super.adjacentAreas){
            if(adj.getName().equals(toCheck.getName())){
                return true;
            }
        }
        
        return false;
    }
    public Area[] getadjacentAreas(){
        return super.adjacentAreas;
    }
    
}