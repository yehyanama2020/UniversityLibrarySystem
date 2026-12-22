package boundary;

import control.BookController;
import java.awt.*;
import javax.swing.*;
import static boundary.LibraryUI.*;

public final class SearchBooksUI extends JPanel {
    final JTextField query = new JTextField();
    final JButton search = button("Search",BLUE);
    final JTable results = newTable();
    final JLabel status = new JLabel("Enter a title or author.");
    final BookController controller = new BookController();
    int version;

    public SearchBooksUI() {
        super(new BorderLayout(0,14));
        setBorder(BorderFactory.createEmptyBorder(18,22,16,22));
        JPanel top = new JPanel(new BorderLayout(10,0));
        top.add(field("Book title or author",query));
        JPanel actions = new JPanel(new BorderLayout());
        actions.add(search,BorderLayout.SOUTH);
        top.add(actions,BorderLayout.EAST);
        add(top,BorderLayout.NORTH);
        add(new JScrollPane(results));
        add(status,BorderLayout.SOUTH);
        search.addActionListener(e -> submitSearch());
        query.addActionListener(e -> submitSearch());
    }
    void reset() {
        version++;
        search.setEnabled(true);
        fill(results,java.util.Collections.emptyList());
        status.setText("Enter a title or author and press Enter.");
    }
    void submitSearch() {
        if (!search.isEnabled()) return;
        String key = query.getText().trim();
        reset();
        if (key.isEmpty()) {
            status.setText("Please enter a book title or author name.");
            return;
        }
        int request = version;
        search.setEnabled(false);
        status.setText("Searching...");
        runTask(() -> controller.searchBooks(key), books -> {
            if (request != version) return;
            fill(results,books);
            status.setText(books.isEmpty() ? "No books found." : books.size()+" results for "+key);
            search.setEnabled(true);
        }, ex -> {
            if (request != version) return;
            search.setEnabled(true);
            status.setText("Search failed.");
            showError(this,ex);
        });
    }
}
