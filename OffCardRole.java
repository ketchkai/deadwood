package DeadWoodBordGame;
public class OffCardRole extends Role{
    
    public OffCardRole(String title, int preRec){
        super.name = title;
        super.rankRequred = preRec;
    }
    public Player getOccupant(){
        return super.occupant;
    }
    public String getName(){
        return super.name;
    }
    public int getRequredRank(){
        return super.rankRequred;
    }
    public int getChips(){
        return super.rehearsalChips;
    }
    public void setOccupant(Player player){
        super.occupant = player;
    }
    public void setName(String title){
        super.name = title;
    }
    public void setRequredRank(int preRek){
        super.rankRequred = preRek;
    }
    public void addChip(){
        super.rehearsalChips++;
    }
    public void payAct(boolean sucess){

    }
}