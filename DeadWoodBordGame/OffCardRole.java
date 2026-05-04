package DeadWoodBordGame;

public class OffCardRole extends Role {
    public OffCardRole(String name, int rankRequired) {
        super(name, rankRequired);
    }

    @Override
    public void payAct(boolean success) {}
}