public class OffCardRole extends Role {
    public OffCardRole(String name, int rankRequired) {
        super(name, rankRequired);
    }

    @Override
    public void payAct(boolean success) {
        super.getOccupant().setDollars((super.getOccupant().getDollars() + 1));
        if(success){
            super.getOccupant().setCredits(super.getOccupant().getCredits() + 1);
        }
    }
}