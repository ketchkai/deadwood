public class OffCardRole extends Role {
    public OffCardRole(String name, int rankRequired, String line) {
        super(name, rankRequired, line);
    }

    @Override
    public void payAct(boolean success) {
        super.getOccupant().setDollars((super.getOccupant().getDollars() + 1));
        if(success){
            super.getOccupant().setCredits(super.getOccupant().getCredits() + 1);
        }
    }

    @Override
    public String getRoleType() { return "off-card"; }
}
