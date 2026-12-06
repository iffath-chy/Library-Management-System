
package com.mycompany.projectfinal;

/**
 *
 * @author iffath
 */


import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.swing.table.JTableHeader;

public class LibraryManagementGUI extends JFrame {
    // Purple theme colors
    private final Color PRIMARY_PURPLE = new Color(147, 112, 219);
    private final Color DARK_PURPLE = new Color(75, 0, 130);
    private final Color LIGHT_PURPLE = new Color(216, 191, 216);
    private final Color ACCENT_PURPLE = new Color(138, 43, 226);
    private final Color WHITE_BG = new Color(255, 255, 255);
    private final Color BLACK_TEXT = new Color(0, 0, 0);
    
    // Data lists
    private ArrayList<Book> books;
    private ArrayList<Member> members;
    private ArrayList<Borrowing> borrowings;
    
    // Tables
    private JTable booksTable;
    private JTable membersTable;
    private JTable borrowingsTable;
    
    // Tabbed pane
    private JTabbedPane tabbedPane;
    
    // Dashboard
    private JPanel dashboardPanel;
    
    // Search / filter controls
    private JTextField bookSearchField;
    private JComboBox<Object> bookGenreFilter;
    private JCheckBox bookAvailableOnly;
    private JTextField memberSearchField;
    private JComboBox<String> borrowingStatusFilter;
    
    // Status bar and unsaved-changes tracking
    private JLabel statusBar;
    private boolean unsavedChanges = false;
    
    private static final String ALL_GENRES = "All Genres";
    private static final int DEFAULT_LOAN_DAYS = 14;
    
