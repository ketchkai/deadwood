package DeadWoodBordGame;
public class CastingOffice extends Area{
    private Integer[][] upgradeTable;
    public Integer[][] getUpgradeOptions(){
        return upgradeTable;
    }
    public int getCost(int level, String paymentType){
        return 0;
    }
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