import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Random;

// Iterator design pattern
// dealing the next card IS sequential traversal from the top, so exposing it as an iterator lets clients consume cards without knowing the internal array/index
public class Deck implements Iterable<SceneCard> {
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

    // Iterator over the undealt cards, top first
    // next() advances the same cursor dealCard() uses, so iterating deals from the deck
    @Override
    public Iterator<SceneCard> iterator() {
        return new Iterator<SceneCard>() {
            @Override
            public boolean hasNext() {
                return topOfDeck < cards.length;
            }

            @Override
            public SceneCard next() {
                if (!hasNext()) {
                    throw new NoSuchElementException("Deck is empty");
                }
                return dealCard();
            }
        };
    }

    public SceneCard[] getCards() { return cards; }
    public void setCards(SceneCard[] cards) { this.cards = cards; }
}
