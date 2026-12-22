package boundary;

import control.BookController;
import control.CatalogReader;
import entity.Book;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public final class LibraryUI extends JPanel {
    static final Color NAVY = new Color(21,45,72), BLUE = new Color(30,86,168),
        GREEN = new Color(0,113,89), RED = new Color(174,47,62), GRAY = new Color(77,94,112);
    final JTextField id = new JTextField(), title = new JTextField(), author = new JTextField();
    final JTable table = newTable();
    final JLabel status = new JLabel("Loading catalogue...");
    final BookController controller = new BookController();
    final JButton add = button("Add",GREEN), update = button("Update",BLUE),
        delete = button("Delete",RED), clear = button("Clear",GRAY),
        refresh = button("Refresh",NAVY);
    boolean busy;

    public static void install(JFrame frame) {
        frame.setTitle("University Library");
        frame.setContentPane(content());
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setMinimumSize(new Dimension(760,500));
        frame.setLocationRelativeTo(null);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame();
            install(frame);
            frame.setVisible(true);
        });
    }

    static JComponent content() {
        JPanel root = new JPanel(new BorderLayout());
        root.setPreferredSize(new Dimension(950,610));
        JLabel heading = new JLabel("Library Management System");
        heading.setFont(new Font("SansSerif",Font.BOLD,24));
        heading.setBackground(NAVY);
        heading.setOpaque(true);
        heading.setForeground(Color.WHITE);
        heading.setBorder(BorderFactory.createEmptyBorder(18,24,18,24));
        root.add(heading,BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif",Font.BOLD,15));
        LibraryUI manage = new LibraryUI();
        SearchBooksUI search = new SearchBooksUI();
        tabs.addTab("  Manage Books  ", manage);
        tabs.addTab("  Search Books  ", search);
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == search) search.reset();
        });
        root.add(tabs);
        return root;
    }

    LibraryUI() {
        super(new BorderLayout(0,14));
        setBorder(BorderFactory.createEmptyBorder(18,22,16,22));
        JPanel form = new JPanel(new GridLayout(1,3,15,0));
        form.add(field("Book ID",id));
        form.add(field("Book title",title));
        form.add(field("Author",author));
        JPanel actions = new JPanel(new GridLayout(1,5,10,0));
        for (JButton b : new JButton[]{add,update,delete,clear,refresh}) actions.add(b);
        JPanel top = new JPanel(new BorderLayout(0,12));
        top.add(form);
        top.add(actions,BorderLayout.SOUTH);
        add(top,BorderLayout.NORTH);
        add(new JScrollPane(table));
        add(status,BorderLayout.SOUTH);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (busy || row < 0 || e.getValueIsAdjusting()) return;
            id.setText(table.getValueAt(row,0).toString());
            title.setText(table.getValueAt(row,1).toString());
            author.setText(table.getValueAt(row,2).toString());
            enableActions();
        });
        add.addActionListener(e -> submitBook("add"));
        update.addActionListener(e -> submitBook("update"));
        delete.addActionListener(e -> submitBook("delete"));
        clear.addActionListener(e -> reset());
        refresh.addActionListener(e -> load(""));
        load("");
    }

    void enableActions() {
        boolean selected = table.getSelectedRow() >= 0;
        add.setEnabled(!busy && !selected);
        update.setEnabled(!busy && selected);
        delete.setEnabled(!busy && selected);
        clear.setEnabled(!busy);
        refresh.setEnabled(!busy);
        id.setEditable(!selected && !busy);
        table.setEnabled(!busy);
        title.setEditable(!busy);
        author.setEditable(!busy);
    }

    void reset() {
        table.clearSelection();
        id.setText(""); title.setText(""); author.setText("");
        enableActions();
        id.requestFocusInWindow();
    }

    void load(String message) {
        busy = true;
        enableActions();
        status.setText(message + "Loading catalogue...");
        runTask(CatalogReader::all, books -> {
            fill(table,books);
            busy = false;
            reset();
            status.setText(message + books.size() + " books    |    Select a row to edit or delete. Clear starts a new entry.");
        }, ex -> {
            busy = false;
            enableActions();
            status.setText(message + "Refresh failed. Check MariaDB and click Refresh.");
            showError(this,ex);
        });
    }

    void submitBook(String action) {
        String key = id.getText().trim(), name = title.getText().trim(), writer = author.getText().trim();
        boolean removing = action.equals("delete");
        if (key.isEmpty() || (!removing && (name.isEmpty() || writer.isEmpty()))) {
            JOptionPane.showMessageDialog(this,"Enter the book ID, title and author.");
            return;
        }
        if (!removing && (key.length()>20 || name.length()>150 || writer.length()>100)) {
            JOptionPane.showMessageDialog(this,"Maximum lengths: ID 20, title 150, author 100.");
            return;
        }
        if (removing && JOptionPane.showConfirmDialog(this,
                "Delete " + key + " from the catalogue?", "Confirm deletion",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        Book data = new Book(key,name,writer,true);
        busy = true;
        enableActions();
        status.setText("Saving...");
        runTask(() -> controller.manageBook(action,data), ok -> {
            if (ok) {
                String result = removing ? " deleted." : action.equals("add") ? " added." : " updated.";
                load(key + result + "    ");
            } else {
                busy = false;
                enableActions();
                status.setText(removing ? "Cannot delete: missing, unavailable or linked to a loan."
                                           : "No record changed. Check the ID and refresh.");
            }
        }, ex -> {
            busy = false;
            enableActions();
            status.setText("Save failed. Check the details.");
            showError(this,ex);
        });
    }

    static JPanel field(String label,JTextField input) {
        JPanel p = new JPanel(new BorderLayout(0,5));
        input.setFont(new Font("SansSerif",Font.PLAIN,16));
        input.setPreferredSize(new Dimension(130,36));
        p.add(new JLabel(label),BorderLayout.NORTH);
        p.add(input);
        return p;
    }
    static JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("SansSerif",Font.BOLD,14));
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(110,36));
        return b;
    }
    static JTable newTable() {
        JTable t = new JTable(new DefaultTableModel(new String[]{"Book ID","Title","Author","Availability"},0) {
            @Override public boolean isCellEditable(int row,int col) {return false;}
        });
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setRowHeight(32);
        t.setFont(new Font("SansSerif",Font.PLAIN,15));
        t.setAutoCreateRowSorter(true);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setPreferredSize(new Dimension(0,34));
        t.getColumnModel().getColumn(1).setPreferredWidth(255);
        t.getColumnModel().getColumn(2).setPreferredWidth(160);
        t.setFillsViewportHeight(true);
        return t;
    }
    static void fill(JTable t,List<Book> books) {
        DefaultTableModel m = (DefaultTableModel)t.getModel();
        m.setRowCount(0);
        for (Book b: books) m.addRow(new Object[]{b.getBookID(),b.getTitle(),b.getAuthor(),
                                                 b.isAvailable() ? "Available" : "On loan"});
    }
    static void showError(Component parent, Throwable ex) {
        String text = ex instanceof SQLException && ((SQLException)ex).getErrorCode()==1062
                ? "This book ID already exists." : ex.getMessage();
        JOptionPane.showMessageDialog(parent,text,"Library",JOptionPane.ERROR_MESSAGE);
    }
    // JDBC runs in the background so the window stays responsive.
    static <T> void runTask(Callable<T> task,Consumer<T> success,Consumer<Throwable> failure) {
        new SwingWorker<T,Void>() {
            @Override protected T doInBackground() throws Exception {return task.call();}
            @Override protected void done() {
                try {success.accept(get());}
                catch (Exception ex) {failure.accept(ex.getCause()==null ? ex : ex.getCause());}
            }
        }.execute();
    }
}
