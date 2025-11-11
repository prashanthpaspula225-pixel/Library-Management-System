
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

// Simple Library Management System (single-file)
// Features:
// - Add / Edit / Delete books
// - Search by title or author
// - Persist to local file (books.dat)

class Book implements Serializable {
    private static final long serialVersionUID = 1L;
    int id;
    String title;
    String author;
    int year;

    Book(int id, String title, String author, int year) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year = year;
    }
}

public class LibraryManagement extends JFrame {
    private DefaultTableModel model;
    private JTable table;
    private JTextField tfId, tfTitle, tfAuthor, tfYear, tfSearch;
    private JButton btnAdd, btnEdit, btnDelete, btnSearch, btnClear, btnSave;
    private java.util.List<Book> books = new ArrayList<>();
    private final String DATA_FILE = "books.dat";

    public LibraryManagement() {
        super("Simple Library Management");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);
        initComponents();
        loadData();
        refreshTable();
    }

    private void initComponents() {
        // Top panel - form
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        tfId = new JTextField();
        tfTitle = new JTextField();
        tfAuthor = new JTextField();
        tfYear = new JTextField();

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.2; form.add(tfId, gbc);
        gbc.gridx = 2; form.add(new JLabel("Title:"), gbc);
        gbc.gridx = 3; gbc.weightx = 0.8; form.add(tfTitle, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; form.add(new JLabel("Author:"), gbc);
        gbc.gridx = 1; form.add(tfAuthor, gbc);
        gbc.gridx = 2; form.add(new JLabel("Year:"), gbc);
        gbc.gridx = 3; form.add(tfYear, gbc);

        btnAdd = new JButton("Add");
        btnEdit = new JButton("Edit");
        btnDelete = new JButton("Delete");
        btnSave = new JButton("Save Now");

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnPanel.add(btnAdd);
        btnPanel.add(btnEdit);
        btnPanel.add(btnDelete);
        btnPanel.add(btnSave);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4; form.add(btnPanel, gbc);

        // Center - table
        model = new DefaultTableModel(new Object[]{"ID", "Title", "Author", "Year"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Bottom - search
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tfSearch = new JTextField(30);
        btnSearch = new JButton("Search");
        btnClear = new JButton("Clear Search");
        searchPanel.add(new JLabel("Search (title/author):"));
        searchPanel.add(tfSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnClear);

        // Layout
        Container cp = getContentPane();
        cp.setLayout(new BorderLayout(8, 8));
        cp.add(form, BorderLayout.NORTH);
        cp.add(new JScrollPane(table), BorderLayout.CENTER);
        cp.add(searchPanel, BorderLayout.SOUTH);

        // Actions
        btnAdd.addActionListener(e -> addBook());
        btnEdit.addActionListener(e -> editSelectedBook());
        btnDelete.addActionListener(e -> deleteSelectedBook());
        btnSearch.addActionListener(e -> searchBooks());
        btnClear.addActionListener(e -> { tfSearch.setText(""); refreshTable(); });
        btnSave.addActionListener(e -> saveData());

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    loadSelectedIntoForm();
                }
            }
        });
    }

    private void addBook() {
        try {
            int id = Integer.parseInt(tfId.getText().trim());
            String title = tfTitle.getText().trim();
            String author = tfAuthor.getText().trim();
            int year = Integer.parseInt(tfYear.getText().trim());
            if (title.isEmpty() || author.isEmpty()) throw new IllegalArgumentException("Title/Author required");

            for (Book b : books) if (b.id == id) { JOptionPane.showMessageDialog(this, "ID already exists"); return; }

            books.add(new Book(id, title, author, year));
            refreshTable();
            clearForm();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID and Year must be numbers");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void editSelectedBook() {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a book to edit"); return; }
        try {
            int id = Integer.parseInt(tfId.getText().trim());
            String title = tfTitle.getText().trim();
            String author = tfAuthor.getText().trim();
            int year = Integer.parseInt(tfYear.getText().trim());
            if (title.isEmpty() || author.isEmpty()) throw new IllegalArgumentException("Title/Author required");

            int originalId = (int) model.getValueAt(row, 0);
            // ensure id uniqueness except for original row
            for (Book b : books) if (b.id == id && b.id != originalId) { JOptionPane.showMessageDialog(this, "ID already exists"); return; }

            for (Book b : books) {
                if (b.id == originalId) {
                    b.id = id; b.title = title; b.author = author; b.year = year; break;
                }
            }
            refreshTable();
            clearForm();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID and Year must be numbers");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void deleteSelectedBook() {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a book to delete"); return; }
        int id = (int) model.getValueAt(row, 0);
        books.removeIf(b -> b.id == id);
        refreshTable();
    }

    private void loadSelectedIntoForm() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        tfId.setText(String.valueOf(model.getValueAt(row, 0)));
        tfTitle.setText(String.valueOf(model.getValueAt(row, 1)));
        tfAuthor.setText(String.valueOf(model.getValueAt(row, 2)));
        tfYear.setText(String.valueOf(model.getValueAt(row, 3)));
    }

    private void clearForm() {
        tfId.setText(""); tfTitle.setText(""); tfAuthor.setText(""); tfYear.setText("");
    }

    private void searchBooks() {
        String q = tfSearch.getText().trim().toLowerCase();
        if (q.isEmpty()) { refreshTable(); return; }
        model.setRowCount(0);
        for (Book b : books) {
            if (b.title.toLowerCase().contains(q) || b.author.toLowerCase().contains(q)) {
                model.addRow(new Object[]{b.id, b.title, b.author, b.year});
            }
        }
    }

    private void refreshTable() {
        model.setRowCount(0);
        for (Book b : books) model.addRow(new Object[]{b.id, b.title, b.author, b.year});
    }

    // Persistence: simple serialization to a file
    private void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(books);
            JOptionPane.showMessageDialog(this, "Saved to " + DATA_FILE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to save: " + e.getMessage());
        }
    }

    private void loadData() {
        File f = new File(DATA_FILE);
        if (!f.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            Object obj = ois.readObject();
            if (obj instanceof ArrayList) {
                books = (ArrayList<Book>) obj;
            }
        } catch (IOException | ClassNotFoundException e) {
            // ignore or show message
            System.err.println("Could not load data: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LibraryManagement app = new LibraryManagement();
            app.setVisible(true);
        });
    }
}
