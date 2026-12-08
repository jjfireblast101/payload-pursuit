import java.util.Scanner;

public class PayloadPursuit {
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
    }

    //Select Menu Option
    public static int MenuOption() {
        Scanner input = new Scanner(System.in);
        int choice = 0;
        while (true) {
            System.out.print("Please input selection: ");
            choice = input.nextInt();
            if (choice > 0 & choice <8) {
                break;
            }
            else{
                System.out.println("Please pick a number between 1 and 7");
            }
        }
        return choice;
    }

    //Menu Logic
    public static void MenuLogic(int choice){

    }


    //Main Function
    public static void main(String[] args) {
        int menuChoice = 0;
        MainMenu();
        menuChoice = MenuOption();

    }
}
