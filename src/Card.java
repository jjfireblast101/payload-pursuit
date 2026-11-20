//Imports
import java.util.Random;
public class Card {
    //Variable Initialisation

    private final int RANK, SUIT;
    private static final Random GENERATOR = new Random();

    //String Initialisation

    private static final String[] RANKS = {"2", "3", "4", "5", "6", "7", "8", "9", "10", "Jack", "Queen", "King", "Ace"};
    private static final String[] SUITS = {"♣", "♦", "♥", "♠"};

    //Constructor

    public Card(){
        RANK = GENERATOR.nextInt(RANKS.length);
        SUIT = GENERATOR.nextInt(SUITS.length);
    }

    //Getters

    public String getRank() {
        return RANKS[RANK];
    }

    public String getSuit() {
        return SUITS[SUIT];
    }

    //Methods

    public String toString() {
        return getRank() + " of " + getSuit();
    }
}
