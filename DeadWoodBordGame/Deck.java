package DeadWoodBordGame;

public class Deck {
    private SceneCard[] cards;
    private int topOfDeck;

    public Deck(SceneCard[] cards) {
        this.cards = cards;
    }

    public SceneCard dealCard() {
        topOfDeck++;
        return cards[topOfDeck-1];
    }

    public void shuffle() {
        // TODO: implement shuffle?
    }

    public SceneCard[] getCards() { return cards; }
    public void setCards(SceneCard[] cards) {this.cards = cards; }
}