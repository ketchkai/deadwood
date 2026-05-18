public class OnCardRole extends Role {
    public OnCardRole(String name, int rankRequired, String line) {
        super(name, rankRequired, line);
    }

    @Override
    public void payAct(boolean success) {
        if(success){
            super.getOccupant().setCredits(super.getOccupant().getCredits() + 2);
        }
    }

    @Override
    public String getRoleType() { return "on-card"; }
}
