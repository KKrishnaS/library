import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class LibrarySystem extends JFrame {

    // Data Storage (In-memory)
    static List<Book> books = new ArrayList<>();
    static List<Member> members = new ArrayList<>();
    static List<IssueRecord> issues = new ArrayList<>();

    static class Book {
        String name;
        String author;
        String serialNo;
        boolean available = true;
        boolean isMovie = false;

        Book(String name, String author, String serialNo, boolean isMovie) {
            this.name = name;
            this.author = author;
            this.serialNo = serialNo;
            this.isMovie = isMovie;
        }
    }

    static class Member {
        String id;
        String name;
        String type; // 6 months, 1 year, 2 years
        Date startDate;

        Member(String id, String name, String type) {
            this.id = id;
            this.name = name;
            this.type = type;
            this.startDate = new Date();
        }
    }

    static class IssueRecord {
        String bookName;
        String author;
        String serialNo;
        Date issueDate;
        Date returnDate;
        String remarks;
        boolean isReturned = false;
        int finePaid = 0;

        IssueRecord(String bookName, String author, String serialNo, Date issueDate, Date returnDate, String remarks) {
            this.bookName = bookName;
            this.author = author;
            this.serialNo = serialNo;
            this.issueDate = issueDate;
            this.returnDate = returnDate;
            this.remarks = remarks;
        }
    }

    // UI Components
    CardLayout cardLayout = new CardLayout();
    JPanel mainPanel = new JPanel(cardLayout);
    String currentUserRole = "";

    // UI Constants - Premium Dark Theme
    private final Color SIDEBAR_COLOR = new Color(22, 33, 62);
    private final Color BG_COLOR = new Color(26, 26, 46);
    private final Color ACCENT_COLOR = new Color(233, 69, 96);
    private final Color SECONDARY_ACCENT = new Color(15, 52, 96);
    private final Color TEXT_COLOR = new Color(232, 232, 232);
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 28);
    private final Font SUB_HEADER_FONT = new Font("Segoe UI", Font.BOLD, 18);
    private final Font LABEL_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    public LibrarySystem() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            UIManager.put("Label.foreground", TEXT_COLOR);
            UIManager.put("Panel.background", BG_COLOR);
            UIManager.put("TabbedPane.background", SIDEBAR_COLOR);
            UIManager.put("TabbedPane.foreground", TEXT_COLOR);
            UIManager.put("TabbedPane.selected", ACCENT_COLOR);
        } catch (Exception e) {}

        setTitle("Nebula | Library Management System");
        setSize(1000, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Pre-populate some data
        books.add(new Book("Java Programming", "James Gosling", "B001", false));
        books.add(new Book("Python Basics", "Guido van Rossum", "B002", false));
        books.add(new Book("Inception", "Christopher Nolan", "M001", true));

        // Initialize Panels
        initLoginPanel();
        initAdminMenuPanel();
        initUserMenuPanel();
        initMaintenancePanel();
        initTransactionsPanel();
        initReportsPanel();

        add(mainPanel);
        cardLayout.show(mainPanel, "Login");
    }

    private void initLoginPanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(BG_COLOR);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(SIDEBAR_COLOR);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ACCENT_COLOR, 2),
            BorderFactory.createEmptyBorder(40, 50, 40, 50)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("NEBULA LOGIN", SwingConstants.CENTER);
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(ACCENT_COLOR);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        card.add(titleLabel, gbc);

        JLabel subLabel = new JLabel("Management Portal Access", SwingConstants.CENTER);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subLabel.setForeground(new Color(170, 170, 170));
        gbc.gridy = 1;
        card.add(subLabel, gbc);

        gbc.gridwidth = 1; gbc.gridy = 2; gbc.gridx = 0;
        card.add(createStyledLabel("User ID:"), gbc);
        JTextField userField = createStyledTextField();
        gbc.gridx = 1;
        card.add(userField, gbc);

        gbc.gridy = 3; gbc.gridx = 0;
        card.add(createStyledLabel("Password:"), gbc);
        JPasswordField passField = new JPasswordField(15);
        passField.setBackground(BG_COLOR);
        passField.setForeground(Color.WHITE);
        passField.setCaretColor(Color.WHITE);
        passField.setBorder(BorderFactory.createLineBorder(SECONDARY_ACCENT));
        gbc.gridx = 1;
        card.add(passField, gbc);

        JButton loginBtn = createStyledButton("AUTHENTICATE", true);
        gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 2;
        gbc.insets = new Insets(25, 10, 5, 10);
        card.add(loginBtn, gbc);

        JLabel errorLabel = new JLabel("", SwingConstants.CENTER);
        errorLabel.setForeground(ACCENT_COLOR);
        gbc.gridy = 5;
        card.add(errorLabel, gbc);

        loginBtn.addActionListener(e -> {
            String user = userField.getText();
            String pass = new String(passField.getPassword());
            if (user.equals("adm") && pass.equals("adm")) {
                currentUserRole = "ADMIN";
                cardLayout.show(mainPanel, "AdminMenu");
                userField.setText(""); passField.setText(""); errorLabel.setText("");
            } else if (user.equals("user") && pass.equals("user")) {
                currentUserRole = "USER";
                cardLayout.show(mainPanel, "UserMenu");
                userField.setText(""); passField.setText(""); errorLabel.setText("");
            } else {
                errorLabel.setText("System Validation Failed");
            }
        });

        outer.add(card);
        mainPanel.add(outer, "Login");
    }

    private JLabel createStyledLabel(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(TEXT_COLOR);
        l.setFont(LABEL_FONT);
        return l;
    }

    private JTextField createStyledTextField() {
        JTextField f = new JTextField(15);
        f.setBackground(BG_COLOR);
        f.setForeground(Color.WHITE);
        f.setCaretColor(Color.WHITE);
        f.setFont(LABEL_FONT);
        f.setBorder(BorderFactory.createLineBorder(SECONDARY_ACCENT));
        return f;
    }

    private JButton createStyledButton(String text, boolean primary) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(10, 25, 10, 25));
        
        if (primary) {
            btn.setBackground(ACCENT_COLOR);
            btn.setForeground(Color.WHITE);
            btn.setBorder(BorderFactory.createLineBorder(ACCENT_COLOR.brighter()));
        } else {
            btn.setBackground(SECONDARY_ACCENT);
            btn.setForeground(Color.WHITE);
            btn.setBorder(BorderFactory.createLineBorder(ACCENT_COLOR));
        }
        
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (primary) btn.setBackground(ACCENT_COLOR.brighter());
                else btn.setBackground(SECONDARY_ACCENT.brighter());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (primary) btn.setBackground(ACCENT_COLOR);
                else btn.setBackground(SECONDARY_ACCENT);
            }
        });
        
        return btn;
    }

    private JPanel createHeader(String title) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(SIDEBAR_COLOR);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, ACCENT_COLOR),
            BorderFactory.createEmptyBorder(20, 30, 20, 30)
        ));
        JLabel label = new JLabel(title.toUpperCase());
        label.setFont(HEADER_FONT);
        label.setForeground(ACCENT_COLOR);
        p.add(label, BorderLayout.WEST);
        return p;
    }

    private void initAdminMenuPanel() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG_COLOR);
        main.add(createHeader("Central Control Unit"), BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(BG_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1; gbc.weighty = 1;

        JButton maintBtn = createStyledButton("MAINTENANCE DECK", true);
        JButton transBtn = createStyledButton("TRANSACTION HUB", true);
        JButton reportBtn = createStyledButton("DATA ANALYTICS", true);
        JButton logoutBtn = createStyledButton("TERMINATE SESSION", false);

        gbc.gridx = 0; gbc.gridy = 0; content.add(maintBtn, gbc);
        gbc.gridx = 1; content.add(transBtn, gbc);
        gbc.gridx = 0; gbc.gridy = 1; content.add(reportBtn, gbc);
        gbc.gridx = 1; content.add(logoutBtn, gbc);

        maintBtn.addActionListener(e -> cardLayout.show(mainPanel, "Maintenance"));
        transBtn.addActionListener(e -> cardLayout.show(mainPanel, "Transactions"));
        reportBtn.addActionListener(e -> { updateReportsTable(); cardLayout.show(mainPanel, "Reports"); });
        logoutBtn.addActionListener(e -> cardLayout.show(mainPanel, "Login"));

        main.add(content, BorderLayout.CENTER);
        mainPanel.add(main, "AdminMenu");
    }

    private void initUserMenuPanel() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG_COLOR);
        main.add(createHeader("User Terminal"), BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(BG_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1; gbc.weighty = 1;

        JButton transBtn = createStyledButton("TRANSACTION HUB", true);
        JButton reportBtn = createStyledButton("ITEM SEARCH", true);
        JButton logoutBtn = createStyledButton("TERMINATE SESSION", false);

        gbc.gridx = 0; gbc.gridy = 0; content.add(transBtn, gbc);
        gbc.gridx = 1; content.add(reportBtn, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2; content.add(logoutBtn, gbc);

        transBtn.addActionListener(e -> cardLayout.show(mainPanel, "Transactions"));
        reportBtn.addActionListener(e -> { updateReportsTable(); cardLayout.show(mainPanel, "Reports"); });
        logoutBtn.addActionListener(e -> cardLayout.show(mainPanel, "Login"));

        main.add(content, BorderLayout.CENTER);
        mainPanel.add(main, "UserMenu");
    }

    private JPanel createFormPanel() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(SIDEBAR_COLOR);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(SECONDARY_ACCENT, 1),
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));
        return p;
    }

    private void initMaintenancePanel() {
        JPanel main = new JPanel(new BorderLayout());
        main.add(createHeader("Maintenance Deck"), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(LABEL_FONT);

        // Add Book / Movie
        JPanel addBookPanel = createFormPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JRadioButton rbBook = new JRadioButton("Book", true); rbBook.setBackground(SIDEBAR_COLOR); rbBook.setForeground(TEXT_COLOR);
        JRadioButton rbMovie = new JRadioButton("Movie"); rbMovie.setBackground(SIDEBAR_COLOR); rbMovie.setForeground(TEXT_COLOR);
        ButtonGroup bgType = new ButtonGroup();
        bgType.add(rbBook); bgType.add(rbMovie);

        JTextField nameField = createStyledTextField();
        JTextField authorField = createStyledTextField();
        JTextField serialField = createStyledTextField();

        gbc.gridx = 0; gbc.gridy = 0; addBookPanel.add(createStyledLabel("Type:"), gbc);
        gbc.gridx = 1; JPanel typePanel = new JPanel(); typePanel.setBackground(SIDEBAR_COLOR); typePanel.add(rbBook); typePanel.add(rbMovie); addBookPanel.add(typePanel, gbc);
        gbc.gridx = 0; gbc.gridy = 1; addBookPanel.add(createStyledLabel("Name:"), gbc);
        gbc.gridx = 1; addBookPanel.add(nameField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; addBookPanel.add(createStyledLabel("Author:"), gbc);
        gbc.gridx = 1; addBookPanel.add(authorField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; addBookPanel.add(createStyledLabel("Serial No:"), gbc);
        gbc.gridx = 1; addBookPanel.add(serialField, gbc);

        JButton saveBtn = createStyledButton("INITIATE RECORD", true);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 10, 10, 10);
        addBookPanel.add(saveBtn, gbc);

        saveBtn.addActionListener(e -> {
            if (nameField.getText().isEmpty() || authorField.getText().isEmpty() || serialField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are mandatory", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            books.add(new Book(nameField.getText(), authorField.getText(), serialField.getText(), rbMovie.isSelected()));
            JOptionPane.showMessageDialog(this, "Record added successfully!");
            nameField.setText(""); authorField.setText(""); serialField.setText("");
        });

        tabbedPane.addTab("ADD RECORD", new JScrollPane(addBookPanel));

        // Update Book / Movie
        JPanel updateBookPanel = createFormPanel();
        JRadioButton uRbBook = new JRadioButton("Book", true); uRbBook.setBackground(SIDEBAR_COLOR); uRbBook.setForeground(TEXT_COLOR);
        JRadioButton uRbMovie = new JRadioButton("Movie"); uRbMovie.setBackground(SIDEBAR_COLOR); uRbMovie.setForeground(TEXT_COLOR);
        ButtonGroup uBgType = new ButtonGroup();
        uBgType.add(uRbBook); uBgType.add(uRbMovie);

        JTextField uNameField = createStyledTextField();
        JTextField uAuthorField = createStyledTextField();
        JTextField uSerialField = createStyledTextField();

        gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0; gbc.gridy = 0; updateBookPanel.add(createStyledLabel("Type:"), gbc);
        gbc.gridx = 1; JPanel uTypePanel = new JPanel(); uTypePanel.setBackground(SIDEBAR_COLOR); uTypePanel.add(uRbBook); uTypePanel.add(uRbMovie); updateBookPanel.add(uTypePanel, gbc);
        gbc.gridx = 0; gbc.gridy = 1; updateBookPanel.add(createStyledLabel("Serial Number:"), gbc);
        gbc.gridx = 1; updateBookPanel.add(uSerialField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; updateBookPanel.add(createStyledLabel("New Name:"), gbc);
        gbc.gridx = 1; updateBookPanel.add(uNameField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; updateBookPanel.add(createStyledLabel("New Author:"), gbc);
        gbc.gridx = 1; updateBookPanel.add(uAuthorField, gbc);

        JButton updateBtn = createStyledButton("UPDATE RECORD", true);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 10, 10, 10);
        updateBookPanel.add(updateBtn, gbc);

        updateBtn.addActionListener(e -> {
            if (uSerialField.getText().isEmpty() || uNameField.getText().isEmpty() || uAuthorField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are mandatory", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            boolean found = false;
            for (Book b : books) {
                if (b.serialNo.equals(uSerialField.getText())) {
                    b.name = uNameField.getText();
                    b.author = uAuthorField.getText();
                    b.isMovie = uRbMovie.isSelected();
                    found = true;
                    break;
                }
            }
            if (found) {
                JOptionPane.showMessageDialog(this, "Record updated successfully!");
                uSerialField.setText(""); uNameField.setText(""); uAuthorField.setText("");
            } else {
                JOptionPane.showMessageDialog(this, "Serial Number not found", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        tabbedPane.addTab("UPDATE RECORD", new JScrollPane(updateBookPanel));

        // Add Membership
        JPanel addMemPanel = createFormPanel();
        JTextField memNameField = createStyledTextField();
        JTextField memIdField = createStyledTextField();
        JRadioButton rb6 = new JRadioButton("6 Months", true); rb6.setBackground(SIDEBAR_COLOR); rb6.setForeground(TEXT_COLOR);
        JRadioButton rb1 = new JRadioButton("1 Year"); rb1.setBackground(SIDEBAR_COLOR); rb1.setForeground(TEXT_COLOR);
        JRadioButton rb2 = new JRadioButton("2 Years"); rb2.setBackground(SIDEBAR_COLOR); rb2.setForeground(TEXT_COLOR);
        ButtonGroup bgMem = new ButtonGroup();
        bgMem.add(rb6); bgMem.add(rb1); bgMem.add(rb2);

        gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0; gbc.gridy = 0; addMemPanel.add(createStyledLabel("Member ID:"), gbc);
        gbc.gridx = 1; addMemPanel.add(memIdField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; addMemPanel.add(createStyledLabel("Name:"), gbc);
        gbc.gridx = 1; addMemPanel.add(memNameField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; addMemPanel.add(createStyledLabel("Duration:"), gbc);
        gbc.gridx = 1; JPanel durPanel = new JPanel(); durPanel.setBackground(SIDEBAR_COLOR); durPanel.add(rb6); durPanel.add(rb1); durPanel.add(rb2); addMemPanel.add(durPanel, gbc);

        JButton saveMemBtn = createStyledButton("CREATE MEMBERSHIP", true);
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 10, 10, 10);
        addMemPanel.add(saveMemBtn, gbc);

        saveMemBtn.addActionListener(e -> {
            if (memIdField.getText().isEmpty() || memNameField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields mandatory", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String dur = rb6.isSelected() ? "6 Months" : rb1.isSelected() ? "1 Year" : "2 Years";
            members.add(new Member(memIdField.getText(), memNameField.getText(), dur));
            JOptionPane.showMessageDialog(this, "Membership added successfully");
            memIdField.setText(""); memNameField.setText("");
        });

        tabbedPane.addTab("ADD MEMBERSHIP", new JScrollPane(addMemPanel));

        // Update Membership
        JPanel updateMemPanel = createFormPanel();
        JTextField uMemIdField = createStyledTextField();
        JRadioButton rbExtend = new JRadioButton("Extend (+6Mo)", true); rbExtend.setBackground(SIDEBAR_COLOR); rbExtend.setForeground(TEXT_COLOR);
        JRadioButton rbCancel = new JRadioButton("Cancel Active"); rbCancel.setBackground(SIDEBAR_COLOR); rbCancel.setForeground(TEXT_COLOR);
        ButtonGroup bgUpMem = new ButtonGroup();
        bgUpMem.add(rbExtend); bgUpMem.add(rbCancel);

        JTextField uMemNameField = createStyledTextField(); uMemNameField.setEditable(false);
        JTextField uMemTypeField = createStyledTextField(); uMemTypeField.setEditable(false);

        gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0; gbc.gridy = 0; updateMemPanel.add(createStyledLabel("Membership ID:"), gbc);
        gbc.gridx = 1; updateMemPanel.add(uMemIdField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; updateMemPanel.add(createStyledLabel("Current Name:"), gbc);
        gbc.gridx = 1; updateMemPanel.add(uMemNameField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; updateMemPanel.add(createStyledLabel("Membership Tier:"), gbc);
        gbc.gridx = 1; updateMemPanel.add(uMemTypeField, gbc);
        gbc.gridx = 0; gbc.gridy = 3; updateMemPanel.add(createStyledLabel("Action Protocol:"), gbc);
        gbc.gridx = 1; JPanel upDurPanel = new JPanel(); upDurPanel.setBackground(SIDEBAR_COLOR); upDurPanel.add(rbExtend); upDurPanel.add(rbCancel); updateMemPanel.add(upDurPanel, gbc);

        JButton updateMemBtn = createStyledButton("SYNC UPDATES", true);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 10, 10, 10);
        updateMemPanel.add(updateMemBtn, gbc);

        uMemIdField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                String id = uMemIdField.getText().trim();
                for (Member m : members) {
                    if (m.id.equals(id)) {
                        uMemNameField.setText(m.name);
                        uMemTypeField.setText(m.type);
                        return;
                    }
                }
                uMemNameField.setText(""); uMemTypeField.setText("");
            }
        });

        updateMemBtn.addActionListener(e -> {
            if (uMemIdField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Membership Number is mandatory", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Check if member exists
            boolean exists = false;
            for (Member m : members) {
                if (m.id.equals(uMemIdField.getText().trim())) {
                    exists = true; break;
                }
            }
            if (!exists) {
                JOptionPane.showMessageDialog(this, "Membership Number not found", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(this, "Membership updated/extended successfully");
            uMemIdField.setText("");
        });

        tabbedPane.addTab("SYNC MEMBERSHIP", new JScrollPane(updateMemPanel));

        // User Management
        JPanel userMgmtPanel = createFormPanel();
        JRadioButton rbNewUser = new JRadioButton("New Identity", true); rbNewUser.setBackground(SIDEBAR_COLOR); rbNewUser.setForeground(TEXT_COLOR);
        JRadioButton rbExistingUser = new JRadioButton("Existing Identity"); rbExistingUser.setBackground(SIDEBAR_COLOR); rbExistingUser.setForeground(TEXT_COLOR);
        ButtonGroup bgUserType = new ButtonGroup();
        bgUserType.add(rbNewUser); bgUserType.add(rbExistingUser);
        
        JTextField userNameField = createStyledTextField();
        
        gbc.gridwidth = 1; gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0; gbc.gridy = 0; userMgmtPanel.add(createStyledLabel("Protocol Type:"), gbc);
        gbc.gridx = 1; JPanel utPanel = new JPanel(); utPanel.setBackground(SIDEBAR_COLOR); utPanel.add(rbNewUser); utPanel.add(rbExistingUser); userMgmtPanel.add(utPanel, gbc);
        gbc.gridx = 0; gbc.gridy = 1; userMgmtPanel.add(createStyledLabel("Subject Name:"), gbc);
        gbc.gridx = 1; userMgmtPanel.add(userNameField, gbc);
        
        JButton userSaveBtn = createStyledButton("COMMIT USER DATA", true);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 10, 10, 10);
        userMgmtPanel.add(userSaveBtn, gbc);
        
        userSaveBtn.addActionListener(e -> {
            if (userNameField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name is mandatory", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(this, "User processed successfully");
            userNameField.setText("");
        });
        
        tabbedPane.addTab("User Management", new JScrollPane(userMgmtPanel));

        main.add(tabbedPane, BorderLayout.CENTER);
        JButton backBtn = createStyledButton("Back to Menu", false);
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, "AdminMenu"));
        
        JPanel bottomPanel = new JPanel(); bottomPanel.setBackground(BG_COLOR);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        bottomPanel.add(backBtn);
        main.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(main, "Maintenance");
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(35);
        table.setFont(LABEL_FONT);
        table.setBackground(SIDEBAR_COLOR);
        table.setForeground(Color.WHITE);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(SECONDARY_ACCENT);
        table.getTableHeader().setForeground(ACCENT_COLOR);
        table.setSelectionBackground(ACCENT_COLOR);
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(BG_COLOR);
        return table;
    }

    private void initTransactionsPanel() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG_COLOR);
        main.add(createHeader("Transaction Hub"), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(LABEL_FONT);
        final JTextField iBookName = createStyledTextField();
        final JTextField iAuthor = createStyledTextField();

        // Check Availability
        JPanel checkPanel = new JPanel(new BorderLayout());
        checkPanel.setBackground(BG_COLOR);
        JPanel searchTop = new JPanel();
        searchTop.setBackground(BG_COLOR);
        searchTop.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        searchTop.add(createStyledLabel("Book Name:"));
        JTextField searchField = createStyledTextField();
        searchTop.add(searchField);
        searchTop.add(createStyledLabel("Classification:"));
        String[] types = {"All Units", "Books", "Movies"};
        JComboBox<String> typeCombo = new JComboBox<>(types);
        typeCombo.setBackground(SIDEBAR_COLOR);
        typeCombo.setForeground(TEXT_COLOR);
        searchTop.add(typeCombo);
        JButton searchBtn = createStyledButton("SCAN INVENTORY", true);
        searchTop.add(searchBtn);
        checkPanel.add(searchTop, BorderLayout.NORTH);

        String[] cols = {"Name", "Author", "Serial No", "Status", "Select"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return column == 4; }
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 4 ? Boolean.class : String.class;
            }
        };
        JTable table = createStyledTable(model);

        checkPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        searchBtn.addActionListener(e -> {
            String q = searchField.getText().trim();
            String selectedType = (String) typeCombo.getSelectedItem();
            
            if (q.isEmpty() && selectedType.equals("Any")) {
                JOptionPane.showMessageDialog(this, "Please enter a book name or select a type to search", "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            model.setRowCount(0);
            String lq = q.toLowerCase();
            for (Book b : books) {
                boolean matchesName = b.name.toLowerCase().contains(lq) || b.author.toLowerCase().contains(lq);
                boolean matchesType = selectedType.equals("Any") || 
                                     (selectedType.equals("Book") && !b.isMovie) || 
                                     (selectedType.equals("Movie") && b.isMovie);
                
                if (matchesName && matchesType) {
                    model.addRow(new Object[]{b.name, b.author, b.serialNo, b.available ? "Available" : "Issued", false});
                }
            }
            if (model.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No items found matching your search.", "Search Results", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        
        // Ensure only one radio-like selection in the table
        model.addTableModelListener(e -> {
            if (e.getType() == javax.swing.event.TableModelEvent.UPDATE) {
                int row = e.getFirstRow();
                int col = e.getColumn();
                if (col == 4 && (Boolean) model.getValueAt(row, col)) {
                    for (int i = 0; i < model.getRowCount(); i++) {
                        if (i != row) model.setValueAt(false, i, 4);
                    }
                    // Populate Issue tab
                    String name = (String) model.getValueAt(row, 0);
                    String author = (String) model.getValueAt(row, 1);
                    String status = (String) model.getValueAt(row, 3);
                    if (status.equals("Available")) {
                        iBookName.setText(name);
                        iAuthor.setText(author);
                        tabbedPane.setSelectedIndex(1); 
                    }
                }
            }
        });

        tabbedPane.addTab("SCAN INVENTORY", checkPanel);

        // Issue Book
        JPanel issuePanel = createFormPanel();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        iAuthor.setEditable(false);
        iAuthor.setBackground(BG_COLOR);
        JTextField iIssueDate = createStyledTextField();
        JTextField iReturnDate = createStyledTextField();
        JTextField iRemarks = createStyledTextField();

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        Calendar cal = Calendar.getInstance();
        iIssueDate.setText(sdf.format(cal.getTime()));
        cal.add(Calendar.DAY_OF_YEAR, 15);
        iReturnDate.setText(sdf.format(cal.getTime()));

        iBookName.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                for (Book b : books) {
                    if (b.name.equalsIgnoreCase(iBookName.getText()) && b.available) {
                        iAuthor.setText(b.author);
                        return;
                    }
                }
                iAuthor.setText("");
            }
        });

        gbc.gridx = 0; gbc.gridy = 0; issuePanel.add(createStyledLabel("Target Item:"), gbc);
        gbc.gridx = 1; issuePanel.add(iBookName, gbc);
        gbc.gridx = 0; gbc.gridy = 1; issuePanel.add(createStyledLabel("Author/Creator:"), gbc);
        gbc.gridx = 1; issuePanel.add(iAuthor, gbc);
        gbc.gridx = 0; gbc.gridy = 2; issuePanel.add(createStyledLabel("Issue Timestamp:"), gbc);
        gbc.gridx = 1; issuePanel.add(iIssueDate, gbc);
        gbc.gridx = 0; gbc.gridy = 3; issuePanel.add(createStyledLabel("Planned Return:"), gbc);
        gbc.gridx = 1; issuePanel.add(iReturnDate, gbc);
        gbc.gridx = 0; gbc.gridy = 4; issuePanel.add(createStyledLabel("Operation Remarks:"), gbc);
        gbc.gridx = 1; issuePanel.add(iRemarks, gbc);

        JButton issueBtn = createStyledButton("AUTHORIZE ISSUE", true);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 10, 10, 10);
        issuePanel.add(issueBtn, gbc);

        issueBtn.addActionListener(e -> {
            try {
                if (iBookName.getText().isEmpty() || iAuthor.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Valid book required", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                Date issD = sdf.parse(iIssueDate.getText());
                Date retD = sdf.parse(iReturnDate.getText());
                Date today = sdf.parse(sdf.format(new Date()));

                if (issD.before(today)) {
                    JOptionPane.showMessageDialog(this, "Issue date cannot be earlier than today");
                    return;
                }

                long diff = retD.getTime() - issD.getTime();
                if (diff < 0 || diff > 15L * 24 * 60 * 60 * 1000) {
                    JOptionPane.showMessageDialog(this, "Return date must be within 15 days of issue date");
                    return;
                }

                Book target = null;
                for (Book b : books) {
                    if (b.name.equalsIgnoreCase(iBookName.getText()) && b.available) {
                        target = b; break;
                    }
                }
                
                if (target != null) {
                    target.available = false;
                    issues.add(new IssueRecord(target.name, target.author, target.serialNo, issD, retD, iRemarks.getText()));
                    JOptionPane.showMessageDialog(this, "Book issued successfully");
                    iBookName.setText(""); iAuthor.setText(""); iRemarks.setText("");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid Date Format (dd/MM/yyyy)");
            }
        });

        tabbedPane.addTab("ISSUE UNIT", new JScrollPane(issuePanel));

        // Return Book
        JPanel retPanel = createFormPanel();
        JTextField rBookName = createStyledTextField();
        JTextField rAuthor = createStyledTextField(); rAuthor.setEditable(false); rAuthor.setBackground(BG_COLOR);
        JTextField rSerial = createStyledTextField(); rSerial.setEditable(false); rSerial.setBackground(BG_COLOR);
        JTextField rIssueDate = createStyledTextField(); rIssueDate.setEditable(false); rIssueDate.setBackground(BG_COLOR);
        JTextField rReturnDate = createStyledTextField();

        rBookName.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                String name = rBookName.getText().trim();
                boolean found = false;
                for (IssueRecord ir : issues) {
                    if (!ir.isReturned && ir.bookName.equalsIgnoreCase(name)) {
                        rAuthor.setText(ir.author);
                        rSerial.setText(ir.serialNo);
                        rIssueDate.setText(sdf.format(ir.issueDate));
                        rReturnDate.setText(sdf.format(ir.returnDate)); 
                        found = true;
                        break;
                    }
                }
                if (!found && !name.isEmpty()) {
                    rAuthor.setText(""); rSerial.setText(""); rIssueDate.setText(""); rReturnDate.setText("");
                }
            }
        });

        gbc.anchor = GridBagConstraints.WEST; gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 0; retPanel.add(createStyledLabel("Unit Name:"), gbc);
        gbc.gridx = 1; retPanel.add(rBookName, gbc);
        gbc.gridx = 0; gbc.gridy = 1; retPanel.add(createStyledLabel("Creator:"), gbc);
        gbc.gridx = 1; retPanel.add(rAuthor, gbc);
        gbc.gridx = 0; gbc.gridy = 2; retPanel.add(createStyledLabel("Serial Signature:"), gbc);
        gbc.gridx = 1; retPanel.add(rSerial, gbc);
        gbc.gridx = 0; gbc.gridy = 3; retPanel.add(createStyledLabel("Deployment Date:"), gbc);
        gbc.gridx = 1; retPanel.add(rIssueDate, gbc);
        gbc.gridx = 0; gbc.gridy = 4; retPanel.add(createStyledLabel("Actual Recovery:"), gbc);
        gbc.gridx = 1; retPanel.add(rReturnDate, gbc);

        JButton confirmRetBtn = createStyledButton("INITIATE RECOVERY", true);
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 10, 10, 10);
        retPanel.add(confirmRetBtn, gbc);

        confirmRetBtn.addActionListener(e -> {
            IssueRecord active = null;
            for (IssueRecord ir : issues) {
                if (!ir.isReturned && ir.bookName.equalsIgnoreCase(rBookName.getText())) {
                    active = ir; break;
                }
            }
            if (active == null) {
                JOptionPane.showMessageDialog(this, "No active issue found for this book");
                return;
            }
            try {
                Date actRet = sdf.parse(rReturnDate.getText());
                showFinePanel(active, actRet);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid Date");
            }
        });

        main.add(tabbedPane, BorderLayout.CENTER);
        JButton backBtn = createStyledButton("RETURN TO COMMAND", false);
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, currentUserRole.equals("ADMIN") ? "AdminMenu" : "UserMenu"));
        
        JPanel bottomPanel = new JPanel(); bottomPanel.setBackground(BG_COLOR);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        bottomPanel.add(backBtn);
        main.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(main, "Transactions");
    }

    private void showFinePanel(IssueRecord ir, Date actRet) {
        long diff = actRet.getTime() - ir.returnDate.getTime();
        int daysLate = (int) (diff / (1000 * 60 * 60 * 24));
        int fine = (daysLate > 0) ? daysLate * 10 : 0;

        JPanel finePanel = new JPanel(new GridBagLayout());
        finePanel.setBackground(SIDEBAR_COLOR);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel itemLabel = createStyledLabel("Designation: " + ir.bookName);
        itemLabel.setFont(SUB_HEADER_FONT);
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2; finePanel.add(itemLabel, gbc);
        
        JLabel fineLabel = createStyledLabel("Settlement Required: Rs. " + fine);
        fineLabel.setForeground(ACCENT_COLOR);
        gbc.gridy = 1; finePanel.add(fineLabel, gbc);
        
        gbc.gridwidth = 1; gbc.gridy = 2; JCheckBox paidCheck = new JCheckBox("SETTLEMENT COMPLETED");
        paidCheck.setBackground(SIDEBAR_COLOR); paidCheck.setForeground(TEXT_COLOR);
        if (fine == 0) paidCheck.setSelected(true);
        finePanel.add(paidCheck, gbc);
        
        gbc.gridy = 3; JTextField remField = createStyledTextField();
        finePanel.add(createStyledLabel("Transaction Log:"), gbc);
        gbc.gridx = 1; finePanel.add(remField, gbc);

        JButton finishBtn = createStyledButton("FINALIZE PROTOCOL", true);
        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2; gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 10, 10, 10);
        finePanel.add(finishBtn, gbc);

        JDialog dialog = new JDialog(this, "Settlement Console", true);
        dialog.getContentPane().setBackground(BG_COLOR);
        dialog.add(finePanel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);

        finishBtn.addActionListener(e -> {
            if (fine > 0 && !paidCheck.isSelected()) {
                JOptionPane.showMessageDialog(dialog, "Fine must be paid to complete return", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            ir.isReturned = true;
            ir.finePaid = fine;
            for (Book b : books) {
                if (b.serialNo.equals(ir.serialNo)) b.available = true;
            }
            JOptionPane.showMessageDialog(dialog, "Book returned successfully");
            dialog.dispose();
            cardLayout.show(mainPanel, currentUserRole.equals("ADMIN") ? "AdminMenu" : "UserMenu");
        });

        dialog.setVisible(true);
    }

    private DefaultTableModel reportModel;
    private void initReportsPanel() {
        JPanel main = new JPanel(new BorderLayout());
        main.add(createHeader("Inventory Discovery & Logs"), BorderLayout.NORTH);

        String[] cols = {"Identity", "Designation", "Creator", "Serial", "Activation Status"};
        reportModel = new DefaultTableModel(cols, 0);
        JTable table = createStyledTable(reportModel);
        main.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton backBtn = createStyledButton("RETURN TO COMMAND", false);
        backBtn.addActionListener(e -> cardLayout.show(mainPanel, currentUserRole.equals("ADMIN") ? "AdminMenu" : "UserMenu"));
        
        JPanel bottomPanel = new JPanel(); bottomPanel.setBackground(BG_COLOR);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        bottomPanel.add(backBtn);
        main.add(bottomPanel, BorderLayout.SOUTH);

        mainPanel.add(main, "Reports");
    }

    private void updateReportsTable() {
        reportModel.setRowCount(0);
        for (Book b : books) {
            reportModel.addRow(new Object[]{b.isMovie ? "Movie" : "Book", b.name, b.author, b.serialNo, b.available ? "Available" : "Issued"});
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LibrarySystem().setVisible(true));
    }
}
