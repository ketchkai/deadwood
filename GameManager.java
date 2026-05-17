public class GameManager {
    private int currentDay;
    private int maxDays;
    private Player[] players;
    private Board board;
    private Deck deck;
    private int activePlayerIndex;

    public void newGame(int numPlayers) {}

    public void endScene(Set set) {
        payWrapBonuses(set);
        clearRolesOnSet(set);
        set.removeSceneCard();
        if (countUnwrappedScenes() <= 1) {
            endDay();
        }
    }

    private void clearRolesOnSet(Set set) {
        SceneCard card = set.getSceneCard();
        if (card != null) {
            for (OnCardRole role : card.getOnCardRoles()) {
                Player occupant = role.getOccupant();
                if (occupant != null) occupant.dropCurrentRole();
            }
        }
        for (OffCardRole role : set.getOffCardRoles()) {
            Player occupant = role.getOccupant();
            if (occupant != null) occupant.dropCurrentRole();
        }
    }

    private int countUnwrappedScenes() {
        int count = 0;
        for (Set s : board.getSets()) {
            if (!s.isWrapped()) count++;
        }
        return count;
    }

    public void payWrapBonuses(Set set) {
        SceneCard card = set.getSceneCard();
        if (card == null || card.isEmpty()) {
            // no on-card players means no bonuses for anyone
            return;
        }
        payOnCardBonuses(card);
        payOffCardBonuses(set.getOffCardRoles());
    }

    private void payOnCardBonuses(SceneCard card) {
        OnCardRole[] roles = sortRolesByRankDescending(card.getOnCardRoles());
        int[] dice = rollSortedDescending(card.getBudget());
        // cyclical distribution: dice[i] is assigned to roles[i % roles.length]
        int[] perRoleTotals = new int[roles.length];
        for (int i = 0; i < dice.length; i++) {
            perRoleTotals[i % roles.length] += dice[i];
        }
        for (int i = 0; i < roles.length; i++) {
            Player occupant = roles[i].getOccupant();
            if (occupant != null) {
                occupant.setDollars(occupant.getDollars() + perRoleTotals[i]);
            }
        }
    }

    private void payOffCardBonuses(OffCardRole[] offCardRoles) {
        for (OffCardRole role : offCardRoles) {
            Player occupant = role.getOccupant();
            if (occupant != null) {
                occupant.setDollars(occupant.getDollars() + role.getRankRequired());
            }
        }
    }

    // roll N dice and return them sorted descending
    private int[] rollSortedDescending(int n) {
        int[] dice = new int[n];
        for (int i = 0; i < n; i++) dice[i] = Dice.roll();
        // sort ascending then reverse
        java.util.Arrays.sort(dice);
        for (int i = 0, j = n - 1; i < j; i++, j--) {
            int tmp = dice[i]; dice[i] = dice[j]; dice[j] = tmp;
        }
        return dice;
    }

    // return a new array of the roles sorted by rankRequired descending
    private OnCardRole[] sortRolesByRankDescending(OnCardRole[] roles) {
        OnCardRole[] sorted = roles.clone();
        // simple insertion sort
        for (int i = 1; i < sorted.length; i++) {
            OnCardRole key = sorted[i];
            int j = i - 1;
            while (j >= 0 && sorted[j].getRankRequired() < key.getRankRequired()) {
                sorted[j + 1] = sorted[j];
                j--;
            }
            sorted[j + 1] = key;
        }
        return sorted;
    }

    public void endDay() {
        // the ++ increments currentDay befor making the compairisn 
        if(++currentDay != maxDays){
            for(Player player : players){
                player.setLocation(board.getTrailers());
            }
        }else{
            endGame();
        }
    }

    public void setupBoard() {}
    
    public void startDay() {}
    
    public Player getActivePlayer() {
        if (players == null || players.length == 0) return null;
        return players[activePlayerIndex];
    }

    public void nextPlayer() {
        if (players == null || players.length == 0) return;
        activePlayerIndex = (activePlayerIndex + 1) % players.length;
    }

    public void endGame() {}

    public int getCurrentDay() { return currentDay; }
    public void setCurrentDay(int currentDay) { this.currentDay = currentDay; }
    public int getMaxDays() { return maxDays; }
    public void setMaxDays(int maxDays) { this.maxDays = maxDays; }
    public Player[] getPlayers() { return players; }
    public void setPlayers(Player[] players) { this.players = players; }
    public Board getBoard() { return board; }
    public void setBoard(Board board) { this.board = board; }
    public Deck getDeck() { return deck; }
    public void setDeck(Deck deck) { this.deck = deck; }
}