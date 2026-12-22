package entity;

public class BookUnitTest {

    // Check the expected result
    private static void check(boolean condition, String testName) {

        if (!condition) {
            throw new AssertionError("FAIL: " + testName);
        }

        System.out.println("PASS: " + testName);
    }

    public static void main(String[] args) {

        // Create a test book
        Book book = new Book(
            "B003",
            "Effective Java",
            "Joshua Bloch",
            true
        );

        // Test book information
        check("B003".equals(book.getBookID()), "Book ID");

        check("Effective Java".equals(book.getTitle()), "Title");

        check("Joshua Bloch".equals(book.getAuthor()), "Author");

        // Test initial availability
        check(book.isAvailable(), "Initially available");

        // Test borrowing
        book.markBorrowed();

        check(!book.isAvailable(), "Unavailable after borrowing");

        // Test returning
        book.markAvailable();

        check(book.isAvailable(), "Available after return");
    }
}