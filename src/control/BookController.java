package control;

import entity.Book;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookController {

    // Search books by title or author
    public List<Book> searchBooks(String query)
            throws SQLException {

        List<Book> books = new ArrayList<>();

        // Validate search input
        if (query == null || query.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Please enter a book title or author name."
            );
        }

        // SQL search query
        String sql = "SELECT * FROM books "
                + "WHERE title LIKE ? OR author LIKE ?";

        try (Connection connection
                = DatabaseConnection.getConnection(); PreparedStatement statement
                = connection.prepareStatement(sql)) {

            // Set search parameters
            statement.setString(1, "%" + query.trim() + "%");
            statement.setString(2, "%" + query.trim() + "%");

            // Execute the query
            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    Book book = new Book(
                            result.getString("bookID"),
                            result.getString("title"),
                            result.getString("author"),
                            result.getBoolean("available")
                    );

                    books.add(book);
                }
            }
        }

        return books;
    }

    // Add a new book to the database
    public boolean addBook(Book book) throws SQLException {

        // Validate book information
        if (book.getBookID().trim().isEmpty()
                || book.getTitle().trim().isEmpty()
                || book.getAuthor().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "Please fill in all required fields."
            );
        }

        // SQL insert statement
        String sql = "INSERT INTO books "
                + "(bookID, title, author, available) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection connection
                = DatabaseConnection.getConnection(); PreparedStatement statement
                = connection.prepareStatement(sql)) {

            // Set book information
            statement.setString(1, book.getBookID().trim());
            statement.setString(2, book.getTitle().trim());
            statement.setString(3, book.getAuthor().trim());
            statement.setBoolean(4, book.isAvailable());

            // Execute insertion
            return statement.executeUpdate() > 0;
        }
    }
    
    
    
    // Update an existing book
public boolean updateBook(Book book) throws SQLException {

    // Validate book information
    if (book.getBookID().trim().isEmpty()
            || book.getTitle().trim().isEmpty()
            || book.getAuthor().trim().isEmpty()) {

        throw new IllegalArgumentException(
            "Please fill in all required fields."
        );
    }

    // SQL update statement
    String sql = "UPDATE books SET title = ?, "
               + "author = ? WHERE bookID = ?";

    try (Connection connection =
                DatabaseConnection.getConnection();

         PreparedStatement statement =
                connection.prepareStatement(sql)) {

        // Set updated book information
        statement.setString(1, book.getTitle().trim());
        statement.setString(2, book.getAuthor().trim());
        statement.setString(3, book.getBookID().trim());

        // Execute update
        return statement.executeUpdate() > 0;
    }
}


// Delete an existing book
public boolean deleteBook(String bookID) throws SQLException {

    // Validate book ID
    if (bookID == null || bookID.trim().isEmpty()) {

        throw new IllegalArgumentException(
            "Please enter a book ID."
        );
    }

    // Delete books without borrowing records
    String sql = "DELETE FROM books "
               + "WHERE bookID = ? "
               + "AND available = TRUE "
               + "AND NOT EXISTS ("
               + "SELECT 1 FROM loans "
               + "WHERE loans.bookID = books.bookID)";

    try (Connection connection =
                DatabaseConnection.getConnection();

         PreparedStatement statement =
                connection.prepareStatement(sql)) {

        // Set book ID
        statement.setString(1, bookID.trim());

        // Execute deletion
        return statement.executeUpdate() > 0;
    }
}

// Manage book operations
public boolean manageBook(String action, Book data)
        throws SQLException {

    // Validate operation
    if (action == null || data == null) {
        throw new IllegalArgumentException(
            "Invalid operation or book data."
        );
    }

    switch (action.toLowerCase(java.util.Locale.ROOT)) {

        case "add":
            return addBook(data);

        case "update":
            return updateBook(data);

        case "delete":
            return deleteBook(data.getBookID());

        default:
            throw new IllegalArgumentException(
                "Invalid book operation."
            );
    }
}
}
