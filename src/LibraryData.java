package src;
class LibraryData {

    // Pathway stops are the graph nodes. Aisle r-c is the stop in aisle r at shelf column c.
    // Index of Aisle r-c = 3 + (r - 1) * 4 + (c - 1)
    public static LibraryGraph buildGraph(){
        String[] names = {
            "Entrance", "Junction A", "Junction B",
            "Aisle 1-1", "Aisle 1-2", "Aisle 1-3", "Aisle 1-4",
            "Aisle 2-1", "Aisle 2-2", "Aisle 2-3", "Aisle 2-4",
            "Aisle 3-1", "Aisle 3-2", "Aisle 3-3", "Aisle 3-4",
            "Aisle 4-1", "Aisle 4-2", "Aisle 4-3", "Aisle 4-4"
        };
        // Aisle number of every node: 0 for the Entrance and the junctions
        int[] aisles = {
            0, 0, 0,
            1, 1, 1, 1,
            2, 2, 2, 2,
            3, 3, 3, 3,
            4, 4, 4, 4
        };
        LibraryGraph graph = new LibraryGraph(names, aisles);

        graph.addEdge(0, 1, 20);    // Entrance - Junction A
        graph.addEdge(0, 2, 35);    // Entrance - Junction B
        graph.addEdge(1, 2, 10);    // Junction A - Junction B
        graph.addEdge(1, 3, 15);    // Junction A - Aisle 1-1
        graph.addEdge(1, 7, 10);    // Junction A - Aisle 2-1
        graph.addEdge(2, 11, 10);   // Junction B - Aisle 3-1
        graph.addEdge(2, 15, 25);   // Junction B - Aisle 4-1

        graph.addEdge(3, 4, 5);     // Aisle 1: 1-1 - 1-2 - 1-3 - 1-4
        graph.addEdge(4, 5, 5);
        graph.addEdge(5, 6, 5);
        graph.addEdge(7, 8, 5);     // Aisle 2: 2-1 - 2-2 - 2-3 - 2-4
        graph.addEdge(8, 9, 5);
        graph.addEdge(9, 10, 5);
        graph.addEdge(11, 12, 5);   // Aisle 3: 3-1 - 3-2 - 3-3 - 3-4
        graph.addEdge(12, 13, 5);
        graph.addEdge(13, 14, 5);
        graph.addEdge(15, 16, 5);   // Aisle 4: 4-1 - 4-2 - 4-3
        graph.addEdge(16, 17, 5);
        // Aisle 4-3 - Aisle 4-4 is closed for renovation: no edge on purpose
        return graph;
    }

    public static LibraryTree buildTree(){
        LibraryTree tree = new LibraryTree();
        addCategory(tree, "Fiction", 3);
        addCategory(tree, "Science", 7);
        addCategory(tree, "Computing", 11);

        // Added in scrambled order so the sort has real work to do
        addBook(tree, "Fiction", "Frankenstein", "FIC-004", "Available");
        addBook(tree, "Fiction", "Dune", "FIC-002", "Borrowed");
        addBook(tree, "Fiction", "The Hobbit", "FIC-007", "Available");
        addBook(tree, "Fiction", "Dracula", "FIC-003", "Available");
        addBook(tree, "Fiction", "Anna Karenina", "FIC-001", "Available");
        addBook(tree, "Fiction", "Dune", "FIC-009", "Available");
        addBook(tree, "Fiction", "A Game of Thrones", "FIC-006", "Borrowed");
        addBook(tree, "Fiction", "Dune Messiah", "FIC-010", "Available");
        addBook(tree, "Fiction", "Treasure Island", "FIC-015", "Available");
        addBook(tree, "Fiction", "Moby Dick", "FIC-011", "Available");
        addBook(tree, "Fiction", "An Abundance of Katherines", "FIC-005", "Available");
        addBook(tree, "Fiction", "Pride and Prejudice", "FIC-012", "Available");
        addBook(tree, "Fiction", "Jane Eyre", "FIC-014", "Available");
        addBook(tree, "Fiction", "The Great Gatsby", "FIC-008", "Available");
        addBook(tree, "Fiction", "Wuthering Heights", "FIC-013", "Available");

        addBook(tree, "Science", "Cosmos", "SCI-002", "Available");
        addBook(tree, "Science", "A Brief History of Time", "SCI-001", "Available");
        addBook(tree, "Science", "The Selfish Gene", "SCI-006", "Borrowed");
        addBook(tree, "Science", "On the Origin of Species", "SCI-004", "Available");
        addBook(tree, "Science", "The Double Helix", "SCI-007", "Available");
        addBook(tree, "Science", "Silent Spring", "SCI-005", "Available");
        addBook(tree, "Science", "Godel Escher Bach", "SCI-003", "Available");

        addBook(tree, "Computing", "Introduction to Algorithms", "COM-004", "Available");
        addBook(tree, "Computing", "Clean Code", "COM-001", "Available");
        addBook(tree, "Computing", "Introduction to Algorithms", "COM-005", "Borrowed");
        addBook(tree, "Computing", "The Pragmatic Programmer", "COM-006", "Available");
        addBook(tree, "Computing", "Write Great Code", "COM-009", "Available");
        addBook(tree, "Computing", "Code Complete", "COM-002", "Borrowed");
        addBook(tree, "Computing", "Introduction to Algorithms", "COM-007", "Available");
        addBook(tree, "Computing", "The Art of Computer Programming", "COM-003", "Available");
        addBook(tree, "Computing", "Structure and Interpretation of Computer Programs", "COM-008", "Available");

        // Sort every shelf side once at startup
        for(int i = 0; i < tree.root.children.size(); i++){
            TreeNode category = tree.root.children.get(i);
            for(int j = 0; j < category.children.size(); j++){
                TreeNode shelf = category.children.get(j);
                for(int k = 0; k < shelf.children.size(); k++){
                    Sorter.insertionSort(shelf.children.get(k).books);
                }
            }
        }
        return tree;
    }

    // Each category gets 4 shelves. firstFront is the pathway node in front of its first shelf
    // (the aisle above the row); the aisle below the row is 4 nodes further on.
    private static void addCategory(LibraryTree tree, String name, int firstFront){
        TreeNode category = tree.addCategory(name);
        addShelf(tree, category, 'A', 'C', 'D', 'F', firstFront);
        addShelf(tree, category, 'G', 'I', 'J', 'L', firstFront + 1);
        addShelf(tree, category, 'M', 'O', 'P', 'R', firstFront + 2);
        addShelf(tree, category, 'S', 'V', 'W', 'Z', firstFront + 3);
    }

    // One shelf with its front side (faces the aisle above) and back side (faces the aisle below)
    private static void addShelf(LibraryTree tree, TreeNode category, char frontFrom, char frontTo,
                                 char backFrom, char backTo, int frontIndex){
        TreeNode shelf = tree.addShelf(category, frontFrom, backTo);
        tree.addSide(shelf, "Front", frontFrom, frontTo, frontIndex);
        tree.addSide(shelf, "Back", backFrom, backTo, frontIndex + 4);
    }

    private static void addBook(LibraryTree tree, String categoryName, String title, String id, String status){
        char letter = Book.fileKey(title).charAt(0);
        TreeNode category = tree.findCategory(categoryName);
        TreeNode side = tree.findSide(tree.findShelf(category, letter), letter);
        side.books.add(new Book(title, id, status));
    }
}