    public LibraryManagementGUI() {
        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1280, 760);
        setLocationRelativeTo(null);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });
        
        // Load data
        loadAllData();
        
        // Main panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(PRIMARY_PURPLE);
        
        // Tabbed pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(DARK_PURPLE);
        tabbedPane.setForeground(Color.WHITE);
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 14));
        
        // Create tabs
        tabbedPane.addTab("Dashboard", createDashboardPanel());
        tabbedPane.addTab("Books", createBooksPanel());
        tabbedPane.addTab("Members", createMembersPanel());
        tabbedPane.addTab("Borrowings", createBorrowingsPanel());
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 0) refreshDashboard();
        });
        
        // Menu bar
        JMenuBar menuBar = createMenuBar();
        setJMenuBar(menuBar);
        
        // Status bar
        statusBar = new JLabel(" ");
        statusBar.setOpaque(true);
        statusBar.setBackground(DARK_PURPLE);
        statusBar.setForeground(Color.WHITE);
        statusBar.setFont(new Font("Arial", Font.PLAIN, 12));
        statusBar.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        updateStatusBar();
        
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        mainPanel.add(statusBar, BorderLayout.SOUTH);
        add(mainPanel);
    }
    
    // Services are cheap wrappers around the live lists, so they are created on demand
    // (the lists are replaced when data is reloaded from disk).
    private BorrowingService borrowingService() {
        return new BorrowingService(books, members, borrowings);
    }
    
    private BookSearchService searchService() {
        return new BookSearchService(books);
    }
    
    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(DARK_PURPLE);
        
        JMenu fileMenu = new JMenu("File");
        fileMenu.setForeground(Color.WHITE);
        fileMenu.setFont(new Font("Arial", Font.BOLD, 12));
        
        JMenuItem saveItem = new JMenuItem("Save Data");
        JMenuItem loadItem = new JMenuItem("Load Data");
        JMenuItem exitItem = new JMenuItem("Exit");
        
        JMenu exportMenu = new JMenu("Export to CSV");
        JMenuItem exportBooks = new JMenuItem("Books...");
        JMenuItem exportMembers = new JMenuItem("Members...");
        JMenuItem exportBorrowings = new JMenuItem("Borrowings...");
        JMenuItem exportOverdue = new JMenuItem("Overdue Report...");
        
        // Style menu items
        styleMenuItem(saveItem);
        styleMenuItem(loadItem);
        styleMenuItem(exitItem);
        styleMenuItem(exportMenu);
        styleMenuItem(exportBooks);
        styleMenuItem(exportMembers);
        styleMenuItem(exportBorrowings);
        styleMenuItem(exportOverdue);
        
        saveItem.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_S, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        saveItem.addActionListener(e -> saveAllData());
        loadItem.addActionListener(e -> {
            if (unsavedChanges) {
                int confirm = JOptionPane.showConfirmDialog(this,
                    "Loading will discard your unsaved changes. Continue?",
                    "Unsaved Changes", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) return;
            }
            loadAllData();
            unsavedChanges = false;
            refreshAllTables();
            JOptionPane.showMessageDialog(this, "Data loaded successfully!");
        });
        exitItem.addActionListener(e -> exitApplication());
        
        exportBooks.addActionListener(e -> exportCsv("books.csv", ReportExporter.booksCsv(books)));
        exportMembers.addActionListener(e -> exportCsv("members.csv", ReportExporter.membersCsv(members)));
        exportBorrowings.addActionListener(e -> exportCsv("borrowings.csv",
                ReportExporter.borrowingsCsv(borrowings, new Date())));
        exportOverdue.addActionListener(e -> exportCsv("overdue-report.csv",
                ReportExporter.overdueReportCsv(books, members, borrowings, new Date())));
        
        exportMenu.add(exportBooks);
        exportMenu.add(exportMembers);
        exportMenu.add(exportBorrowings);
        exportMenu.addSeparator();
        exportMenu.add(exportOverdue);
        
        fileMenu.add(saveItem);
        fileMenu.add(loadItem);
        fileMenu.addSeparator();
        fileMenu.add(exportMenu);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        menuBar.add(fileMenu);
        return menuBar;
    }
    
    private void styleMenuItem(JMenuItem menuItem) {
        menuItem.setBackground(LIGHT_PURPLE);
        menuItem.setForeground(BLACK_TEXT);
        menuItem.setFont(new Font("Arial", Font.PLAIN, 12));
    }
    
    private void loadAllData() {
        books = (ArrayList<Book>) FileManager.loadBooks();
        members = (ArrayList<Member>) FileManager.loadMembers();
        borrowings = (ArrayList<Borrowing>) FileManager.loadBorrowings();
        
        if (books == null) books = new ArrayList<>();
        if (members == null) members = new ArrayList<>();
        if (borrowings == null) borrowings = new ArrayList<>();
        
        // Loans that became overdue while the app was closed
        borrowingService().refreshOverdueStatuses(new Date());
        
        System.out.println("Loaded " + books.size() + " books, " + 
                          members.size() + " members, " + 
                          borrowings.size() + " borrowings");
    }
    
    private void saveAllData() {
        persistData();
        JOptionPane.showMessageDialog(this, "Data saved successfully!");
    }
    
    private void persistData() {
        FileManager.saveBooks(books);
        FileManager.saveMembers(members);
        FileManager.saveBorrowings(borrowings);
        unsavedChanges = false;
        updateStatusBar();
    }
    
    /** Asks about unsaved changes, then closes the application. */
    private void exitApplication() {
        if (unsavedChanges) {
            int choice = JOptionPane.showOptionDialog(this,
                "You have unsaved changes. Save before exiting?",
                "Unsaved Changes",
                JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE, null,
                new String[]{"Save and Exit", "Exit Without Saving", "Cancel"}, "Save and Exit");
            if (choice == 0) {
                persistData();
            } else if (choice != 1) {
                return; // cancelled or dialog closed
            }
        }
        dispose();
        System.exit(0);
    }
    
    private void exportCsv(String suggestedName, String csv) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(suggestedName));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        java.io.File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new java.io.File(file.getParentFile(), file.getName() + ".csv");
        }
        if (file.exists() && JOptionPane.showConfirmDialog(this,
                file.getName() + " already exists. Overwrite?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            ReportExporter.write(file, csv);
            JOptionPane.showMessageDialog(this, "Exported to " + file.getAbsolutePath());
        } catch (java.io.IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not write file: " + ex.getMessage(),
                    "Export Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /** Call after any change to books, members or borrowings. */
    private void onDataChanged() {
        unsavedChanges = true;
        refreshAllTables();
    }
    
    private void updateStatusBar() {
        if (statusBar == null) return;
        LibraryStatistics stats = new LibraryStatistics(books, members, borrowings, new Date());
        statusBar.setText(stats.totalTitles() + " titles  |  " + stats.totalMembers() + " members  |  "
                + stats.activeLoans() + " books on loan  |  " + stats.overdueLoans() + " overdue"
                + (unsavedChanges ? "      ● Unsaved changes (Ctrl+S to save)" : "      Saved"));
    }
    
    // ------------------------------------------------------------------ dashboard
    
    private JPanel createDashboardPanel() {
        dashboardPanel = new JPanel(new BorderLayout(10, 10));
        dashboardPanel.setBackground(LIGHT_PURPLE);
        dashboardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        refreshDashboard();
        return dashboardPanel;
    }
    
    private void refreshDashboard() {
        if (dashboardPanel == null) return;
        dashboardPanel.removeAll();
        Date now = new Date();
        borrowingService().refreshOverdueStatuses(now);
        LibraryStatistics stats = new LibraryStatistics(books, members, borrowings, now);
        
        // --- summary cards
        JPanel cards = new JPanel(new GridLayout(2, 4, 10, 10));
        cards.setBackground(LIGHT_PURPLE);
        cards.add(createStatCard("Book Titles", String.valueOf(stats.totalTitles()), DARK_PURPLE));
        cards.add(createStatCard("Copies Available",
                stats.availableCopies() + " / " + stats.totalCopies(), DARK_PURPLE));
        cards.add(createStatCard("Copies On Loan",
                String.format("%.0f%%", stats.utilisationPercent()), DARK_PURPLE));
        cards.add(createStatCard("Members", String.valueOf(stats.totalMembers()), DARK_PURPLE));
        cards.add(createStatCard("Active Loans", String.valueOf(stats.activeLoans()), DARK_PURPLE));
        cards.add(createStatCard("Due in 3 Days", String.valueOf(stats.dueSoon(3)), new Color(180, 100, 0)));
        cards.add(createStatCard("Overdue", String.valueOf(stats.overdueLoans()),
                stats.overdueLoans() > 0 ? new Color(190, 30, 45) : DARK_PURPLE));
        cards.add(createStatCard("Outstanding Fines", String.format("%.2f", stats.outstandingFines()),
                stats.outstandingFines() > 0 ? new Color(190, 30, 45) : DARK_PURPLE));
        cards.setPreferredSize(new Dimension(0, 210));
        
        // --- lower area: top books | books per genre | overdue loans
        JPanel lower = new JPanel(new GridLayout(1, 3, 10, 10));
        lower.setBackground(LIGHT_PURPLE);
        
        // most borrowed books
        DefaultTableModel topModel = readOnlyModel(new String[]{"Title", "Times Borrowed"});
        for (Map.Entry<Book, Integer> e : stats.mostBorrowedBooks(8)) {
            topModel.addRow(new Object[]{e.getKey().getTitle(), e.getValue()});
        }
        lower.add(createDashboardSection("Most Borrowed Books", createSmallTable(topModel,
                "No borrowing history yet")));
        
        // titles per genre
        lower.add(createDashboardSection("Titles by Genre", createGenreChart(stats.titlesByGenre())));
        
        // overdue loans
        DefaultTableModel overdueModel = readOnlyModel(new String[]{"Member", "Book", "Due", "Fine"});
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        FineCalculator fc = new FineCalculator();
        for (Borrowing b : stats.overdueList()) {
            overdueModel.addRow(new Object[]{
                memberName(b.getMemberId()), bookTitle(b.getBookIsbn()),
                sdf.format(b.getDueDate()), String.format("%.2f", fc.calculateFine(b, now))});
        }
        lower.add(createDashboardSection("Overdue Loans", createSmallTable(overdueModel,
                "Nothing is overdue ✓")));
        
        dashboardPanel.add(cards, BorderLayout.NORTH);
        dashboardPanel.add(lower, BorderLayout.CENTER);
        dashboardPanel.revalidate();
        dashboardPanel.repaint();
        updateStatusBar();
    }
    
    private JPanel createStatCard(String title, String value, Color valueColor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(WHITE_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_PURPLE, 2),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 13));
        titleLabel.setForeground(new Color(90, 90, 90));
        JLabel valueLabel = new JLabel(value, SwingConstants.LEFT);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 32));
        valueLabel.setForeground(valueColor);
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }
    
    private JPanel createDashboardSection(String title, JComponent content) {
        JPanel section = new JPanel(new BorderLayout(0, 6));
        section.setBackground(LIGHT_PURPLE);
        JLabel label = new JLabel(title);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(DARK_PURPLE);
        section.add(label, BorderLayout.NORTH);
        section.add(content, BorderLayout.CENTER);
        return section;
    }
    
    private DefaultTableModel readOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
    
    private JComponent createSmallTable(DefaultTableModel model, String emptyMessage) {
        if (model.getRowCount() == 0) {
            JLabel empty = new JLabel(emptyMessage, SwingConstants.CENTER);
            empty.setOpaque(true);
            empty.setBackground(WHITE_BG);
            empty.setForeground(new Color(110, 110, 110));
            empty.setFont(new Font("Arial", Font.ITALIC, 13));
            empty.setBorder(BorderFactory.createLineBorder(DARK_PURPLE, 1));
            return empty;
        }
        JTable table = new JTable(model);
        configureTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(DARK_PURPLE, 1));
        scroll.getViewport().setBackground(WHITE_BG);
        return scroll;
    }
    
    /** Simple horizontal bar chart of titles per genre. */
    private JComponent createGenreChart(Map<Book.BookGenre, Integer> data) {
        JPanel chart = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                int max = 1;
                for (int v : data.values()) max = Math.max(max, v);
                int rows = data.size();
                int labelW = 100, pad = 12, rowH = Math.max(22, (getHeight() - 2 * pad) / Math.max(1, rows));
                int y = pad;
                g2.setFont(new Font("Arial", Font.PLAIN, 12));
                FontMetrics fm = g2.getFontMetrics();
                for (Map.Entry<Book.BookGenre, Integer> e : data.entrySet()) {
                    String name = e.getKey().name().replace('_', ' ');
                    name = name.charAt(0) + name.substring(1).toLowerCase();
                    g2.setColor(BLACK_TEXT);
                    g2.drawString(name, pad, y + (rowH + fm.getAscent()) / 2 - 4);
                    int maxBar = getWidth() - labelW - 2 * pad - 30;
                    int barW = e.getValue() == 0 ? 0 : Math.max(4, (int) ((double) e.getValue() / max * maxBar));
                    g2.setColor(ACCENT_PURPLE);
                    g2.fillRoundRect(pad + labelW, y + 4, barW, rowH - 10, 6, 6);
                    g2.setColor(BLACK_TEXT);
                    g2.drawString(String.valueOf(e.getValue()), pad + labelW + barW + 6,
                            y + (rowH + fm.getAscent()) / 2 - 4);
                    y += rowH;
                }
                g2.dispose();
            }
        };
        chart.setBackground(WHITE_BG);
        chart.setBorder(BorderFactory.createLineBorder(DARK_PURPLE, 1));
        return chart;
    }
    
    private String memberName(String memberId) {
        for (Member m : members) if (m.getMemberId().equals(memberId)) return m.getName();
        return memberId;
    }
    
    private String bookTitle(String isbn) {
        for (Book b : books) if (b.getIsbn().equals(isbn)) return b.getTitle();
        return isbn;
    }
    
    // ------------------------------------------------------------------ date helpers
    
    /** A due date is valid through the end of that day. */
    private Date endOfDay(Date d) {
        Calendar c = Calendar.getInstance();
        c.setTime(d);
        c.set(Calendar.HOUR_OF_DAY, 23);
        c.set(Calendar.MINUTE, 59);
        c.set(Calendar.SECOND, 59);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }
    
    // ------------------------------------------------------------------ panels
    
    private JPanel createBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(LIGHT_PURPLE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(LIGHT_PURPLE);
        
        JButton addButton = createStyledButton("Add Book", ACCENT_PURPLE);
        JButton editButton = createStyledButton("Edit Book", ACCENT_PURPLE);
        JButton deleteButton = createStyledButton("Delete Book", ACCENT_PURPLE);
        JButton refreshButton = createStyledButton("Refresh", ACCENT_PURPLE);
        JButton exportButton = createStyledButton("Export CSV", ACCENT_PURPLE);
        
        addButton.addActionListener(e -> showBookForm(null));
        editButton.addActionListener(e -> editSelectedBook());
        deleteButton.addActionListener(e -> deleteSelectedBook());
        refreshButton.addActionListener(e -> refreshBooksTable());
        exportButton.addActionListener(e -> exportCsv("books.csv", ReportExporter.booksCsv(books)));
        
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(exportButton);
        
        // Search bar: live filter by ISBN / title / author, genre and availability
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setBackground(LIGHT_PURPLE);
        bookSearchField = createStyledTextField(24);
        bookSearchField.setToolTipText("Search by ISBN, title or author");
        bookSearchField.getDocument().addDocumentListener(new FilterListener(this::refreshBooksTable));
        
        Object[] genreItems = new Object[Book.BookGenre.values().length + 1];
        genreItems[0] = ALL_GENRES;
        System.arraycopy(Book.BookGenre.values(), 0, genreItems, 1, Book.BookGenre.values().length);
        bookGenreFilter = createStyledComboBox(genreItems);
        bookGenreFilter.addActionListener(e -> refreshBooksTable());
        
        bookAvailableOnly = new JCheckBox("Available only");
        bookAvailableOnly.setOpaque(false);
        bookAvailableOnly.setFont(new Font("Arial", Font.BOLD, 12));
        bookAvailableOnly.addActionListener(e -> refreshBooksTable());
        
        JButton clearButton = createStyledButton("Clear Filters", Color.GRAY);
        clearButton.addActionListener(e -> {
            bookSearchField.setText("");
            bookGenreFilter.setSelectedIndex(0);
            bookAvailableOnly.setSelected(false);
        });
        
        searchPanel.add(createStyledLabel("Search:"));
        searchPanel.add(bookSearchField);
        searchPanel.add(createStyledLabel("Genre:"));
        searchPanel.add(bookGenreFilter);
        searchPanel.add(bookAvailableOnly);
        searchPanel.add(clearButton);
        
        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(LIGHT_PURPLE);
        north.add(buttonPanel, BorderLayout.NORTH);
        north.add(searchPanel, BorderLayout.SOUTH);
        
        // Table
        booksTable = new JTable();
        configureTable(booksTable);
        refreshBooksTable();
        
        JScrollPane scrollPane = new JScrollPane(booksTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(DARK_PURPLE, 1));
        scrollPane.getViewport().setBackground(WHITE_BG);
        
        panel.add(north, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createMembersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(LIGHT_PURPLE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(LIGHT_PURPLE);
        
        JButton addButton = createStyledButton("Add Member", ACCENT_PURPLE);
        JButton editButton = createStyledButton("Edit Member", ACCENT_PURPLE);
        JButton deleteButton = createStyledButton("Delete Member", ACCENT_PURPLE);
        JButton historyButton = createStyledButton("View History", ACCENT_PURPLE);
        JButton refreshButton = createStyledButton("Refresh", ACCENT_PURPLE);
        JButton exportButton = createStyledButton("Export CSV", ACCENT_PURPLE);
        
        addButton.addActionListener(e -> showMemberForm(null));
        editButton.addActionListener(e -> editSelectedMember());
        deleteButton.addActionListener(e -> deleteSelectedMember());
        historyButton.addActionListener(e -> showMemberHistory());
        refreshButton.addActionListener(e -> refreshMembersTable());
        exportButton.addActionListener(e -> exportCsv("members.csv", ReportExporter.membersCsv(members)));
        
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(historyButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(exportButton);
        
        // Search bar
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchPanel.setBackground(LIGHT_PURPLE);
        memberSearchField = createStyledTextField(24);
        memberSearchField.setToolTipText("Search by member ID, name or email");
        memberSearchField.getDocument().addDocumentListener(new FilterListener(this::refreshMembersTable));
        searchPanel.add(createStyledLabel("Search:"));
        searchPanel.add(memberSearchField);
        
        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(LIGHT_PURPLE);
        north.add(buttonPanel, BorderLayout.NORTH);
        north.add(searchPanel, BorderLayout.SOUTH);
        
        // Table
        membersTable = new JTable();
        configureTable(membersTable);
        refreshMembersTable();
        
        JScrollPane scrollPane = new JScrollPane(membersTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(DARK_PURPLE, 1));
        scrollPane.getViewport().setBackground(WHITE_BG);
        
        panel.add(north, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createBorrowingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(LIGHT_PURPLE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(LIGHT_PURPLE);
        
        JButton addButton = createStyledButton("Add Borrowing", ACCENT_PURPLE);
        JButton returnButton = createStyledButton("Return Book", ACCENT_PURPLE);
        JButton renewButton = createStyledButton("Renew", ACCENT_PURPLE);
        JButton payFineButton = createStyledButton("Pay Fine", ACCENT_PURPLE);
        JButton deleteButton = createStyledButton("Delete", ACCENT_PURPLE);
        JButton refreshButton = createStyledButton("Refresh", ACCENT_PURPLE);
        JButton exportButton = createStyledButton("Export CSV", ACCENT_PURPLE);
        
        addButton.addActionListener(e -> showBorrowingForm());
        returnButton.addActionListener(e -> returnSelectedBook());
        renewButton.addActionListener(e -> renewSelectedBorrowing());
        payFineButton.addActionListener(e -> payFineForSelectedBorrowing());
        deleteButton.addActionListener(e -> deleteSelectedBorrowing());
        refreshButton.addActionListener(e -> refreshBorrowingsTable());
        exportButton.addActionListener(e -> exportCsv("borrowings.csv",
                ReportExporter.borrowingsCsv(borrowings, new Date())));
        
        buttonPanel.add(addButton);
        buttonPanel.add(returnButton);
        buttonPanel.add(renewButton);
        buttonPanel.add(payFineButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        buttonPanel.add(exportButton);
        
        // Status filter
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBackground(LIGHT_PURPLE);
        borrowingStatusFilter = createStyledComboBox(new String[]{"All", "Active", "Overdue", "Returned", "Unpaid Fines"});
        borrowingStatusFilter.addActionListener(e -> refreshBorrowingsTable());
        JLabel legend = new JLabel("Overdue loans are highlighted in red. Fine: " 
                + String.format("%.2f", FineCalculator.getRatePerDay()) + " per day late. Max "
                + Borrowing.MAX_RENEWALS + " renewals per loan.");
        legend.setFont(new Font("Arial", Font.ITALIC, 12));
        legend.setForeground(DARK_PURPLE);
        filterPanel.add(createStyledLabel("Show:"));
        filterPanel.add(borrowingStatusFilter);
        filterPanel.add(legend);
        
        JPanel north = new JPanel(new BorderLayout());
        north.setBackground(LIGHT_PURPLE);
        north.add(buttonPanel, BorderLayout.NORTH);
        north.add(filterPanel, BorderLayout.SOUTH);
        
        // Table
        borrowingsTable = new JTable();
        configureTable(borrowingsTable);
        refreshBorrowingsTable();
        
        JScrollPane scrollPane = new JScrollPane(borrowingsTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(DARK_PURPLE, 1));
        scrollPane.getViewport().setBackground(WHITE_BG);
        
        panel.add(north, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        
        return panel;
    }
    
    /** Runs a callback whenever a text field's content changes. */
    private static class FilterListener implements javax.swing.event.DocumentListener {
        private final Runnable action;
        FilterListener(Runnable action) { this.action = action; }
        @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { action.run(); }
        @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { action.run(); }
        @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { action.run(); }
    }
    
    private String nextMemberId() {
        java.util.List<String> ids = new ArrayList<>();
        for (Member m : members) ids.add(m.getMemberId());
        return IdGenerator.next("MEM", ids, 1001);
    }
    
    private void configureTable(JTable table) {
        table.setBackground(WHITE_BG);
        table.setForeground(BLACK_TEXT);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setGridColor(new Color(200, 200, 200));
        table.setRowHeight(25);
        table.setShowGrid(true);
        
        // Custom cell renderer to ensure black text
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, 
                        isSelected, hasFocus, row, column);
                c.setForeground(BLACK_TEXT);
                c.setBackground(isSelected ? new Color(230, 230, 255) : WHITE_BG);
                if (table == borrowingsTable && !isSelected && table.getColumnCount() > 6
                        && "OVERDUE".equals(String.valueOf(table.getValueAt(row, 6)))) {
                    c.setBackground(new Color(255, 226, 226));
                    c.setForeground(new Color(150, 20, 30));
                }
                setHorizontalAlignment(SwingConstants.LEFT);
                setFont(new Font("Arial", Font.PLAIN, 12));
                return c;
            }
        });
        
        // Set header
        JTableHeader header = table.getTableHeader();
        header.setBackground(DARK_PURPLE);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Arial", Font.BOLD, 12));
        header.setReorderingAllowed(false);
    }
    
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setPreferredSize(new Dimension(120, 35));
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DARK_PURPLE, 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
        
        return button;
    }
    
    // Helper method to create date spinner
    private JSpinner createDateSpinner() {
        SpinnerDateModel model = new SpinnerDateModel();
        JSpinner spinner = new JSpinner(model);
        
        // Set the date format
        JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "yyyy-MM-dd");
        spinner.setEditor(editor);
        
        // Set styling
        spinner.setBackground(WHITE_BG);
        spinner.setForeground(BLACK_TEXT);
        spinner.setFont(new Font("Arial", Font.PLAIN, 12));
        spinner.setBorder(BorderFactory.createLineBorder(DARK_PURPLE, 1));
        
        // Style the editor text field
        JFormattedTextField tf = ((JSpinner.DefaultEditor) spinner.getEditor()).getTextField();
        tf.setBackground(WHITE_BG);
        tf.setForeground(BLACK_TEXT);
        tf.setFont(new Font("Arial", Font.PLAIN, 12));
        
        return spinner;
    }
    
    // Helper method to create styled text field
    private JTextField createStyledTextField(int columns) {
        JTextField textField = new JTextField(columns);
        textField.setBackground(WHITE_BG);
        textField.setForeground(BLACK_TEXT);
        textField.setFont(new Font("Arial", Font.PLAIN, 12));
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(DARK_PURPLE, 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        return textField;
    }
    
    // Helper method to create styled combo box
    private <T> JComboBox<T> createStyledComboBox(T[] items) {
        JComboBox<T> comboBox = new JComboBox<>(items);
        comboBox.setBackground(WHITE_BG);
        comboBox.setForeground(BLACK_TEXT);
        comboBox.setFont(new Font("Arial", Font.PLAIN, 12));
        comboBox.setBorder(BorderFactory.createLineBorder(DARK_PURPLE, 1));
        
        // Style the editor component
        Component editor = comboBox.getEditor().getEditorComponent();
        if (editor instanceof JTextField) {
            ((JTextField) editor).setBackground(WHITE_BG);
            ((JTextField) editor).setForeground(BLACK_TEXT);
        }
        
        return comboBox;
    }
    
    // Helper method to create styled label
    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(BLACK_TEXT);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        return label;
    }
    
    // Refresh table methods
    private void refreshBooksTable() {
        if (booksTable == null) return;
        String[] columns = {"ISBN", "Title", "Author", "Genre", "Publication Date", "Total Copies", "Available"};
        DefaultTableModel model = readOnlyModel(columns);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        Object genreSelection = bookGenreFilter == null ? null : bookGenreFilter.getSelectedItem();
        Book.BookGenre genre = genreSelection instanceof Book.BookGenre ? (Book.BookGenre) genreSelection : null;
        java.util.List<Book> visible = searchService().filter(
                bookSearchField == null ? "" : bookSearchField.getText(),
                genre,
                bookAvailableOnly != null && bookAvailableOnly.isSelected());
        
        for (Book book : visible) {
            Object[] row = {
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getGenre(),
                sdf.format(book.getPublicationDate()),
                book.getTotalCopies(),
                book.getAvailableCopies()
            };
            model.addRow(row);
        }
        
        booksTable.setModel(model);
        configureTable(booksTable);
    }
    
    private void refreshMembersTable() {
        if (membersTable == null) return;
        String[] columns = {"Member ID", "Name", "Email", "Phone", "Type", "Registration Date", "Books Borrowed"};
        DefaultTableModel model = readOnlyModel(columns);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String keyword = memberSearchField == null ? "" : memberSearchField.getText().trim().toLowerCase();
        
        for (Member member : members) {
            if (!keyword.isEmpty()
                    && !String.valueOf(member.getMemberId()).toLowerCase().contains(keyword)
                    && !String.valueOf(member.getName()).toLowerCase().contains(keyword)
                    && !String.valueOf(member.getEmail()).toLowerCase().contains(keyword)) {
                continue;
            }
            Object[] row = {
                member.getMemberId(),
                member.getName(),
                member.getEmail(),
                member.getPhone(),
                member.getMemberType(),
                sdf.format(member.getRegistrationDate()),
                member.getBorrowedBooksCount()
            };
            model.addRow(row);
        }
        
        membersTable.setModel(model);
        configureTable(membersTable);
    }
    
    private void refreshBorrowingsTable() {
        if (borrowingsTable == null) return;
        String[] columns = {"Borrow ID", "Book ISBN", "Member ID", "Borrow Date", "Due Date",
                            "Return Date", "Status", "Renewals", "Fine"};
        DefaultTableModel model = readOnlyModel(columns);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date now = new Date();
        borrowingService().refreshOverdueStatuses(now);
        FineCalculator fc = new FineCalculator();
        String filter = borrowingStatusFilter == null ? "All" : (String) borrowingStatusFilter.getSelectedItem();
        
        for (Borrowing borrowing : borrowings) {
            double fine = fc.currentFine(borrowing, now);
            boolean show;
            switch (filter) {
                case "Active":   show = borrowing.getStatus() == Borrowing.BorrowingStatus.ACTIVE; break;
                case "Overdue":  show = borrowing.getStatus() == Borrowing.BorrowingStatus.OVERDUE; break;
                case "Returned": show = borrowing.getStatus() == Borrowing.BorrowingStatus.RETURNED; break;
                case "Unpaid Fines": show = fine > 0 && !borrowing.isFinePaid(); break;
                default:         show = true;
            }
            if (!show) continue;
            
            String fineText = fine <= 0 ? "-" : String.format("%.2f", fine)
                    + (borrowing.getStatus() == Borrowing.BorrowingStatus.RETURNED
                        ? (borrowing.isFinePaid() ? " (paid)" : " (unpaid)") : " (accruing)");
            Object[] row = {
                borrowing.getBorrowingId(),
                borrowing.getBookIsbn(),
                borrowing.getMemberId(),
                sdf.format(borrowing.getBorrowDate()),
                sdf.format(borrowing.getDueDate()),
                borrowing.getReturnDate() != null ? sdf.format(borrowing.getReturnDate()) : "Not Returned",
                borrowing.getStatus(),
                borrowing.getRenewalCount(),
                fineText
            };
            model.addRow(row);
        }
        
        borrowingsTable.setModel(model);
        configureTable(borrowingsTable);
    }
    
    private void refreshAllTables() {
        refreshBooksTable();
        refreshMembersTable();
        refreshBorrowingsTable();
        refreshDashboard();
        updateStatusBar();
    }
    
    // Book CRUD operations
    private void showBookForm(Book book) {
        JDialog dialog = new JDialog(this, book == null ? "Add Book" : "Edit Book", true);
        dialog.setSize(500, 550);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(LIGHT_PURPLE);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(LIGHT_PURPLE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // ISBN
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createStyledLabel("ISBN:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        JTextField isbnField = createStyledTextField(20);
        if (book != null) isbnField.setText(book.getIsbn());
        panel.add(isbnField, gbc);
        
        // Title
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createStyledLabel("Title:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        JTextField titleField = createStyledTextField(20);
        if (book != null) titleField.setText(book.getTitle());
        panel.add(titleField, gbc);
        
        // Author
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createStyledLabel("Author:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        JTextField authorField = createStyledTextField(20);
        if (book != null) authorField.setText(book.getAuthor());
        panel.add(authorField, gbc);
        
        // Genre
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(createStyledLabel("Genre:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 3;
        JComboBox<Book.BookGenre> genreCombo = createStyledComboBox(Book.BookGenre.values());
        if (book != null) genreCombo.setSelectedItem(book.getGenre());
        panel.add(genreCombo, gbc);
        
        // Publication Date
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(createStyledLabel("Publication Date:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 4;
        JSpinner pubDateSpinner = createDateSpinner();
        if (book != null && book.getPublicationDate() != null) {
            pubDateSpinner.setValue(book.getPublicationDate());
        } else {
            pubDateSpinner.setValue(new Date());
        }
        panel.add(pubDateSpinner, gbc);
        
        // Total Copies
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(createStyledLabel("Total Copies:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 5;
        JTextField copiesField = createStyledTextField(20);
        if (book != null) copiesField.setText(String.valueOf(book.getTotalCopies()));
        else copiesField.setText("1");
        panel.add(copiesField, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(LIGHT_PURPLE);
        
        JButton saveButton = createStyledButton("Save", ACCENT_PURPLE);
        saveButton.setPreferredSize(new Dimension(100, 35));
        
        JButton cancelButton = createStyledButton("Cancel", Color.GRAY);
        cancelButton.setPreferredSize(new Dimension(100, 35));
        
        saveButton.addActionListener(e -> {
            try {
                String isbn = isbnField.getText().trim();
                String title = titleField.getText().trim();
                String author = authorField.getText().trim();
                Book.BookGenre genre = (Book.BookGenre) genreCombo.getSelectedItem();
                Date pubDate = (Date) pubDateSpinner.getValue();
                int totalCopies = Integer.parseInt(copiesField.getText().trim());
                
                if (isbn.isEmpty() || title.isEmpty() || author.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please fill all required fields!");
                    return;
                }
                
                if (totalCopies <= 0) {
                    JOptionPane.showMessageDialog(dialog, "Total copies must be greater than 0!");
                    return;
                }
                
                if (book == null) {
                    // Check for duplicate ISBN
                    for (Book b : books) {
                        if (b.getIsbn().equals(isbn)) {
                            JOptionPane.showMessageDialog(dialog, "A book with this ISBN already exists!");
                            return;
                        }
                    }
                    
                    // Add new book
                    Book newBook = new Book(isbn, title, author, genre, pubDate, totalCopies);
                    books.add(newBook);
                    JOptionPane.showMessageDialog(this, "Book added successfully!");
                } else {
                    // Total copies can't drop below the copies currently on loan
                    if (totalCopies < book.getBorrowedCopies()) {
                        JOptionPane.showMessageDialog(dialog, book.getBorrowedCopies()
                            + " copies are currently on loan, so the total can't be lower than that!");
                        return;
                    }
                    // Changing the ISBN must not clash with another book; loan records follow the new ISBN
                    if (!isbn.equals(book.getIsbn())) {
                        for (Book b : books) {
                            if (b != book && b.getIsbn().equals(isbn)) {
                                JOptionPane.showMessageDialog(dialog, "A book with this ISBN already exists!");
                                return;
                            }
                        }
                        for (Borrowing br : borrowings) {
                            if (br.getBookIsbn().equals(book.getIsbn())) br.setBookIsbn(isbn);
                        }
                    }
                    // Update existing book
                    book.setIsbn(isbn);
                    book.setTitle(title);
                    book.setAuthor(author);
                    book.setGenre(genre);
                    book.setPublicationDate(pubDate);
                    book.setTotalCopies(totalCopies);
                    JOptionPane.showMessageDialog(this, "Book updated successfully!");
                }
                
                onDataChanged();
                dialog.dispose();
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid number for copies!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void editSelectedBook() {
        int selectedRow = booksTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book to edit!");
            return;
        }
        
        String isbn = (String) booksTable.getValueAt(selectedRow, 0);
        Book bookToEdit = null;
        
        for (Book book : books) {
            if (book.getIsbn().equals(isbn)) {
                bookToEdit = book;
                break;
            }
        }
        
        if (bookToEdit != null) {
            showBookForm(bookToEdit);
        }
    }
    
    private void deleteSelectedBook() {
        int selectedRow = booksTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book to delete!");
            return;
        }
        
        String isbn = (String) booksTable.getValueAt(selectedRow, 0);
        
        if (borrowingService().bookHasOpenLoans(isbn)) {
            JOptionPane.showMessageDialog(this, "Cannot delete a book that is currently on loan!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this book?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            Book bookToDelete = null;
            for (Book book : books) {
                if (book.getIsbn().equals(isbn)) {
                    bookToDelete = book;
                    break;
                }
            }
            
            if (bookToDelete != null) {
                books.remove(bookToDelete);
                onDataChanged();
                JOptionPane.showMessageDialog(this, "Book deleted successfully!");
            }
        }
    }
    
    // Member CRUD operations
    private void showMemberForm(Member member) {
        JDialog dialog = new JDialog(this, member == null ? "Add Member" : "Edit Member", true);
        dialog.setSize(500, 500);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(LIGHT_PURPLE);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(LIGHT_PURPLE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Member ID
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createStyledLabel("Member ID:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        JTextField memberIdField = createStyledTextField(20);
        if (member != null) memberIdField.setText(member.getMemberId());
        else memberIdField.setText(nextMemberId());
        panel.add(memberIdField, gbc);
        
        // Name
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createStyledLabel("Name:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        JTextField nameField = createStyledTextField(20);
        if (member != null) nameField.setText(member.getName());
        panel.add(nameField, gbc);
        
        // Email
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createStyledLabel("Email:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        JTextField emailField = createStyledTextField(20);
        if (member != null) emailField.setText(member.getEmail());
        panel.add(emailField, gbc);
        
        // Phone
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(createStyledLabel("Phone:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 3;
        JTextField phoneField = createStyledTextField(20);
        if (member != null) phoneField.setText(member.getPhone());
        panel.add(phoneField, gbc);
        
        // Member Type
        gbc.gridx = 0; gbc.gridy = 4;
        panel.add(createStyledLabel("Member Type:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 4;
        JComboBox<Member.MemberType> typeCombo = createStyledComboBox(Member.MemberType.values());
        if (member != null) typeCombo.setSelectedItem(member.getMemberType());
        panel.add(typeCombo, gbc);
        
        // Registration Date
        gbc.gridx = 0; gbc.gridy = 5;
        panel.add(createStyledLabel("Registration Date:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 5;
        JSpinner regDateSpinner = createDateSpinner();
        if (member != null && member.getRegistrationDate() != null) {
            regDateSpinner.setValue(member.getRegistrationDate());
        } else {
            regDateSpinner.setValue(new Date());
        }
        panel.add(regDateSpinner, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(LIGHT_PURPLE);
        
        JButton saveButton = createStyledButton("Save", ACCENT_PURPLE);
        saveButton.setPreferredSize(new Dimension(100, 35));
        
        JButton cancelButton = createStyledButton("Cancel", Color.GRAY);
        cancelButton.setPreferredSize(new Dimension(100, 35));
        
        saveButton.addActionListener(e -> {
            try {
                String memberId = memberIdField.getText().trim();
                String name = nameField.getText().trim();
                String email = emailField.getText().trim();
                String phone = phoneField.getText().trim();
                Member.MemberType type = (Member.MemberType) typeCombo.getSelectedItem();
                Date regDate = (Date) regDateSpinner.getValue();
                
                if (memberId.isEmpty() || name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please fill all required fields!");
                    return;
                }
                
                if (!InputValidator.isValidEmail(email)) {
                    JOptionPane.showMessageDialog(dialog, "Please enter a valid email address (e.g. name@example.com)!");
                    return;
                }
                if (!InputValidator.isValidPhone(phone)) {
                    JOptionPane.showMessageDialog(dialog, "Please enter a valid phone number (7-15 digits)!");
                    return;
                }
                
                if (member == null) {
                    // Check for duplicate member ID
                    for (Member m : members) {
                        if (m.getMemberId().equals(memberId)) {
                            JOptionPane.showMessageDialog(dialog, "A member with this ID already exists!");
                            return;
                        }
                    }
                    
                    // Add new member
                    Member newMember = new Member(memberId, name, email, phone, type, regDate);
                    members.add(newMember);
                    JOptionPane.showMessageDialog(this, "Member added successfully!");
                } else {
                    // Changing the ID must not clash with another member; loan records follow the new ID
                    if (!memberId.equals(member.getMemberId())) {
                        for (Member m : members) {
                            if (m != member && m.getMemberId().equals(memberId)) {
                                JOptionPane.showMessageDialog(dialog, "A member with this ID already exists!");
                                return;
                            }
                        }
                        for (Borrowing br : borrowings) {
                            if (br.getMemberId().equals(member.getMemberId())) br.setMemberId(memberId);
                        }
                    }
                    // Update existing member
                    member.setMemberId(memberId);
                    member.setName(name);
                    member.setEmail(email);
                    member.setPhone(phone);
                    member.setMemberType(type);
                    member.setRegistrationDate(regDate);
                    JOptionPane.showMessageDialog(this, "Member updated successfully!");
                }
                
                onDataChanged();
                dialog.dispose();
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error saving member: " + ex.getMessage());
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void editSelectedMember() {
        int selectedRow = membersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a member to edit!");
            return;
        }
        
        String memberId = (String) membersTable.getValueAt(selectedRow, 0);
        Member memberToEdit = null;
        
        for (Member member : members) {
            if (member.getMemberId().equals(memberId)) {
                memberToEdit = member;
                break;
            }
        }
        
        if (memberToEdit != null) {
            showMemberForm(memberToEdit);
        }
    }
    
    private void deleteSelectedMember() {
        int selectedRow = membersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a member to delete!");
            return;
        }
        
        String memberId = (String) membersTable.getValueAt(selectedRow, 0);
        
        // Check if member has active borrowings
        if (borrowingService().hasOpenLoans(memberId)) {
            JOptionPane.showMessageDialog(this, 
                "Cannot delete member with active book borrowings!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this member?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            Member memberToDelete = null;
            for (Member member : members) {
                if (member.getMemberId().equals(memberId)) {
                    memberToDelete = member;
                    break;
                }
            }
            
            if (memberToDelete != null) {
                members.remove(memberToDelete);
                onDataChanged();
                JOptionPane.showMessageDialog(this, "Member deleted successfully!");
            }
        }
    }
    
    // Borrowing operations
    private void showBorrowingForm() {
        JDialog dialog = new JDialog(this, "Borrow Book", true);
        dialog.setSize(500, 450);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(LIGHT_PURPLE);
        
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(LIGHT_PURPLE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Book selection
        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(createStyledLabel("Select Book:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0;
        DefaultComboBoxModel<String> bookModel = new DefaultComboBoxModel<>();
        for (Book book : books) {
            if (book.getAvailableCopies() > 0) {
                bookModel.addElement(book.getIsbn() + " - " + book.getTitle() + 
                                   " (Available: " + book.getAvailableCopies() + ")");
            }
        }
        JComboBox<String> bookCombo = createStyledComboBox(new String[0]);
        bookCombo.setModel(bookModel);
        panel.add(bookCombo, gbc);
        
        // Member selection
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(createStyledLabel("Select Member:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        DefaultComboBoxModel<String> memberModel = new DefaultComboBoxModel<>();
        for (Member member : members) {
            memberModel.addElement(member.getMemberId() + " - " + member.getName());
        }
        JComboBox<String> memberCombo = createStyledComboBox(new String[0]);
        memberCombo.setModel(memberModel);
        panel.add(memberCombo, gbc);
        
        // Borrow Date
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(createStyledLabel("Borrow Date:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        JSpinner borrowDateSpinner = createDateSpinner();
        borrowDateSpinner.setValue(new Date());
        panel.add(borrowDateSpinner, gbc);
        
        // Due Date
        gbc.gridx = 0; gbc.gridy = 3;
        panel.add(createStyledLabel("Due Date:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 3;
        JSpinner dueDateSpinner = createDateSpinner();
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 14); // 14 days from today
        dueDateSpinner.setValue(cal.getTime());
        panel.add(dueDateSpinner, gbc);
        
        // Buttons
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE;
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(LIGHT_PURPLE);
        
        JButton saveButton = createStyledButton("Borrow", ACCENT_PURPLE);
        saveButton.setPreferredSize(new Dimension(100, 35));
        
        JButton cancelButton = createStyledButton("Cancel", Color.GRAY);
        cancelButton.setPreferredSize(new Dimension(100, 35));
        
        saveButton.addActionListener(e -> {
            try {
                if (bookCombo.getSelectedItem() == null || memberCombo.getSelectedItem() == null) {
                    JOptionPane.showMessageDialog(dialog, "Please select both book and member!");
                    return;
                }
                
                String bookSelection = (String) bookCombo.getSelectedItem();
                String memberSelection = (String) memberCombo.getSelectedItem();
                
                // Extract ISBN from selection string
                String bookIsbn = bookSelection.split(" - ")[0];
                String memberId = memberSelection.split(" - ")[0];
                Date borrowDate = (Date) borrowDateSpinner.getValue();
                Date dueDate = (Date) dueDateSpinner.getValue();
                
                // Due date counts through the end of the chosen day
                dueDate = endOfDay(dueDate);
                
                // Validate dates
                if (dueDate.before(borrowDate)) {
                    JOptionPane.showMessageDialog(dialog, "Due date must be after borrow date!");
                    return;
                }
                
                // The service enforces availability, the borrow limit, duplicate loans and unpaid fines
                try {
                    borrowingService().borrow(bookIsbn, memberId, borrowDate, dueDate);
                } catch (IllegalArgumentException | IllegalStateException ex) {
                    JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Cannot Borrow Book",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                onDataChanged();
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "Book borrowed successfully!");
                
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        panel.add(buttonPanel, gbc);
        
        dialog.add(panel);
        dialog.setVisible(true);
    }
    
    private void returnSelectedBook() {
        Borrowing selected = getSelectedBorrowing("Please select a borrowing record to return!");
        if (selected == null) return;
        
        if (!selected.isOpen()) {
            JOptionPane.showMessageDialog(this, "Selected book is already returned or not active!");
            return;
        }
        
        Date now = new Date();
        double fine = new FineCalculator().fineBetween(selected.getDueDate(), now);
        String message = "Are you sure you want to return this book?";
        if (fine > 0) {
            message += String.format("\n\nThis book is late. A fine of %.2f will be charged.", fine);
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, message, "Confirm Return",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        
        try {
            double charged = borrowingService().returnBook(selected.getBorrowingId(), now);
            onDataChanged();
            if (charged > 0) {
                JOptionPane.showMessageDialog(this,
                    String.format("Book returned. Late fine charged: %.2f\nUse \"Pay Fine\" once it has been collected.", charged),
                    "Book Returned", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Book returned successfully!");
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Return", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void renewSelectedBorrowing() {
        Borrowing selected = getSelectedBorrowing("Please select a borrowing record to renew!");
        if (selected == null) return;
        
        String input = JOptionPane.showInputDialog(this,
            "Extend the due date by how many days?\n(Renewal " + (selected.getRenewalCount() + 1)
                + " of " + Borrowing.MAX_RENEWALS + ")",
            String.valueOf(BorrowingService.DEFAULT_RENEWAL_DAYS));
        if (input == null) return;
        
        try {
            int days = Integer.parseInt(input.trim());
            Date newDue = borrowingService().renew(selected.getBorrowingId(), days, new Date());
            onDataChanged();
            JOptionPane.showMessageDialog(this, "Renewed. New due date: "
                    + new SimpleDateFormat("yyyy-MM-dd").format(newDue));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a whole number of days!");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Renew", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void payFineForSelectedBorrowing() {
        Borrowing selected = getSelectedBorrowing("Please select a borrowing record with a fine!");
        if (selected == null) return;
        
        if (selected.isOpen()) {
            JOptionPane.showMessageDialog(this,
                "Fines are settled after the book is returned. Return the book first.");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            String.format("Record a payment of %.2f for %s?", selected.getFineAmount(), selected.getMemberId()),
            "Confirm Payment", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;
        
        try {
            borrowingService().payFine(selected.getBorrowingId());
            onDataChanged();
            JOptionPane.showMessageDialog(this, "Fine marked as paid.");
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot Record Payment", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteSelectedBorrowing() {
        Borrowing selected = getSelectedBorrowing("Please select a borrowing record to delete!");
        if (selected == null) return;
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this borrowing record?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            // Open loans put the copy back and fix the member's borrowed count
            borrowingService().deleteRecord(selected.getBorrowingId());
            onDataChanged();
            JOptionPane.showMessageDialog(this, "Borrowing record deleted successfully!");
        }
    }
    
    /** The borrowing selected in the table, or null (after showing the given message). */
    private Borrowing getSelectedBorrowing(String noSelectionMessage) {
        int selectedRow = borrowingsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, noSelectionMessage);
            return null;
        }
        String borrowingId = (String) borrowingsTable.getValueAt(selectedRow, 0);
        return borrowingService().findBorrowing(borrowingId);
    }
    
    // Member borrowing history
    private void showMemberHistory() {
        int selectedRow = membersTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a member to view their history!");
            return;
        }
        String memberId = (String) membersTable.getValueAt(selectedRow, 0);
        BorrowingService service = borrowingService();
        Date now = new Date();
        service.refreshOverdueStatuses(now);
        FineCalculator fc = new FineCalculator();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        
        DefaultTableModel model = readOnlyModel(new String[]{"Borrow ID", "Book", "Borrowed", "Due",
                "Returned", "Status", "Fine"});
        int open = 0;
        double owed = 0;
        java.util.List<Borrowing> loans = service.getLoansForMember(memberId);
        for (Borrowing b : loans) {
            double fine = fc.currentFine(b, now);
            if (b.isOpen()) open++;
            if (fine > 0 && !b.isFinePaid()) owed += fine;
            model.addRow(new Object[]{
                b.getBorrowingId(), bookTitle(b.getBookIsbn()), sdf.format(b.getBorrowDate()),
                sdf.format(b.getDueDate()),
                b.getReturnDate() == null ? "-" : sdf.format(b.getReturnDate()),
                b.getStatus(), fine > 0 ? String.format("%.2f", fine) : "-"});
        }
        
        JDialog dialog = new JDialog(this, "Borrowing History - " + memberName(memberId), true);
        dialog.setSize(780, 420);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(LIGHT_PURPLE);
        dialog.setLayout(new BorderLayout(10, 10));
        
        JLabel summary = new JLabel(String.format("  %d loans in total  |  %d currently out  |  Fines owed: %.2f",
                loans.size(), open, owed));
        summary.setFont(new Font("Arial", Font.BOLD, 13));
        summary.setForeground(DARK_PURPLE);
        summary.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        
        JTable table = new JTable(model);
        configureTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        scroll.getViewport().setBackground(WHITE_BG);
        
        JButton close = createStyledButton("Close", Color.GRAY);
        close.addActionListener(e -> dialog.dispose());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER));
        south.setBackground(LIGHT_PURPLE);
        south.add(close);
        
        dialog.add(summary, BorderLayout.NORTH);
        dialog.add(scroll, BorderLayout.CENTER);
        dialog.add(south, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}
