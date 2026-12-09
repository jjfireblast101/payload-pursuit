import java.util.Scanner;

public class PayloadPursuit {
    //---Variables---
    //Game Rules
    private static final int numberOfRounds = 5;
    private static final int initialTarget = 36;
    private static final int overshootMultiplier = 2;
    private static final int perfectBonus = -4;
    private static final int shiftUndershoot = 4;
    private static final int shiftOvershoot = -4;
    private static final int simMinGuess = 2;
    private static final int simMaxGuess = 6;
    private static final int simOffset = 2;

    //Constants
    private static final int maxPlayers = 200;
    private static final int maxPlayerHistory = 20;

    //Shared Tools
    private static final Scanner input = new Scanner(System.in);
    private static final Deck deck = new Deck();
    //---Match / Rounds---

    //Ask How Many To Draw
    public static int DrawNumber() {
        int drawNumber = 0;
        while (true) {
            System.out.print("Enter Number of Cards to Draw: ");
            drawNumber = input.nextInt();
            if (drawNumber < 7) {
                break;
            }
            else if (drawNumber > 1) {
                break;
            }
            else {
                System.out.println("Please input a number between 2-6");
            }
        }
        return drawNumber;
    }

    //Draw Hand
    public static Card[] DrawHand(int numberOfCards){
        Card[] hand = new Card[numberOfCards];
        for (int i = 0; i < numberOfCards; i++){
            hand[i] = deck.dealCard();
        }
        System.out.println("Drew " + numberOfCards + " Cards");
        return hand;
    }

    //Display Hand
    public static void DisplayHand(Card[] hand){
        System.out.print("You Drew: ");
        for (int i = 0; i < hand.length - 1; i++){
            System.out.print(hand[i].toString() + " ");
        }
    }

    //Score
    public static int Score(int total, int goal){
        if (total == goal) {
            return perfectBonus;
        }
        else if (total < goal) {
            return goal - total;
        }
        else {
            return overshootMultiplier * total - goal;
        }
    }

    //Hand Total
    public static int HandTotal(Card[] hand, int goal){
        int total = 0;
        int aces = 0;
        for (int i = 0; i < hand.length; i++){
            int rank = hand[i].getRankValue();
            if (rank == 12) {
                total += 11;
                aces++;
            }
            else if (rank > 8) {
                total += 10;
            }
            else {
                total += rank + 2;
            }
        }
        int best = total;
        for (int i = 0; i <= aces; i++){
            if (Score(total - 10 * i, goal) < Score(best, goal)) {
                best = total - 10 * i;
            }
        }
        return best;
    }

    //Who wins the round
    public static String RoundWin(int first, int second, String firstPlayer, String secondPlayer){
        if (first < second) {
            return (firstPlayer + "won this round by " + (second - first) + "points");
        }
        else {
            return (secondPlayer + "won this round by " + (first - second) + "points");
        }
    }

    //Goal alterations
    public static int GoalChanges(int firstTotal, int secondTotal, int goal){
        if (firstTotal < goal && secondTotal < goal) {
            return goal += shiftUndershoot;
        }
        if (firstTotal > goal && secondTotal > goal) {
            return goal += shiftOvershoot;
        }
        return goal;
    }

    //Round
    public static int[] MatchRound(int goal, String firstPlayer, String secondPlayer){
        Card[] firstPlayerHand;
        Card[] secondPlayerHand;
        deck.shuffle();
        System.out.println("Shuffled Deck");
        System.out.println("Current Goal: " + goal);
        System.out.println(firstPlayer + " goes first");
        firstPlayerHand = DrawHand(DrawNumber());
        DisplayHand(firstPlayerHand);
        int firstTotal = HandTotal(firstPlayerHand, goal);
        int firstScore = Score(firstTotal,goal);
        System.out.println("It is now " + secondPlayer + "'s turn");
        secondPlayerHand = DrawHand(DrawNumber());
        DisplayHand(secondPlayerHand);
        int secondTotal = HandTotal(secondPlayerHand, goal);
        int secondScore = Score(secondTotal,goal);
        System.out.println(RoundWin(firstScore, secondScore, firstPlayer, secondPlayer));
        return new int[] {firstScore, secondScore, GoalChanges(firstTotal, secondTotal, goal)};
    }

    //Match
    public static void Match(){
        System.out.println("You have selected to play a Match");
        System.out.print("Please enter your name: ");

        for (int i = 0; i < numberOfRounds; i++) {
            MatchRound(initialTarget, )
        }
    }

    //---Menus---

    //Main Menu
    public static void MainMenu(){
        System.out.println("--------- Payload Pursuit ---------");
        System.out.println("1: Play Match");
        System.out.println("2: View Leaderboard");
        System.out.println("3: Search Player History");
        System.out.println("4: Compare Two Players");
        System.out.println("5: Players with X or more Wins");
        System.out.println("6: Run Simulation");
        System.out.println("7: Close Game");
        MenuOption();
    }

    //Select Menu Option
    public static void MenuOption(){
        int choice = 0;
        while (true) {
            System.out.print("Please input selection: ");
            choice = input.nextInt();
            if (choice == 1) {
                //play match
                break;
            }
            else if (choice == 2) {
                //leaderboard
                break;
            }
            else if (choice == 3){
                //history
                break;
            }
            else if (choice == 4){
                //Compare
                break;
            }
            else if (choice == 5) {
                //Players with x wins
                break;
            }
            else if (choice == 6){
                //Sim
                break;
            }
            else if (choice == 7){
                System.exit(0);
                break;
            }
            else{
                System.out.println("Please pick a number between 1 and 7");
            }
        }
    }

    //Main Function
    public static void main(String[] args){
        while (true) {
            MainMenu();
            MenuOption();
        }
    }
}
