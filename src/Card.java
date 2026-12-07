//Imports
import java.util.Random;

public class Card implements Comparable<Card>{
    //Variable Initialisation

    private final int RANK, SUIT;
    private static final Random GENERATOR = new Random();

    //String Initialisation

    private static final String[] RANKS = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K", "A"};
    private static final String[] SUITS = {"♣", "♦", "♥", "♠"};

    //Constructor

    public Card() {
        RANK = GENERATOR.nextInt(RANKS.length);
        SUIT = GENERATOR.nextInt(SUITS.length);
    }

    public Card(int rank, int suit) {
        this.RANK = rank;
        this.SUIT = suit;
    }

    //Getters

    public String getRank() {
        return RANKS[RANK];
    }

    public String getSuit() {
        return SUITS[SUIT];
    }

    public int getRankValue() {
        return RANK;
    }

    //Methods
    @Override
    public String toString() {
        return getRank() + " of " + getSuit();
    }

    @Override
    public int compareTo(Card otherCard) {
        if (this.getRankValue() > otherCard.getRankValue()) return 1;
        else if (this.getRankValue() < otherCard.getRankValue()) return -1;
        else return 0;
    }
}
