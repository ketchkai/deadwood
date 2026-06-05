import javax.xml.parsers.ParserConfigurationException;

public class GameManager {
    private static final String BOARD_XML = "board.xml";
    private static final String CARDS_XML = "cards.xml";
    private static final int SCENES_PER_DAY = 10;

    private int currentDay;
    private int maxDays;
    private Player[] players;
    private Board board;
    private Deck deck;
    private int activePlayerIndex;

    private boolean dayJustEnded;
    private boolean gameEnded;

    private final Dice roller;

    // Observer pattern, GameManager is the Subject
    private final java.util.List<GameObserver> observers = new java.util.ArrayList<>();

    public void addObserver(GameObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }

    // notify every registered observer to refresh from current model state
    public void notifyObservers() {
        for (GameObserver o : observers) {
            o.update(this);
        }
    }

    public GameManager() {
        this(new Dice());
    }

    public GameManager(Dice roller) {
        this.roller = (roller != null) ? roller : new Dice();
    }

    public void newGame(String[] playerNames) {
        if (playerNames == null || playerNames.length < 2 || playerNames.length > 8) {
            throw new IllegalArgumentException("Player count must be between 2 and 8.");
        }
        loadBoardAndDeck();
        createPlayers(playerNames);
        currentDay = 1;
        maxDays = (playerNames.length <= 3) ? 3 : 4;
        activePlayerIndex = 0;
        gameEnded = false;
        dayJustEnded = false;
        startNewDay();
        notifyObservers();
    }

    private void loadBoardAndDeck() {
        try {
            XMLParser parser = new XMLParser();
            Area[] areas = parser.parseBoard(BOARD_XML);
            if (areas == null) {
                throw new IllegalStateException("Failed to parse " + BOARD_XML);
            }
            this.board = new Board(areas);
            SceneCard[] cards = parser.parseCards(CARDS_XML);
            if (cards == null) {
                throw new IllegalStateException("Failed to parse " + CARDS_XML);
            }
            this.deck = new Deck(cards);
        } catch (ParserConfigurationException e) {
            throw new IllegalStateException("XML parser configuration error: " + e.getMessage(), e);
        }
    }

    private void createPlayers(String[] names) {
        players = new Player[names.length];
        char[] colors = {'b', 'c', 'g', 'o', 'p', 'r', 'v', 'y'};
        for (int i = 0; i < names.length; i++) {
            players[i] = new Player(names[i], String.valueOf(colors[i]), roller);
        }
        int n = names.length;
        if (n == 5) {
            for (Player p : players) p.setCredits(2);
        } else if (n == 6) {
            for (Player p : players) p.setCredits(4);
        } else if (n == 7 || n == 8) {
            for (Player p : players) p.setRank(2);
        }
    }

    private void startNewDay() {
        Trailers trailers = board.getTrailers();
        for (Player player : players) {
            player.dropCurrentRole();
            player.setLocation(trailers);
            player.endTurn();  // clears hasMoved
        }
        deck.shuffle();
        java.util.Iterator<SceneCard> it = deck.iterator();
        for (Set set : board.getSets()) {
            set.removeSceneCard();
            set.resetShotMarkers();
            if (it.hasNext()) {
                set.placeSceneCard(it.next());
            }
        }
    }

    public void endScene(Set set) {
        payWrapBonuses(set);
        clearRolesOnSet(set);
        set.removeSceneCard();
        if (countUnwrappedScenes() <= 1) {
            endDay();
        }
        notifyObservers();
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
            if (s.hasActiveScene()) count++;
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
        for (int i = 0; i < n; i++) dice[i] = roller.roll();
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
        if (currentDay >= maxDays) {
            endGame();
            return;
        }
        currentDay++;
        startNewDay();
        dayJustEnded = true;
    }

    public void endGame() {
        if (players != null) {
            for (Player p : players) {
                p.setFinalScore(p.calculateScore());
            }
        }
        gameEnded = true;
        notifyObservers();
    }

    // lifecycle state flags polled by Controller

    public boolean isDayJustEnded() { return dayJustEnded; }
    public void clearDayJustEnded() { dayJustEnded = false; }
    public boolean isGameEnded() { return gameEnded; }

    // player rotation

    public Player getActivePlayer() {
        if (players == null || players.length == 0) return null;
        return players[activePlayerIndex];
    }

    public void nextPlayer() {
        if (players == null || players.length == 0) return;
        activePlayerIndex = (activePlayerIndex + 1) % players.length;
    }

    // getters/setters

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