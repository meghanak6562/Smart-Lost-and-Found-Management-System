import java.util.Scanner;

public class Main {
    private static final Scanner input=new Scanner(System.in);
    private static final LostAndFoundService service=new LostAndFoundService();

    public static void main(String[] args){
        System.out.println("==============================================");
        System.out.println("     SMART LOST AND FOUND MANAGEMENT SYSTEM");
        boolean running=true;
        while(running){
            System.out.println("\n1. Report lost item");
            System.out.println("2. Report found item");
            System.out.println("3. View lost items");
            System.out.println("4. View found items");
            System.out.println("5. Search items");
            System.out.println("6. Find possible matches");
            System.out.println("7. Claim found item");
            System.out.println("8. Exit");
            int choice=readInt("Enter your choice: ");
            switch(choice){
                case 1 -> reportLost();
                case 2 -> reportFound();
                case 3 -> service.displayLostItems();
                case 4 -> service.displayFoundItems();
                case 5 -> service.searchItems(readText("Search keyword: "));
                case 6 -> service.findPossibleMatches();
                case 7 -> service.claimFoundItem(readInt("Found item ID: "));
                case 8 -> {running=false;System.out.println("Thank you. Goodbye!");}
                default -> System.out.println("Choose a number from 1 to 8.");
            }
        }
        input.close();
    }
    private static void reportLost(){
        System.out.println("--- REPORT LOST ITEM ---");
        service.reportLostItem(readText("Item name: "),readText("Description: "),readText("Lost location: "));
    }
    private static void reportFound(){
        System.out.println("--- REPORT FOUND ITEM ---");
        service.reportFoundItem(readText("Item name: "),readText("Description: "),readText("Found location: "));
    }
    private static String readText(String prompt){
        while(true){System.out.print(prompt);String s=input.nextLine().trim();
            if(!s.isEmpty())return s;System.out.println("This field cannot be empty.");}
    }
    private static int readInt(String prompt){
        while(true){System.out.print(prompt);
            try{return Integer.parseInt(input.nextLine().trim());}
            catch(NumberFormatException e){System.out.println("Enter a valid whole number.");}}
    }
}
