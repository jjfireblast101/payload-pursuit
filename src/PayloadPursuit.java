import java.util.Scanner;
import java.util.Random;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;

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
    private static final Random random = new Random();

    //Leaderboard Storage
    private static final String saveFile = "leaderboard.txt";
    private static String[] names = new String[maxPlayers];
    private static int[] wins = new int[maxPlayers];
    private static int[] draws = new int[maxPlayers];
    private static int[] losses = new int[maxPlayers];
    private static String[][] history = new String[maxPlayers][maxPlayerHistory];
    private static int[] historyCount = new int[maxPlayers];
    private static int playerCount = 0;

    //---Leaderboard / History---

    //Load From File
    public static void LoadData(){
        try{
            Scanner file = new Scanner(new File(saveFile));
            while (file.hasNext() && playerCount < maxPlayers) {
                names[playerCount] = file.next();
                wins[playerCount] = file.nextInt();
                draws[playerCount] = file.nextInt();
                losses[playerCount] = file.nextInt();
                int entries = file.nextInt();
                for (int i = 0; i < entries; i++) {
                    String entry = file.next();
                    if (historyCount[playerCount] < maxPlayerHistory) {
                        history[playerCount][historyCount[playerCount]] = entry;
                        historyCount[playerCount]++;
                    }
                }
                playerCount++;
            }
            file.close();
        }
        catch (FileNotFoundException e) {
            System.out.println("No leaderboard.txt could be found");
        }
    }

    //Save To File
    public static void SaveData(){
        try{
            PrintWriter out = new PrintWriter(saveFile);
            for (int i = 0; i < playerCount; i++) {
                out.print(names[i] + " " + wins[i] + " " + draws[i] + " " + losses[i] + " " + historyCount[i]);
                for (int j = 0; j < historyCount[i]; j++) {
                    out.print(" " + history[i][j]);
                }
                out.println();
            }
            out.close();
        }
        catch (FileNotFoundException e) {
            System.out.println("Could not save the leaderboard");
        }
    }

    //Find Player (Will add if not found)
    public static int FindPlayer(String name){
        for (int i = 0; i < playerCount; i++) {
            if (names[i].equalsIgnoreCase(name)) {
                return i;
            }
        }
        names[playerCount] = name;
        playerCount++;
        return playerCount - 1;
    }

    //Record Player Result
    public static void RecordResult(String name, String opponent, int ownScore, int oppScore) {
        int player = FindPlayer(name);
        String result;
        if (ownScore < oppScore) {
            wins[player]++;
            result = "W";
        }
        else if (ownScore > oppScore) {
            losses[player]++;
            result = "L";
        }
        else {
            draws[player]++;
            result = "D";
        }
        if (historyCount[player] == maxPlayerHistory) {
            for (int i = 0; i < maxPlayerHistory; i++) {
                history[player][i-1] = history[player][i];
            }
            historyCount[player]--;
        }
        //History for player is updated with match history and incremented
        history[player][historyCount[player]] = result + "-" + opponent + "-" + ownScore + "-" + oppScore;
        historyCount[player]++;
    }

    //Record Match
    public static void RecordMatch(String player1, String player2, int score1, int score2) {
        RecordResult(player1, player2, score1, score2);
        RecordResult(player2, player1, score2, score1);
        SaveData();
    }

    //Show Leaderboard
    public static void DisplayLeaderboard() {
        LoadData(); // Loads file
        int[] order = new int[playerCount];
        for (int i = 0; i < playerCount; i++) {
            order[i] = i;
        }
        for (int i = 0; i < playerCount; i++) {
            for (int j = i + 1; j < playerCount; j++) {
                if (wins[order[j]] > wins[order[i]]) {
                    int temp = order[i];
                    order[i] = order[j];
                    order[j] = temp;
                }
            }
        }
        System.out.println("\n--------- Leaderboard ---------");
        for (int i = 0; i < playerCount; i++) {
            int player = order[i];
            System.out.println((i + 1) + ". " + names[player] + " - W:" + wins[player] + " D:" + draws[player] + " L:" + losses[player]);
        }
    }

    //---Match / Rounds---

    //Ask How Many To Draw
    public static int DrawNumber() {
        int drawNumber = 0;
        while (true) {
            System.out.print("Enter Number of Cards to Draw: ");
            drawNumber = input.nextInt();
            if (drawNumber < 7 && drawNumber > 1) {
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
        return hand;
    }

    //Display Hand
    public static void DisplayHand(Card[] hand){
        System.out.print("You Drew: ");
        for (int i = 0; i <= hand.length - 1; i++){
            System.out.print(hand[i].toString() + " ");
        }
        System.out.println();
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
            return (firstPlayer + "won this round by " + (second - first) + " points");
        }
        else {
            return (secondPlayer + "won this round by " + (first - second) + " points");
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
        System.out.println("Your total is: " + firstTotal);
        int firstScore = Score(firstTotal,goal);
        System.out.println("It is now " + secondPlayer + "'s turn");
        secondPlayerHand = DrawHand(DrawNumber());
        DisplayHand(secondPlayerHand);
        int secondTotal = HandTotal(secondPlayerHand, goal);
        System.out.println("Your total is: " + secondTotal);
        int secondScore = Score(secondTotal,goal);
        System.out.println(RoundWin(firstScore, secondScore, firstPlayer, secondPlayer));
        return new int[] {firstScore, secondScore, GoalChanges(firstTotal, secondTotal, goal)};
    }

    //Match
    public static void Match(){
        System.out.println("You have selected to play a Match");
        System.out.print("Player one please enter your name: ");
        String player1 = input.next();
        System.out.print("Player two please enter your name: ");
        String player2 = input.next();

        int player1Total = 0;
        int player2Total = 0;
        int goal = initialTarget;
        boolean player1First = random.nextBoolean();

        for (int i = 0; i < numberOfRounds; i++) {
            System.out.println("\n--------- Round " + (i + 1) + " ---------");
            int[] result;
            if (player1First) {
                result = MatchRound(goal, player1, player2);
                player1Total += result[0];
                player2Total += result[1];
            }
            else {
                result = MatchRound(goal, player2, player1);
                player2Total += result[0];
                player1Total += result[1];
            }

            goal = result[2];
            player1First = !player1First;
            System.out.println("Current Score:");
            System.out.println(player1 + ": " + player1Total);
            System.out.println(player2 + ": " + player2Total);
        }

        System.out.println("\n--------- Match Over ---------");
        System.out.println(player1 + " scored: " + player1Total);
        System.out.println(player2 + " scored: " + player2Total);
        if (player1Total < player2Total){
            System.out.println(player1 + " Wins the match!");
        }
        else if (player1Total > player2Total){
            System.out.println(player2 + " Wins the match!");
        }
        else {
            System.out.println("The match is a draw!");
        }
        RecordMatch(player1, player2, player1Total, player2Total);
    }

    //---Menus---

    //Main Menu
    public static void MainMenu(){
        System.out.println("\n--------- Payload Pursuit ---------");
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
            try {
                choice = input.nextInt();
            }
            catch (Exception e) {
                System.out.println("Please pick a number between 1 and 7");
                input.next();
                continue;
            }
            if (choice > 0 && choice < 8) {
                break;
            }
            else {
                System.out.println("Please pick a number between 1 and 7");
            }
        }
        if (choice == 1) {
            Match();
        }
        else if (choice == 2) {
            DisplayLeaderboard();
        }
        else if (choice == 3){
            //history
        }
        else if (choice == 4){
            //Compare
        }
        else if (choice == 5) {
            //Players with x wins
        }
        else if (choice == 6){
            //Sim
        }
        else {
            System.exit(0);
        }
    }

    //Main Function
    public static void main(String[] args){
        while (true) {
            MainMenu();
        }
    }
}
