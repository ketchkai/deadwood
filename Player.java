public class Player {
    private String name;
    private String dieColor;
    private int rank;
    private int dollars;
    private int credits;
    private Role currentRole;
    private Area location;
    private int finalScore;
    private boolean hasMoved; 
    //I would like to find I better way to do this but this is the first that came to mind

    public Player(String name, String dieColor) {
        this.name = name;
        this.dieColor = dieColor;
        this.rank = 1;
        this.dollars = 0;
        this.credits = 0;
        this.currentRole = null;
    }

    public void move(Area area) {
        //checking if it is valid to take the move action
        if(!hasMoved && currentRole == null){
            //checking if the move itself is valid
            if(location.isAdjacent(area)){
                location = area;
                hasMoved = true;
            }else{
                throw new IllegalStateException("cannot complete " + name + "'s move, areas are not adjacent");
            }
        }else{
            throw new IllegalStateException(name + " cannot take the move action");

        }
    }

    public void takeRole(Role role) {
        //checking if the action is do able
        //canBeTakenBy throws the exception
        if(currentRole == null && role.canBeTakenBy(this)){
            currentRole = role;
            //end the turn
        }
    }

    public void act() {
       //checking if the action is do able
        if(!hasMoved && currentRole != null){
            Set curSet = (Set)location;
            boolean success = curSet.getSceneCard().getBudget() < Dice.roll() + currentRole.getRehearsalChips();
            //I think this violates one of the coupling pricaples so we might need to rethink this
            currentRole.payAct(success);
            if(success){
                if(curSet.removeShotMarker()){
                    GameManager.endScene(curSet);
                }
            }
            //end the turn
        }else{
            throw new IllegalStateException(name + " cannot take the act action");
        }
    }

    public void rehearse() {
        //checking if a rehearse action is posable
        if(!hasMoved && currentRole != null){
            Set curSet = (Set)location;
            //checking if they have enough chips to otomaticly succed
            if(curSet.getSceneCard().getBudget() <= currentRole.getRehearsalChips()){
                currentRole.addRehearsalChip();
                //end the turn
            }else{
                throw new IllegalStateException(name + "must take the act action");
            }
        }else{
            throw new IllegalStateException(name + " cannot take the rehearse action");
        }
    }

    public void upgrade(int newRank, String currency) {
        if(location instanceof CastingOffice){
            CastingOffice here = (CastingOffice)location;
            //this method will check if the currency string is vailid
            int cost = here.getCost(newRank, currency);
            if(currency.equals("dollars")){
                if(cost < dollars){
                    credits -= cost;
                    rank = newRank;
                }
                throw new IllegalStateException(name + " doesn't have enough dollars to upgrade");
            }else{
                if(cost < credits){
                    credits -= cost;
                    rank = newRank;
                }
                throw new IllegalStateException(name + " doesn't have enough credits to upgrade");
            }
        }else{
            throw new IllegalStateException(name + " is not on the casting Office");
        }
    }

    public int calculateScore() {
        return dollars + credits + 5 * rank;
    }

    public void resetForNewDay() {}
    public void endTurn() {}
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDieColor() { return dieColor; }
    public void setDieColor(String dieColor) { this.dieColor = dieColor; }
    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }
    public int getDollars() { return dollars; }
    public void setDollars(int dollars) { this.dollars = dollars; }
    public int getCredits() { return credits; }
    public void setCredits(int credits) { this.credits = credits; }
    public Role getCurrentRole() { return currentRole; }
    public void setCurrentRole(Role currentRole) { this.currentRole = currentRole; }
    public Area getLocation() { return location; }
    public void setLocation(Area location) { this.location = location; }
    public int getFinalScore() { return finalScore; }
    public void setFinalScore(int finalScore) { this.finalScore = finalScore; }
}