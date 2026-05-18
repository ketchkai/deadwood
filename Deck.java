import java.util.Random;

public class Deck {
    private SceneCard[] cards;
    private int topOfDeck;

    public Deck(SceneCard[] cards) {
        this.cards = cards;
        this.topOfDeck = 0;
    }

    public SceneCard dealCard() {
        if (topOfDeck >= cards.length) {
            return null;
        }
        SceneCard card = cards[topOfDeck];
        topOfDeck++;
        return card;
    }

    public void shuffle() {
        Random rng = new Random();
        for (int i = cards.length - 1; i > topOfDeck; i--) {
            int j = topOfDeck + rng.nextInt(i - topOfDeck + 1);
            SceneCard tmp = cards[i];
            cards[i] = cards[j];
            cards[j] = tmp;
        }
    }

    public SceneCard[] getCards() { return cards; }
    public void setCards(SceneCard[] cards) {this.cards = cards; }
}
