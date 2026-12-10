
//Deck class
public class Deck {

    //Variables
    private Card[] cards = new Card[52];
    private int top = 0;

    //Deck Builder
    public Deck() {
        int index = 0;
        for (int suit = 0; suit < 4; suit++) {
            for (int rank = 0; rank < 13; rank++) {
                cards[index] = new Card(rank, suit);
                index++;
            }
        }
    }

    //Shuffle Deck
    public void shuffle() {
        for (int i = 0; i < cards.length; i++) {
            int j = (int) (Math.random() * cards.length);
            Card temp = cards[i];
            cards[i] = cards[j];
            cards[j] = temp;
        }
        top = 0;
    }

    //Card Deal
    public Card dealCard() {;
        return cards[top++];
    }
}
