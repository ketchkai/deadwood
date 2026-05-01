package DeadWoodBordGame;
public abstract class Role{
    protected String name;
    protected int rankRequred;
    protected Player occupant;
    protected int rehearsalChips;
    public abstract Player getOccupant();
    public abstract String getName();
    public abstract int getRequredRank();
    public abstract int getChips();
    public abstract void setOccupant(Player player);
    public abstract void setName(String title);
    public abstract void setRequredRank(int preRek);
    public abstract void addChip();
    public abstract void payAct(boolean sucess);
}