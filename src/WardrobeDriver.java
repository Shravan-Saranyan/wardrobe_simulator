import java.util.Scanner;

/**
 * Console driver for manually testing the wardrobe simulator.
 */
public class WardrobeDriver {

    /**
     * Shows a menu and runs the chosen action until the user quits.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        Wardrobe wardrobe = new Wardrobe();
        Avatar avatar = new Avatar();

        while (true) {
            System.out.println();
            System.out.println("1 Add  2 View  3 Scroll forward  4 Scroll back");
            System.out.println("5 Wear by name  6 Wear by type  7 Wear first");
            System.out.println("8 Undo  9 Redo  0 Quit");
            System.out.print("Choice: ");
            String choice = input.nextLine().trim();

            if (choice.equals("0")) {
                break;
            } else if (choice.equals("1")) {
                System.out.print("Name: ");
                String name = input.nextLine();
                System.out.print("Color: ");
                String color = input.nextLine();
                System.out.print("Size (number): ");
                int size = Integer.parseInt(input.nextLine().trim());
                System.out.print("Type: ");
                String type = input.nextLine();
                wardrobe.add(new Clothing(name, color, size, type));
            } else if (choice.equals("8")) {
                avatar.undo();
            } else if (choice.equals("9")) {
                avatar.redo();
            } else if (wardrobe.isEmpty()) {
                // every option below needs at least one item
                System.out.println("The wardrobe is empty.");
            } else if (choice.equals("2")) {
                wardrobe.view();
            } else if (choice.equals("3")) {
                wardrobe.scrollForward();
                System.out.println("Position: " + wardrobe.currentPosition);
            } else if (choice.equals("4")) {
                wardrobe.scrollBack();
                System.out.println("Position: " + wardrobe.currentPosition);
            } else if (choice.equals("5")) {
                System.out.print("Name: ");
                wear(avatar, wardrobe.pickSpecific(input.nextLine()));
            } else if (choice.equals("6")) {
                System.out.print("Type: ");
                wear(avatar, wardrobe.pickFirstOf(input.nextLine()));
            } else if (choice.equals("7")) {
                wear(avatar, wardrobe.pickFirst());
            } else {
                System.out.println("Unknown choice.");
            }
        }
    }

    /**
     * Dresses the avatar in an item, or reports that none was found.
     *
     * @param avatar   the avatar to dress
     * @param clothing the item to wear, or null if nothing was found
     */
    private static void wear(Avatar avatar, Clothing clothing) {
        if (clothing == null) {
            System.out.println("Not found.");
        } else {
            avatar.dress(clothing);
            System.out.println("Wearing: " + clothing);
        }


    }


}