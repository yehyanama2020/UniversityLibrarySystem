package control;

import entity.Book;
import java.sql.*;
import java.util.*;

public final class CatalogReader {
    private CatalogReader() {}

    // Loading the full catalogue is separate from user-entered searches.
    public static List<Book> all() throws SQLException {
        List<Book> rows = new ArrayList<>();
        String sql = "SELECT bookID, title, author, available FROM books ORDER BY bookID";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement(sql);
             ResultSet rs = p.executeQuery()) {
            while (rs.next()) {
                rows.add(new Book(rs.getString(1), rs.getString(2),
                                  rs.getString(3), rs.getBoolean(4)));
            }
        }
        return rows;
    }
}
