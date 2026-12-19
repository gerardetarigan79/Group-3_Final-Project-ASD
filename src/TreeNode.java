package src;
import java.util.ArrayList;

class TreeNode {
    String name;        // "Library", a category, a shelf ("A-F") or a side ("Front" / "Back")
    ArrayList<TreeNode> children;

    // Letter range, used by shelf and side nodes
    char from;
    char to;

    // Only used by side nodes (the leaves of the tree)
    ArrayList<Book> books;
    int graphIndex;     // pathway node the side faces

    // Library or category node
    TreeNode(String nodeName){
        name = nodeName;
        children = new ArrayList<TreeNode>();
        books = null;
        graphIndex = -1;
    }

    // Shelf node, e.g. "A-F". Holds no books, only its two sides
    TreeNode(char fromLetter, char toLetter){
        name = fromLetter + "-" + toLetter;
        children = new ArrayList<TreeNode>();
        books = null;
        from = fromLetter;
        to = toLetter;
        graphIndex = -1;
    }

    // Side node, e.g. "Front" A-C, reached from one pathway node
    TreeNode(String sideName, char fromLetter, char toLetter, int index){
        name = sideName;
        children = new ArrayList<TreeNode>();
        books = new ArrayList<Book>();
        from = fromLetter;
        to = toLetter;
        graphIndex = index;
    }

    public boolean isSide(){
        return books != null;
    }

    public String range(){
        return from + "-" + to;
    }

    public boolean containsLetter(char letter){
        char upper = Character.toUpperCase(letter);
        return upper >= from && upper <= to;
    }
}
