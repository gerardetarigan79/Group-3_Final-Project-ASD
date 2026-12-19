package src;
import java.util.ArrayList;

class Sorter {

    // Insertion sort by file key, ties broken by inventory ID. O(n^2), O(n) if already sorted
    public static void insertionSort(ArrayList<Book> books){
        if(books == null || books.size() < 2){
            return;
        }
        for(int i = 1; i < books.size(); i++){
            Book current = books.get(i);
            int j = i - 1;
            while(j >= 0 && comesBefore(current, books.get(j))){
                books.set(j + 1, books.get(j));
                j--;
            }
            books.set(j + 1, current);
        }
    }

    // True if book a should be placed before book b on the shelf
    private static boolean comesBefore(Book a, Book b){
        int byKey = a.getFileKey().compareTo(b.getFileKey());
        if(byKey != 0){
            return byKey < 0;
        }
        return a.id.compareTo(b.id) < 0;
    }
}
