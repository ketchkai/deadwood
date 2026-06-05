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
    private boolean hasWorkedThisTurn;     // acted or rehearsed this turn; blocks both for rest of turn
    private boolean hasUpgradedThisTurn;   // upgraded this turn; only one upgrade per turn allowed
    private final Dice dice;

    public Player(String name, String dieColor) {
        this(name, dieColor, new Dice());
    }

    public Player(String name, String dieColor, Dice dice) {
        this.name = name;
        this.dieColor = dieColor;
        this.rank = 1;
        this.dollars = 0;
        this.credits = 0;
        this.currentRole = null;
        this.dice = (dice != null) ? dice : new Dice();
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
        if (currentRole != null) {
            throw new IllegalStateException(name + " is already working on a role");
        }
        if (!role.canBeTakenBy(this)) {
            throw new IllegalStateException(name + " cannot take that role "
                + "(rank required: " + role.getRankRequired() + ", current rank: " + rank + ")");
        }
        role.assign(this);   // tell the role it's occupied
        currentRole = role;  // tell the player they're on it
    }

    public ActResult act() {
        // precondition: must be on a role, must not have moved or worked this turn
        if (hasMoved || hasWorkedThisTurn || currentRole == null) {
            throw new IllegalStateException(name + " cannot take the act action");
        }
        if (!(location instanceof Set)) {
            // defensive: should never happen if currentRole != null
            throw new IllegalStateException(name + " is not on a set");
        }

        Set curSet = (Set) location;
        int budget = curSet.getSceneCard().getBudget();
        int roll = dice.roll();
        int total = roll + currentRole.getRehearsalChips();
        boolean success = total >= budget;

        currentRole.payAct(success);
        hasWorkedThisTurn = true;

        boolean shotRemoved = false;
        boolean sceneWrapped = false;
        if (success) {
            shotRemoved = true;
            sceneWrapped = curSet.removeShotMarker();
            // scene wrap (payWrapBonuses, removeSceneCard) is handled by Controller via GameManager.endScene(set)
            // Player stays decoupled from GameManager
        }
        return new ActResult(success, roll, total, budget, shotRemoved, sceneWrapped);
    }

    public void rehearse() {
        if (hasMoved || hasWorkedThisTurn || currentRole == null) {
            throw new IllegalStateException(name + " cannot take the rehearse action");
        }
        if (!(location instanceof Set)) {
            throw new IllegalStateException(name + " is not on a set");
        }
        Set curSet = (Set) location;
        int budget = curSet.getSceneCard().getBudget();
        // guaranteed success = lowest possible roll (1) + chips >= budget
        // for example: chips >= budget - 1. at that point, no point rehearsing more
        if (currentRole.getRehearsalChips() >= budget - 1) {
            throw new IllegalStateException(name + " already has guaranteed success");
        }
        currentRole.addRehearsalChip();
        hasWorkedThisTurn = true;
    }

    public void upgrade(int newRank, String currency) {
        if (hasUpgradedThisTurn) {
            throw new IllegalStateException(name + " has already upgraded this turn");
        }
        if (!(location instanceof CastingOffice)) {
            throw new IllegalStateException(name + " is not at the Casting Office");
        }
        if (newRank <= rank) {
            throw new IllegalStateException("Cannot upgrade to rank " + newRank
                + ". Target rank must be higher than current rank " + rank);
        }
        CastingOffice here = (CastingOffice) location;
        int cost = here.getCost(newRank, currency); // throws if currency invalid or rank out of range

        if (currency.equalsIgnoreCase("dollar") || currency.equalsIgnoreCase("dollars")) {
            if (cost > dollars) {
                throw new IllegalStateException(name + " doesn't have enough dollars to upgrade");
            }
            dollars -= cost;
        } else {
            if (cost > credits) {
                throw new IllegalStateException(name + " doesn't have enough credits to upgrade");
            }
            credits -= cost;
        }
        rank = newRank;
        hasUpgradedThisTurn = true;
    }

    public int calculateScore() {
        return dollars + credits + 5 * rank;
    }

    public void dropCurrentRole() {
        if (currentRole != null) {
            currentRole.clearRehearsalChips();
            currentRole.vacate();
            currentRole = null;
        }
    }

    public void endTurn() {
        hasMoved = false;
        hasWorkedThisTurn = false;
        hasUpgradedThisTurn = false;
    }

    public void resetForNewDay() {
        dropCurrentRole();
        endTurn();  // resets all per-turn flags
    }
    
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
    public boolean hasMovedThisTurn() { return hasMoved; }
    public boolean hasWorkedThisTurn() { return hasWorkedThisTurn; }
    public boolean hasUpgradedThisTurn() { return hasUpgradedThisTurn; }
}