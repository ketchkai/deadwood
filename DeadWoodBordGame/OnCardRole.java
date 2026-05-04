package DeadWoodBordGame;

public class OnCardRole extends Role {
    public OnCardRole(String name, int rankRequired) {
        super(name, rankRequired);
    }

    @Override
    public void payAct(boolean success) {}
}