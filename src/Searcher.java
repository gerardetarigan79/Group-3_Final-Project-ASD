package src;
import java.util.ArrayList;

class Searcher {

    // Recursive binary search on a sorted shelf side by file key. Returns an index or -1. O(log n)
    public static int binarySearch(ArrayList<Book> books, String title){
        if(books == null || books.size() == 0){
            return -1;
        }
        String key = Book.fileKey(title);
        return binarySearchHelper(books, key, 0, books.size() - 1);
    }

    private static int binarySearchHelper(ArrayList<Book> books, String key, int low, int high){
        if(low > high){
            return -1;
        }
        int mid = (low + high) / 2;
        int compare = books.get(mid).getFileKey().compareTo(key);
        if(compare == 0){
            return mid;
        }else if(compare > 0){
            return binarySearchHelper(books, key, low, mid - 1);
        }else{
            return binarySearchHelper(books, key, mid + 1, high);
        }
    }

    // Collects every copy of the title found at index. Copies sit side by side. O(copies)
    public static ArrayList<Book> collectCopies(ArrayList<Book> books, int index){
        ArrayList<Book> copies = new ArrayList<Book>();
        int first = firstCopy(books, index);
        int last = lastCopy(books, index);
        for(int i = first; i <= last; i++){
            copies.add(books.get(i));
        }
        return copies;
    }

    // Describes where the title sits, naming the nearest different titles. O(copies)
    public static String describePosition(ArrayList<Book> books, int index){
        int first = firstCopy(books, index);
        int last = lastCopy(books, index);
        String text = "position " + (first + 1) + " of " + books.size() + ", ";

        boolean hasBefore = first > 0;
        boolean hasAfter = last < books.size() - 1;
        if(hasBefore && hasAfter){
            text += "between \"" + books.get(first - 1).title + "\" and \"" + books.get(last + 1).title + "\"";
        }else if(hasAfter){
            text += "at the start of the shelf, before \"" + books.get(last + 1).title + "\"";
        }else if(hasBefore){
            text += "at the end of the shelf, after \"" + books.get(first - 1).title + "\"";
        }else{
            text += "the only title on this shelf";
        }
        return text;
    }

    // Checks the matching shelf side of every other category. O(categories * (shelves + log n))
    public static TreeNode findInOtherCategories(LibraryTree tree, TreeNode skipCategory, String title){
        char letter = Book.fileKey(title).charAt(0);
        for(int i = 0; i < tree.root.children.size(); i++){
            TreeNode category = tree.root.children.get(i);
            if(category == skipCategory){
                continue;
            }
            TreeNode side = tree.findSide(tree.findShelf(category, letter), letter);
            if(side != null && binarySearch(side.books, title) != -1){
                return category;
            }
        }
        return null;
    }

    private static int firstCopy(ArrayList<Book> books, int index){
        String key = books.get(index).getFileKey();
        int first = index;
        while(first > 0 && books.get(first - 1).getFileKey().equals(key)){
            first--;
        }
        return first;
    }

    private static int lastCopy(ArrayList<Book> books, int index){
        String key = books.get(index).getFileKey();
        int last = index;
        while(last < books.size() - 1 && books.get(last + 1).getFileKey().equals(key)){
            last++;
        }
        return last;
    }
}
