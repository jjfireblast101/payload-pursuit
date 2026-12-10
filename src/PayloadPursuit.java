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
            System.out.println("Leaderboard was saved");
        }
        catch (FileNotFoundException e) {
            System.out.println("Could not save the leaderboard");
        }
    }

    //Search Player
    public static int SearchPlayer(String name) {
        for (int i = 0; i < playerCount; i++) {
            if (names[i].equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    //Find Player (Will add if not found)
    public static int FindPlayer(String name) {
        int player = SearchPlayer(name);
        if (player == -1) {
            names[playerCount] = name;
            playerCount++;
            player = playerCount - 1;
        }
        return player;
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
    }

    //Order Players
    public static int[] RankedOrder() {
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
        return order;
    }

    //Show Leaderboard
    public static void DisplayLeaderboard() {
        int[] order = RankedOrder();
        System.out.println("\n--------- Leaderboard ---------");
        for (int i = 0; i < playerCount; i++) {
            int player = order[i];
            System.out.println((i + 1) + ". " + names[player] + " - Total Matches:" + TotalMatches(player) + " Wins:" + wins[player] + " Draws:" + draws[player] + " Losses:" + losses[player]);
        }
    }

    //Show Player Match History
    public static void DisplayHistory(String name) {
        int player = SearchPlayer(name);
        if (player == -1) {
            System.out.println("No player found with the name " + name);
            return;
        }
        System.out.println("\n--------- " + name + "'s Match History ---------");
        System.out.println("Record- Wins:" + wins[player] + " Draws:" + draws[player] + " Losses:" + losses[player]);
        if (historyCount[player] == 0) {
            System.out.println("No matches played yet");
            return;
        }
        int matchNumber = 1;
        for (int i = historyCount[player] - 1; i >= 0; i--) {
            String[] parts = history[player][i].split("-");
            if (parts.length !=4) {
                System.out.println(matchNumber + " " + history[player][i]);
            }
            else {
                String result;
                if (parts[0].equals("W")) {
                    result = "Won against ";
                }
                else if (parts[0].equals("D")) {
                    result = "Drew with ";
                }
                else {
                    result = "Lost against ";
                }
                System.out.println(matchNumber + ". " + result + parts[1] + " (" + names[player] + ": " + parts[2] + " VS " + parts[1] + ": " + parts[3] + ")");
            }
            matchNumber++;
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
            return (firstPlayer + " won this round by " + (second - first) + " points");
        }
        else {
            return (secondPlayer + " won this round by " + (first - second) + " points");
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
    public static int[] MatchRound(int goal, String firstPlayer, String secondPlayer, boolean firstBot, boolean secondBot) {
        Card[] firstPlayerHand;
        Card[] secondPlayerHand;
        deck.shuffle();
        System.out.println("Shuffled Deck");
        System.out.println("Current Goal: " + goal);

        System.out.println(firstPlayer + " goes first");
        int firstDraw;
        if (firstBot) {
            firstDraw = BotDrawNumber(0);
        }
        else {
            firstDraw = DrawNumber();
        }
        firstPlayerHand = DrawHand(firstDraw);
        DisplayHand(firstPlayerHand);
        int firstTotal = HandTotal(firstPlayerHand, goal);
        System.out.println("Your total is: " + firstTotal);
        int firstScore = Score(firstTotal,goal);

        System.out.println("It is now " + secondPlayer + "'s turn");
        int secondDraw;
        if (secondBot) {
            secondDraw = BotDrawNumber(firstDraw);
        }
        else {
            secondDraw = DrawNumber();
        }
        secondPlayerHand = DrawHand(secondDraw);
        DisplayHand(secondPlayerHand);
        int secondTotal = HandTotal(secondPlayerHand, goal);
        System.out.println("Your total is: " + secondTotal);
        int secondScore = Score(secondTotal,goal);

        System.out.println(RoundWin(firstScore, secondScore, firstPlayer, secondPlayer));
        return new int[] {firstScore, secondScore, GoalChanges(firstTotal, secondTotal, goal)};
    }

    //Match
    public static void Match(String player1, String player2, boolean player1Bot, boolean player2Bot) {
        int player1Total = 0;
        int player2Total = 0;
        int goal = initialTarget;
        boolean player1First = random.nextBoolean();

        for (int i = 0; i < numberOfRounds; i++) {
            System.out.println("\n--------- Round " + (i + 1) + " ---------");
            int[] result;
            if (player1First) {
                result = MatchRound(goal, player1, player2, player1Bot, player2Bot);
                player1Total += result[0];
                player2Total += result[1];
            }
            else {
                result = MatchRound(goal, player2, player1, player2Bot, player1Bot);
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
        if (!player1Bot && !player2Bot) {
            RecordMatch(player1, player2, player1Total, player2Total);
        }
    }

    //---Bots---
    //Generate Bot Name (1 - 10)
    public static String BotName(String nameToAvoid) {
        String name = nameToAvoid;
        while (name.equalsIgnoreCase(nameToAvoid)) {
            name = String.format("BotPlayer%02d", 1 + random.nextInt(10));
        }
        return name;
    }

    //Bot Draw
    public static int BotDrawNumber(int oppDraw) {
        if (oppDraw == 0) {
            return 2 + random.nextInt(5);
        }
        else {
            return oppDraw + simOffset;
        }
    }

    //---Player Comparison---//
    //Win Percentage
    public static double WinPercent(int winCount, int matchCount) {
        if (matchCount == 0) {
            return 0.0;
        }
        else {
            return winCount * 100.0 / matchCount;
        }
    }

    //Get Player Total Matches
    public static int TotalMatches(int player) {
        return wins[player] + draws[player] + losses[player];
    }

    //Compare Two Players
    public static void ComparePlayers(String name1, String name2) {
        int player1 = SearchPlayer(name1);
        int player2 = SearchPlayer(name2);
        if (player1 == -1) {
            System.out.println("No player found with the name " + name1);
            return;
        }
        if (player2 == -1) {
            System.out.println("No player found with the name " + name1);
            return;
        }
        if (player1 == player2) {
            System.out.println("Please choose two different players");
            return;
        }
        int totalMatches1 = TotalMatches(player1);
        int totalMatches2 = TotalMatches(player2);
        double percent1 = WinPercent(wins[player1], totalMatches1);
        double percent2 = WinPercent(wins[player2], totalMatches2);
        System.out.println("\n--------- Comparison ---------");
        System.out.printf("%-16s %-12s %-12s%n", "Players", name1, name2);
        System.out.printf("%-16s %-12s %-12s%n", "Matches played", totalMatches1, totalMatches2);
        System.out.printf("%-16s %-12d %-12d%n", "Total Wins", wins[player1], wins[player2]);
        System.out.printf("%-16s %-12d %-12d%n", "Total Draws", draws[player1], draws[player2]);
        System.out.printf("%-16s %-12d %-12d%n", "Total Losses", losses[player1], losses[player2]);
        System.out.printf("%-16s %-12s %-12s%n", "Win Percentage", String.format("%.1f%%", percent1), String.format("%.1f%%", percent2));
    }

    //---More Than X Amount of Wins
    //Players With Atleast X Wins
    public static void DisplayPlayersWithXWins(int minWins) {
        int[] order = RankedOrder();
        int shown = 0;
        System.out.println("\n--------- Players With " + minWins + " Or More Wins ---------");
        for (int i = 0; i < playerCount; i++) {
            int player = order[i];
            if (wins[player] >= minWins) {
                shown++;
                System.out.println((shown) + ". " + names[player] + " - Total Matches:" + TotalMatches(player) + " Wins:" + wins[player] + " Draws:" + draws[player] + " Losses:" + losses[player]);
            }
        }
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

    //History Menu
    public static void HistoryMenu() {
        System.out.print("\nEnter player name: ");
        String name = input.next();
        DisplayHistory(name);
    }

    //Compare Menu
    public static void CompareMenu() {
        System.out.print("\nEnter first player name: ");
        String first = input.next();
        System.out.print("\nEnter second player name: ");
        String second = input.next();
        ComparePlayers(first, second);
    }

    //X Amount Of Wins Menu
    public static void XAmountWinsMenu() {
        int minWins = 0;
        while (true) {
            System.out.print("\nEnter number of wins: ");
            try {
                minWins = input.nextInt();
            } catch (Exception e) {
                System.out.println("Please pick a number bigger than 0");
                input.next();
                continue;
            }
            if (minWins > 0) {
                break;
            }
        }
        DisplayPlayersWithXWins(minWins);
    }

    //Normal Player Match
    public static void PlayerMatch() {
        System.out.println("\n--------- Player VS Player ---------");
        System.out.print("Player one please enter your name: ");
        String player1 = input.next();
        System.out.print("\nPlayer two please enter your name: ");
        String player2 = input.next();
        System.out.println("\n--------- Match Between " + player1 + " & " + player2 + "---------");
        Match(player1, player2, false, false);
    }

    //Player VS Bot Match
    public static void PlayerVsBot() {
        System.out.println("\n--------- Player Vs Bot ---------");
        System.out.print("Please enter your name: ");
        String player = input.next();
        String bot = BotName(player);
        System.out.println("\n--------- Match Between " + player + " & " + bot + "---------");
        Match(player, bot, false, true);
    }

    //Simulated Bot Vs Bot
    public static void Simulation() {
        System.out.println("\n--------- Simulation ---------");
        int matches;
        while (true) {
            System.out.print("Enter amount of games you want simulated: ");
            try {
                matches = input.nextInt();
            } catch (Exception e) {
                System.out.println("Please pick a whole number");
                input.next();
                continue;
            }
            if (matches > 0) {
                break;
            }
        }
        for (int i = 0; i < matches; i++) {
            String bot1 = BotName("");
            String bot2 = BotName(bot1);
            System.out.println("\n--------- Simulated Match " + (i + 1) + " Between " + bot1 + " & " + bot2 + "---------");
            Match(bot1, bot2, true, true);
        }
    }

    //Match Selection
    public static void SelectMatch() {
        System.out.println("\n--------- Match Selection ---------");
        System.out.println("1. Player VS Player");
        System.out.println("2. Player VS Bot");
        System.out.println("3. Back");
        int choice = 0;
        while (true) {
            System.out.print("Please input selection: ");
            try {
                choice = input.nextInt();
            }
            catch (Exception e) {
                System.out.println("Please pick a number from 1 - 3");
                input.next();
                continue;
            }
            if (choice > 0 && choice < 4) {
                break;
            }
            else {
                System.out.println("Please pick a number from 1 - 3");
            }
        }
        if (choice == 1) {
            PlayerMatch();
        }
        if (choice == 2) {
            PlayerVsBot();
        }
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
            SelectMatch();
        }
        else if (choice == 2) {
            DisplayLeaderboard();
        }
        else if (choice == 3){
            HistoryMenu();
        }
        else if (choice == 4){
            CompareMenu();
        }
        else if (choice == 5) {
            XAmountWinsMenu();
        }
        else if (choice == 6){
            Simulation();
        }
        else {
            SaveData();
            System.exit(0);
        }
    }

    //Main Function
    public static void main(String[] args){
        LoadData();
        while (true) {
            MainMenu();
        }
    }
}
