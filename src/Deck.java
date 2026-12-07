public class Deck {
    private Card[] cards = new Card[52];
    private int top = 0;

    public Deck() {
        String[] suits = {"♣", "♦", "♥", "♠"};
        String[] ranks = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A"};
        int index = 0;
        for (String suit : suits) {
            for (String rank : ranks) {
                cards[index] = new Card(rank, suit);
                index++;
            }
        }
    }

    public void shuffle() {
        for (int i = 0; i < cards.length; i++) {
            int j = (int) (Math.random() * cards.length);
            Card temp = cards[i];
            cards[i] = cards[j];
            cards[j] = temp;
        }
    }

    public Card dealCard() {
        return cards[top++];
    }
}
