import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    static final String LINE = "=========================================";
    static final String THIN = "-----------------------------------------";
    static final String INDENT = "               ";

    static Scanner input = new Scanner(System.in);
    static LibraryTree tree;
    static LibraryGraph graph;

    public static void main(String[] args){
        tree = LibraryData.buildTree();
        graph = LibraryData.buildGraph();
        if(!graph.validateNoShelfCrossing()){
            System.out.println("The library map is invalid. Exiting.");
            System.exit(1);
        }
        System.out.println("Map check passed: no pathway crosses a shelf row.");

        boolean running = true;
        while(running){
            printMenu();
            String choice = ask("Choose: ");
            if(choice.equals("1")){
                findBook();
            }else if(choice.equals("2")){
                browseCategory();
            }else if(choice.equals("3")){
                showLayout();
            }else if(choice.equals("4")){
                running = false;
            }else{
                System.out.println("Invalid choice \"" + choice + "\". Please enter a number from 1 to 4.");
            }
        }
        System.out.println("Goodbye!");
    }

    private static void printMenu(){
        System.out.println();
        System.out.println(LINE);
        System.out.println("       CAMPUS LIBRARY BOOK FINDER");
        System.out.println("            Group 3 - ASD FP");
        System.out.println(LINE);
        System.out.println(" 1. Find a book");
        System.out.println(" 2. Browse a category (sorted shelf list)");
        System.out.println(" 3. Show library layout (tree)");
        System.out.println(" 4. Exit");
        System.out.println(THIN);
    }

    // Prints a prompt and reads one whole line. Ends the program cleanly if input runs out.
    private static String ask(String prompt){
        System.out.print(prompt);
        if(!input.hasNextLine()){
            System.out.println();
            System.out.println("Goodbye!");
            System.exit(0);
        }
        return input.nextLine().trim();
    }

    private static TreeNode askCategory(){
        while(true){
            String name = ask("Category (" + tree.listCategories() + "): ");
            TreeNode category = tree.findCategory(name);
            if(category != null){
                return category;
            }
            System.out.println("  Unknown category \"" + name + "\". Valid categories: " + tree.listCategories());
        }
    }

    private static String askTitle(){
        while(true){
            String title = ask("Book title: ");
            String key = Book.fileKey(title);
            if(key.length() > 0 && key.charAt(0) >= 'a' && key.charAt(0) <= 'z'){
                return title;
            }
            System.out.println("  Title must start with a letter (A-Z).");
        }
    }

    private static int askStart(){
        while(true){
            String name = ask("Starting location [Entrance]: ");
            if(name.length() == 0){
                name = "Entrance";
            }
            int index = graph.findNodeIndex(name);
            if(index != -1){
                return index;
            }
            System.out.println("  Unknown location \"" + name + "\". Valid locations:");
            System.out.println("  " + graph.listLocations());
        }
    }

    private static void findBook(){
        System.out.println();
        System.out.println("--- Find a book ---");
        TreeNode category = askCategory();
        String title = askTitle();
        int start = askStart();
        char letter = Book.fileKey(title).charAt(0);

        TreeNode shelf = tree.findShelf(category, letter);
        TreeNode side = tree.findSide(shelf, letter);
        if(side == null){
            System.out.println("No shelf holds the letter " + Character.toUpperCase(letter) + ".");
            return;
        }

        System.out.println();
        System.out.println(THIN);
        System.out.printf("[1] Shelf    : %s   (first letter: %c)%n", shelfLabel(category, shelf, side), Character.toUpperCase(letter));

        boolean showRoute = true;
        int index = Searcher.binarySearch(side.books, title);
        if(index == -1){
            System.out.println(INDENT + "Not on this shelf.");
            TreeNode other = Searcher.findInOtherCategories(tree, category, title);
            if(other == null){
                System.out.println(INDENT + "\"" + title + "\" is not in the catalog.");
                return;
            }
            shelf = tree.findShelf(other, letter);
            side = tree.findSide(shelf, letter);
            index = Searcher.binarySearch(side.books, title);
            System.out.println(INDENT + "Found in " + shelfLabel(other, shelf, side) + " instead.");
            String answer = ask(INDENT + "Route there? (y/n): ");
            showRoute = answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes");
        }
        System.out.println("    Title    : " + side.books.get(index).title);

        System.out.print("[2] Walk to  : " + graph.names[side.graphIndex]);
        String shared = tree.describeSharedSides(side);
        if(shared.length() > 0){
            System.out.print("  (also serves " + shared + ")");
        }
        System.out.println();
        System.out.print("    Route    : ");
        if(showRoute){
            graph.dijkstra(start);
            graph.getRoute(side.graphIndex);
        }else{
            System.out.println("skipped");
        }

        System.out.println("[3] On shelf : " + Searcher.describePosition(side.books, index));
        printCopies(Searcher.collectCopies(side.books, index));
        System.out.println(THIN);
    }

    // e.g. "Fiction > A-F > Back (D-F)"
    private static String shelfLabel(TreeNode category, TreeNode shelf, TreeNode side){
        return category.name + " > " + shelf.name + " > " + side.name + " (" + side.range() + ")";
    }

    private static void printCopies(ArrayList<Book> copies){
        int available = 0;
        for(int i = 0; i < copies.size(); i++){
            Book copy = copies.get(i);
            String label = (i == 0) ? "    Copies   : " : INDENT;
            System.out.printf("%s%-9s %s%n", label, copy.id, copy.status);
            if(copy.isAvailable()){
                available++;
            }
        }
        String noun = (copies.size() == 1) ? " copy, " : " copies, ";
        System.out.println(INDENT + copies.size() + noun + available + " available");
    }

    private static void browseCategory(){
        System.out.println();
        System.out.println("--- Browse a category ---");
        TreeNode category = askCategory();

        System.out.println();
        System.out.println("=== " + category.name + " (sorted by filing title) ===");
        for(int i = 0; i < category.children.size(); i++){
            TreeNode shelf = category.children.get(i);
            System.out.println();
            System.out.println("Shelf " + shelf.name);
            for(int j = 0; j < shelf.children.size(); j++){
                TreeNode side = shelf.children.get(j);
                System.out.printf("  %-5s %s  @ %s%n", side.name, side.range(), graph.names[side.graphIndex]);
                System.out.printf("    %-3s %-50s %-9s %s%n", "#", "Title", "ID", "Status");
                System.out.println("    " + "-".repeat(74));
                if(side.books.size() == 0){
                    System.out.println("    (no books)");
                }
                for(int k = 0; k < side.books.size(); k++){
                    Book book = side.books.get(k);
                    System.out.printf("    %-3d %-50s %-9s %s%n", k + 1, book.title, book.id, book.status);
                }
            }
        }
    }

    private static void showLayout(){
        System.out.println();
        System.out.println("--- Library layout ---");
        tree.printTree(graph.names);
    }
}
