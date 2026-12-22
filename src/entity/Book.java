package entity;

public class Book {

    // Book attributes
    private String bookID;
    private String title;
    private String author;
    private boolean available;

    // Constructor
    public Book(String bookID, String title,
                String author, boolean available) {

        this.bookID = bookID;
        this.title = title;
        this.author = author;
        this.available = available;
    }

    // Getter methods
    public String getBookID() {
        return bookID;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    // Check book availability
    public boolean isAvailable() {
        return available;
    }

    // Mark the book as borrowed
    public void markBorrowed() {
        available = false;
    }

    // Mark the book as available
    public void markAvailable() {
        available = true;
    }
}