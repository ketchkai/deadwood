package DeadWoodBordGame;
public class Deck {
    private SceneCard[] cards;
    private int topOfDeck;

    public SceneCard dealCard(){
        topOfDeck++;
        return cards[topOfDeck-1];
    }
    public Deck(SceneCard[] deck){
        cards = deck;
    }
}