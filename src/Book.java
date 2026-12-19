package src;
class Book {
    String title;
    String id;
    String status;

    Book(String bookTitle, String bookId, String bookStatus){
        title = bookTitle;
        id = bookId;
        status = bookStatus;
    }

    public String getFileKey(){
        return fileKey(title);
    }

    public boolean isAvailable(){
        return status.equals("Available");
    }

    // Filing key: lower case, leading "the ", "an " or "a " removed. O(length of title)
    public static String fileKey(String text){
        if(text == null){
            return "";
        }
        String key = text.trim().toLowerCase();
        if(key.startsWith("the ")){
            return key.substring(4).trim();
        }else if(key.startsWith("an ")){
            return key.substring(3).trim();
        }else if(key.startsWith("a ")){
            return key.substring(2).trim();
        }
        return key;
    }
}
