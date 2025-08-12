package LibraryManagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class LibraryManagementSystem1 extends JFrame {

    CardLayout cl;
    JPanel mainPanel;
    LoginPanel loginPanel;
    SignupPanel signupPanel;
    AdminLoginPanel adminLoginPanel;
    JPanel adminDashboardPanel;
    JPanel userDashboardPanel;

    String loggedInUsername = ""; // To store the currently logged-in user's username

    public LibraryManagementSystem1() {
        setTitle("Library Management System");
        setSize(1000, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cl = new CardLayout();
        mainPanel = new BackgroundPanel("C:/Javaproject/Lbms/img/lbms12.jpg");
        mainPanel.setLayout(cl);
        
     // Create a panel for the heading to maintain background and border
        JPanel headingPanel = new JPanel(new BorderLayout());
        headingPanel.setBackground(new Color(0, 0, 0, 180));
        headingPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
        
        JLabel heading = new JLabel("📓📓 Library Management System 📓📓", SwingConstants.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 32));
        heading.setForeground(Color.white);
        heading.setBackground(new Color(0, 0, 0, 180));
        heading.setOpaque(true);
        heading.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        
     // Load the book logo image
        ImageIcon bookLogo = new ImageIcon("C:/Javaproject/Lbms/img/book_logo.png");
        // Scale the logo to a suitable size (e.g., 40x40)
        Image scaledImage = bookLogo.getImage().getScaledInstance(80, 80, Image.SCALE_SMOOTH);
        bookLogo = new ImageIcon(scaledImage);
        heading.setIcon(bookLogo);
        heading.setIconTextGap(10); // Space between logo and text
        // Set the text relative to the icon position
        heading.setHorizontalTextPosition(SwingConstants.RIGHT);
        heading.setVerticalTextPosition(SwingConstants.CENTER);

        headingPanel.add(heading, BorderLayout.CENTER);

        loginPanel = new LoginPanel();
        signupPanel = new SignupPanel();
        adminLoginPanel = new AdminLoginPanel();
        adminDashboardPanel = createAdminDashboard();

        mainPanel.add(loginPanel, "login");
        mainPanel.add(signupPanel, "signup");
        mainPanel.add(adminLoginPanel, "adminLogin");
        mainPanel.add(adminDashboardPanel, "adminDashboard");

        setLayout(new BorderLayout());
        add(heading, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);

        setVisible(true);
    }

    class BackgroundPanel extends JPanel {
        private Image backgroundImage;

        public BackgroundPanel(String imagePath) {
            backgroundImage = new ImageIcon(imagePath).getImage();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (backgroundImage != null) {
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
            }
        }
    }

    class LoginPanel extends JPanel {
        JTextField tf;
        JPasswordField pf;

        public LoginPanel() {
            setLayout(new GridBagLayout());
            setOpaque(false);

            JPanel formPanel = createFormPanel(400, 280);

            JLabel title = createLabel("User Login", 22, 140, 15, 120, 30);
            JLabel l1 = createLabel("Username:", 14, 40, 60, 100, 25);
            tf = new JTextField();
            tf.setBounds(150, 60, 200, 25);
            JLabel l2 = createLabel("Password:", 14, 40, 100, 100, 25);
            pf = new JPasswordField();
            pf.setBounds(150, 100, 200, 25);

            JButton loginBtn = createButton("Login", 40, 170, 100, 30, e -> handleUserLogin());
            loginBtn.setBackground(Color.YELLOW);
            JButton signupBtn = createButton("Sign Up", 150, 170, 100, 30, e -> cl.show(mainPanel, "signup"));
            signupBtn.setBackground(Color.YELLOW);
            JButton adminLoginBtn = createButton("Admin Login", 260, 170, 120, 30, e -> cl.show(mainPanel, "adminLogin"));
            adminLoginBtn.setBackground(Color.YELLOW);

            formPanel.add(title);
            formPanel.add(l1);
            formPanel.add(tf);
            formPanel.add(l2);
            formPanel.add(pf);
            formPanel.add(loginBtn);
            formPanel.add(signupBtn);
            formPanel.add(adminLoginBtn);

            add(formPanel);
        }

        private void handleUserLogin() {
            String username = tf.getText();
            String password = new String(pf.getPassword());
            try (Connection conn = DBConnection.getConnection()) {
                String query = "SELECT * FROM users WHERE username = ? AND password = ?";
                var ps = conn.prepareStatement(query);
                ps.setString(1, username);
                ps.setString(2, password);
                var rs = ps.executeQuery();
                if (rs.next()) {
                    loggedInUsername = username;
                    JOptionPane.showMessageDialog(this, "Login Successful!");
                    userDashboardPanel = createUserDashboard(loggedInUsername);
                    mainPanel.add(userDashboardPanel, "userDashboard");
                    cl.show(mainPanel, "userDashboard");
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid Credentials.");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database Error.");
            }
        }
    }

    class SignupPanel extends JPanel {
        JTextField tf;
        JPasswordField pf;

        public SignupPanel() {
            setLayout(new GridBagLayout());
            setOpaque(false);

            JPanel formPanel = createFormPanel(400, 250);

            JLabel title = createLabel("Sign Up", 22, 160, 10, 120, 30);
            JLabel l1 = createLabel("Username:", 14, 30, 60, 120, 25);
            tf = new JTextField();
            tf.setBounds(160, 60, 180, 25);
            JLabel l2 = createLabel("Password:", 14, 30, 100, 120, 25);
            pf = new JPasswordField();
            pf.setBounds(160, 100, 180, 25);

            JButton signupBtn = createButton("Sign Up", 50, 160, 120, 30, e -> handleSignup());
            signupBtn.setBackground(Color.YELLOW);
            JButton backBtn = createButton("Back to Login", 200, 160, 130, 30, e -> cl.show(mainPanel, "login"));
            backBtn.setBackground(Color.YELLOW);
            
            formPanel.add(title);
            formPanel.add(l1);
            formPanel.add(tf);
            formPanel.add(l2);
            formPanel.add(pf);
            formPanel.add(signupBtn);
            formPanel.add(backBtn);

            add(formPanel);
        }

        private void handleSignup() {
            String username = tf.getText();
            String password = new String(pf.getPassword());
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.");
                return;
            }
            try (Connection conn = DBConnection.getConnection()) {
                var checkPs = conn.prepareStatement("SELECT * FROM users WHERE username = ?");
                checkPs.setString(1, username);
                var rs = checkPs.executeQuery();
                if (rs.next()) {
                    JOptionPane.showMessageDialog(this, "User already exists.");
                } else {
                    var insertPs = conn.prepareStatement("INSERT INTO users(username, password, role) VALUES(?, ?, 'user')");
                    insertPs.setString(1, username);
                    insertPs.setString(2, password);
                    insertPs.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Signup Successful!");
                    cl.show(mainPanel, "login");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database Error.");
            }
        }
    }

    class AdminLoginPanel extends JPanel {
        JTextField tf;
        JPasswordField pf;

        public AdminLoginPanel() {
            setLayout(new GridBagLayout());
            setOpaque(false);

            JPanel formPanel = createFormPanel(400, 250);

            JLabel title = createLabel("Admin Login", 22, 140, 15, 140, 30);
            JLabel l1 = createLabel("Username:", 14, 30, 60, 100, 25);
            tf = new JTextField();
            tf.setBounds(150, 60, 200, 25);
            JLabel l2 = createLabel("Password:", 14, 30, 100, 100, 25);
            pf = new JPasswordField();
            pf.setBounds(150, 100, 200, 25);

            JButton loginBtn = createButton("Login", 60, 160, 120, 30, e -> handleAdminLogin());
            loginBtn.setBackground(Color.YELLOW);
            JButton backBtn = createButton("Back", 200, 160, 120, 30, e -> cl.show(mainPanel, "login"));
            backBtn.setBackground(Color.YELLOW);

            formPanel.add(title);
            formPanel.add(l1);
            formPanel.add(tf);
            formPanel.add(l2);
            formPanel.add(pf);
            formPanel.add(loginBtn);
            formPanel.add(backBtn);

            add(formPanel);
        }

        private void handleAdminLogin() {
            String username = tf.getText();
            String password = new String(pf.getPassword());
            if (username.equals("admin") && password.equals("admin123")) {
                JOptionPane.showMessageDialog(this, "Admin Login Successful!");
                cl.show(mainPanel, "adminDashboard");
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Admin Credentials.");
            }
        }
    }
    
    
    public JPanel createAdminDashboard() {

    	 class BackgroundPanel extends JPanel {
    	 private Image backgroundImage;

    	 public BackgroundPanel(String imagePath) {
    	 backgroundImage = new ImageIcon(imagePath).getImage();
    	 }

    	 @Override
    	 protected void paintComponent(Graphics g) {
    	 super.paintComponent(g);
    	 if (backgroundImage != null) {
    	 g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
    	 }
    	 }
    	 }

    	 BackgroundPanel outerPanel = new BackgroundPanel("C:/Javaproject/Lbms/img/lbms12.jpg");
    	 outerPanel.setLayout(new GridBagLayout());

    	 JPanel panel = new JPanel(null) {
    	 @Override
    	 protected void paintComponent(Graphics g) {
    	 Graphics2D g2d = (Graphics2D) g.create();
    	 g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    	 g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f)); 
    	 g2d.setColor(Color.black); 
    	 g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30); 
    	 g2d.dispose();
    	 super.paintComponent(g);
    	 }
    	 };
    	 panel.setOpaque(false);
    	 panel.setPreferredSize(new Dimension(580, 300));

    	 

    	 JButton logoutBtn = new JButton("Logout");
    	 logoutBtn.setBackground(Color.yellow);
    	 logoutBtn.setBounds(460, 10, 100, 25);
    	 logoutBtn.addActionListener(e -> cl.show(mainPanel, "login"));

    	 JLabel titleLabel = new JLabel("Admin Dashboard");
    	 titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
    	 titleLabel.setForeground(Color.WHITE);
    	 titleLabel.setBounds(180, 10, 200, 30);

    	 JLabel bookTitleLabel = new JLabel("Title:");
    	 bookTitleLabel.setBounds(30, 60, 80, 25);
    	 bookTitleLabel.setForeground(Color.WHITE);
    	 JTextField bookTitleField = new JTextField();
    	 bookTitleField.setBounds(100, 60, 150, 25);

    	 JLabel authorLabel = new JLabel("Author:");
    	 authorLabel.setBounds(30, 100, 80, 25);
    	 authorLabel.setForeground(Color.WHITE);
    	 JTextField authorField = new JTextField();
    	 authorField.setBounds(100, 100, 150, 25);

    	 JButton addBookBtn = new JButton("Add Book");
    	 addBookBtn.setBackground(Color.yellow);
    	 addBookBtn.setBounds(100, 140, 120, 30);

    	 DefaultTableModel tableModel = new DefaultTableModel(new String[] {
    	 "ID",
    	 "Title",
    	 "Author"
    	 }, 0);
    	 JTable bookTable = new JTable(tableModel);
    	 JScrollPane scrollPane = new JScrollPane(bookTable);
    	 scrollPane.setBounds(300, 60, 260, 150);

    	 JButton refreshBtn = new JButton("Refresh List");
    	 refreshBtn.setBackground(Color.black);
    	 refreshBtn.setForeground(Color.WHITE);
    	 refreshBtn.setBounds(300, 220, 120, 30);

    	 JButton deleteBtn = new JButton("Delete Book");
    	 deleteBtn.setBackground(Color.black);
    	 deleteBtn.setForeground(Color.WHITE);
    	 deleteBtn.setBounds(430, 220, 120, 30);

    	 JLabel userLabel = new JLabel("Issue to (User):");
    	 userLabel.setBounds(30, 190, 100, 25);
    	 userLabel.setForeground(Color.WHITE);
    	 JTextField userField = new JTextField();
    	 userField.setBounds(130, 190, 120, 25);
    	 JButton issueBtn = new JButton("Issue Book");
    	 issueBtn.setBackground(Color.white);
    	 issueBtn.setBounds(100, 230, 120, 30);

    	 addBookBtn.addActionListener(e -> {
    	 String title = bookTitleField.getText();
    	 String author = authorField.getText();
    	 if (title.isEmpty() || author.isEmpty()) {
    	 JOptionPane.showMessageDialog(panel, "Fill in all fields.");
    	 return;
    	 }
    	 try (Connection conn = DBConnection.getConnection()) {
    	 String query = "INSERT INTO books(title, author) VALUES (?, ?)";
    	 var ps = conn.prepareStatement(query);
    	 ps.setString(1, title);
    	 ps.setString(2, author);
    	 ps.executeUpdate();
    	 JOptionPane.showMessageDialog(panel, "Book added.");
    	 bookTitleField.setText("");
    	 authorField.setText("");
    	 } catch (Exception ex) {
    	 ex.printStackTrace();
    	 JOptionPane.showMessageDialog(panel, "Database Error.");
    	 }
    	 });

    	 refreshBtn.addActionListener(e -> {
    	 tableModel.setRowCount(0);
    	 try (Connection conn = DBConnection.getConnection()) {
    	 var rs = conn.prepareStatement("SELECT * FROM books").executeQuery();
    	 while (rs.next()) {
    	 tableModel.addRow(new Object[] {
    	 rs.getInt("id"), rs.getString("title"), rs.getString("author")
    	 });
    	 }
    	 } catch (Exception ex) {
    	 ex.printStackTrace();
    	 }
    	 });

    	 deleteBtn.addActionListener(e -> {
    	 int row = bookTable.getSelectedRow();
    	 if (row == -1) {
    	 JOptionPane.showMessageDialog(panel, "Select a book to delete.");
    	 return;
    	 }
    	 int bookId = (int) tableModel.getValueAt(row, 0);
    	 try (Connection conn = DBConnection.getConnection()) {
    	 var ps = conn.prepareStatement("DELETE FROM books WHERE id = ?");
    	 ps.setInt(1, bookId);
    	 ps.executeUpdate();
    	 JOptionPane.showMessageDialog(panel, "Book deleted.");
    	 tableModel.removeRow(row);
    	 } catch (Exception ex) {
    	 ex.printStackTrace();
    	 }
    	 });

    	 issueBtn.addActionListener(e -> {
    	 int row = bookTable.getSelectedRow();
    	 String username = userField.getText().trim();
    	 if (row == -1 || username.isEmpty()) {
    	 JOptionPane.showMessageDialog(panel, "Select a book and enter username.");
    	 return;
    	 }
    	 int bookId = (int) tableModel.getValueAt(row, 0);
    	 try (Connection conn = DBConnection.getConnection()) {
    	 var userCheck = conn.prepareStatement("SELECT * FROM users WHERE username = ?");
    	 userCheck.setString(1, username);
    	 var rsUser = userCheck.executeQuery();
    	 if (!rsUser.next()) {
    	 JOptionPane.showMessageDialog(panel, "User does not exist.");
    	 return;
    	 }

    	 var ps = conn.prepareStatement(
    	 "INSERT INTO issued_books(book_id, username, issue_date) VALUES (?, ?, NOW())");
    	 ps.setInt(1, bookId);
    	 ps.setString(2, username);
    	 ps.executeUpdate();
    	 JOptionPane.showMessageDialog(panel, "Book issued.");
    	 userField.setText("");
    	 } catch (Exception ex) {
    	 ex.printStackTrace();
    	 JOptionPane.showMessageDialog(panel, "Database Error." + ex.getMessage());
    	 }
    	 });

    	 
    	 panel.add(titleLabel);
    	 panel.add(bookTitleLabel);
    	 panel.add(bookTitleField);
    	 panel.add(authorLabel);
    	 panel.add(authorField);
    	 panel.add(addBookBtn);
    	 panel.add(scrollPane);
    	 panel.add(refreshBtn);
    	 panel.add(deleteBtn);
    	 panel.add(userLabel);
    	 panel.add(userField);
    	 panel.add(issueBtn);
    	 panel.add(logoutBtn);

    	 outerPanel.add(panel); 
    	 return outerPanel;
    	 }

    private JPanel createUserDashboard(String username) {

        BackgroundPanel outerPanel = new BackgroundPanel("C:/Javaproject/Lbms/img/lbms12.jpg");
        outerPanel.setLayout(new GridBagLayout());

        JPanel panel = createFormPanel(500, 450);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBackground(Color.yellow);
        logoutBtn.setBounds(370, 10, 100, 25);
        logoutBtn.addActionListener(e -> cl.show(mainPanel, "login"));

        JLabel titleLabel = new JLabel("User Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setBounds(150, 10, 200, 30);
        titleLabel.setForeground(Color.WHITE);

        JLabel searchLabel = new JLabel("Search Book(title):");
        searchLabel.setBounds(50, 60, 100, 25);
        searchLabel.setForeground(Color.WHITE);

        JTextField searchField = new JTextField();
        searchField.setBounds(160, 60, 150, 25);

        JButton searchButton = new JButton("Search");
        searchButton.setBackground(Color.yellow);
        searchButton.setBounds(320, 60, 100, 25);

        DefaultListModel<String> bookListModel = new DefaultListModel<>();
        JList<String> bookList = new JList<>(bookListModel);
        JScrollPane scroll = new JScrollPane(bookList);
        scroll.setBounds(50, 110, 400, 50);

        JButton borrowButton = new JButton("Borrow");
        borrowButton.setBackground(Color.yellow);
        borrowButton.setBounds(200, 170, 100, 25);

        JLabel borrowedLabel = new JLabel("Your Borrowed Books:");
        borrowedLabel.setBounds(50, 210, 200, 25);
        borrowedLabel.setForeground(Color.WHITE);

        DefaultListModel<String> borrowedListModel = new DefaultListModel<>();
        JList<String> borrowedList = new JList<>(borrowedListModel);
        JScrollPane borrowedScroll = new JScrollPane(borrowedList);
        borrowedScroll.setBounds(50, 240, 400, 100);

        searchButton.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            if (keyword.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Enter book title.");
                return;
            }
            try (Connection conn = DBConnection.getConnection()) {
                String query = "SELECT * FROM books WHERE title LIKE ?";
                var ps = conn.prepareStatement(query);
                ps.setString(1, "%" + keyword + "%");
                var rs = ps.executeQuery();

                bookListModel.clear();
                while (rs.next()) {
                    bookListModel.addElement(rs.getInt("id") + " - " + rs.getString("title") + " by " + rs.getString("author"));
                }
                if (bookListModel.isEmpty()) {
                    bookListModel.addElement("No books found.");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(panel, "Database Error.");
            }
        });

        borrowButton.addActionListener(e -> {
            String selected = bookList.getSelectedValue();
            if (selected == null || selected.startsWith("No books")) {
                JOptionPane.showMessageDialog(panel, "Select a valid book to borrow.");
                return;
            }

            int bookId = Integer.parseInt(selected.split(" - ")[0]);

            try (Connection conn = DBConnection.getConnection()) {
                var bookPs = conn.prepareStatement("SELECT title, author FROM books WHERE id = ?");
                bookPs.setInt(1, bookId);
                var bookRs = bookPs.executeQuery();

                if (bookRs.next()) {
                    String title = bookRs.getString("title");
                    String author = bookRs.getString("author");

                    var checkPs = conn.prepareStatement(
                        "SELECT ib.* FROM issued_books ib JOIN books b ON ib.book_id = b.id WHERE ib.username = ? AND b.title = ? AND b.author = ?");
                    checkPs.setString(1, username);
                    checkPs.setString(2, title);
                    checkPs.setString(3, author);
                    var checkRs = checkPs.executeQuery();

                    if (checkRs.next()) {
                        JOptionPane.showMessageDialog(panel, "You have already borrowed this book.");
                        return;
                    }

                    var insertPs = conn.prepareStatement(
                        "INSERT INTO issued_books(book_id, username, issue_date) VALUES (?, ?, NOW())");
                    insertPs.setInt(1, bookId);
                    insertPs.setString(2, username);
                    insertPs.executeUpdate();
                    JOptionPane.showMessageDialog(panel, "Book borrowed successfully!");
                    loadBorrowedBooks(borrowedListModel, username);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(panel, "Database Error.");
            }
        });

        panel.add(titleLabel);
        panel.add(searchLabel);
        panel.add(searchField);
        panel.add(searchButton);
        panel.add(scroll);
        panel.add(borrowButton);
        panel.add(borrowedLabel);
        panel.add(borrowedScroll);
        panel.add(logoutBtn);

        outerPanel.add(panel);
        loadBorrowedBooks(borrowedListModel, username);

        return outerPanel;
    }

    private void loadBorrowedBooks(DefaultListModel<String> model, String username) {
        model.clear();
        try (Connection conn = DBConnection.getConnection()) {
            var ps = conn.prepareStatement(
                "SELECT b.title, b.author FROM issued_books ib JOIN books b ON ib.book_id = b.id WHERE ib.username = ?");
            ps.setString(1, username);
            var rs = ps.executeQuery();
            while (rs.next()) {
                model.addElement(rs.getString("title") + " by " + rs.getString("author"));
            }
            if (model.isEmpty()) {
                model.addElement("No books borrowed.");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private JPanel createFormPanel(int width, int height) {
        JPanel formPanel = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
                g2d.setColor(Color.black);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        formPanel.setOpaque(false);
        formPanel.setPreferredSize(new Dimension(width, height));
        return formPanel;
    }

    private JLabel createLabel(String text, int fontSize, int x, int y, int width, int height) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, fontSize));
        label.setForeground(Color.WHITE);
        label.setBounds(x, y, width, height);
        return label;
    }

    private JButton createButton(String text, int x, int y, int width, int height, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text);
        btn.setBounds(x, y, width, height);
        btn.addActionListener(action);
        return btn;
    }

    static class DBConnection {
        private static final String URL = "jdbc:mysql://localhost:3306/lbms";
        private static final String USER = "root";
        private static final String PASS = "vk123@#$";

        public static Connection getConnection() throws SQLException {
            return DriverManager.getConnection(URL, USER, PASS);
        }
    }

    public static void main(String[] args) {
        new LibraryManagementSystem1();
    }
}
