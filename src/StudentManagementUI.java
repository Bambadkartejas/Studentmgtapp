import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Comparator;
import java.util.List;

public class StudentManagementUI extends JFrame {
    private static final Color PRIMARY_BLUE = new Color(29, 78, 216);
    private static final Color PRIMARY_BLUE_HOVER = new Color(30, 64, 175);
    private static final Color DANGER_RED = new Color(220, 38, 38);
    private static final Color DANGER_RED_HOVER = new Color(185, 28, 28);
    private static final Color NEUTRAL_BG = new Color(241, 245, 249);
    private static final Color NEUTRAL_BTN = new Color(226, 232, 240);
    private static final Color NEUTRAL_BTN_HOVER = new Color(203, 213, 225);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(203, 213, 225);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(71, 85, 105);
    private static final Color TABLE_STRIPE = new Color(248, 250, 252);
    private static final Color TABLE_SELECTION = new Color(219, 234, 254);

    private static final Font FONT_FAMILY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.PLAIN, 12);

    private final StudentManager manager;
    private final JTextField idField;
    private final JTextField nameField;
    private final JTextField courseField;
    private final JTextField searchField;
    private final DefaultTableModel tableModel;
    private final JTable studentTable;
    private final JLabel countBadge;
    private final JLabel statusLabel;

    public StudentManagementUI(StudentManager manager) {
        this.manager = manager;

        setTitle("Student Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 560);
        setMinimumSize(new Dimension(720, 460));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(NEUTRAL_BG);
        setContentPane(root);

        // Header banner
        countBadge = new JLabel("0 Students", SwingConstants.CENTER);
        root.add(buildHeader(), BorderLayout.NORTH);

        // Main content area
        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(0, 16, 0, 16));

        // Add Student form card
        idField = createStyledTextField(10);
        nameField = createStyledTextField(16);
        courseField = createStyledTextField(16);
        content.add(buildAddFormCard(), BorderLayout.NORTH);

        // Table + Search card
        searchField = createStyledTextField(18);
        tableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Course"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Integer.class : String.class;
            }
        };
        studentTable = new JTable(tableModel);
        content.add(buildTableCard(), BorderLayout.CENTER);

        root.add(content, BorderLayout.CENTER);

        // Status bar
        statusLabel = new JLabel("Ready — enter student details above to add a record.");
        root.add(buildStatusBar(), BorderLayout.SOUTH);

        // Live search filtering
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                applySearch(false);
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                applySearch(false);
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                applySearch(false);
            }
        });

        refreshTable(manager.getAllStudents());
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PRIMARY_BLUE);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Student Management System");
        title.setFont(FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Add, view, search and delete student records");
        subtitle.setFont(FONT_SUBTITLE);
        subtitle.setForeground(new Color(219, 234, 254));

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(2));
        titleBox.add(subtitle);

        countBadge.setFont(FONT_BOLD);
        countBadge.setForeground(PRIMARY_BLUE);
        countBadge.setOpaque(true);
        countBadge.setBackground(Color.WHITE);
        countBadge.setBorder(new EmptyBorder(6, 14, 6, 14));

        JPanel badgeWrapper = new JPanel(new GridBagLayout());
        badgeWrapper.setOpaque(false);
        badgeWrapper.add(countBadge);

        header.add(titleBox, BorderLayout.WEST);
        header.add(badgeWrapper, BorderLayout.EAST);
        return header;
    }

    private JPanel buildAddFormCard() {
        JPanel card = createCardPanel();
        card.setLayout(new BorderLayout(0, 8));

        JLabel heading = new JLabel("Add New Student");
        heading.setFont(FONT_BOLD);
        heading.setForeground(TEXT_DARK);
        card.add(heading, BorderLayout.NORTH);

        JPanel fieldsRow = new JPanel(new GridBagLayout());
        fieldsRow.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 0, 2, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridy = 0;

        gbc.gridx = 0;
        gbc.weightx = 0;
        fieldsRow.add(createFieldLabel("ID:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.25;
        fieldsRow.add(idField, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        fieldsRow.add(createFieldLabel("Name:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 0.4;
        fieldsRow.add(nameField, gbc);

        gbc.gridx = 4;
        gbc.weightx = 0;
        fieldsRow.add(createFieldLabel("Course:"), gbc);

        gbc.gridx = 5;
        gbc.weightx = 0.35;
        fieldsRow.add(courseField, gbc);

        JButton addButton = createRoundedButton("Add Student", PRIMARY_BLUE, PRIMARY_BLUE_HOVER, Color.WHITE);
        addButton.addActionListener(e -> handleAddStudent());
        gbc.gridx = 6;
        gbc.weightx = 0;
        gbc.insets = new Insets(2, 2, 2, 6);
        fieldsRow.add(addButton, gbc);

        JButton clearButton = createRoundedButton("Clear", NEUTRAL_BTN, NEUTRAL_BTN_HOVER, TEXT_DARK);
        clearButton.addActionListener(e -> clearForm());
        gbc.gridx = 7;
        gbc.insets = new Insets(2, 0, 2, 0);
        fieldsRow.add(clearButton, gbc);

        // Press Enter in any form field to add the student
        idField.addActionListener(e -> nameField.requestFocusInWindow());
        nameField.addActionListener(e -> courseField.requestFocusInWindow());
        courseField.addActionListener(e -> handleAddStudent());

        card.add(fieldsRow, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildTableCard() {
        JPanel card = createCardPanel();
        card.setLayout(new BorderLayout(0, 10));

        // Toolbar row: search + actions
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        JLabel searchLabel = createFieldLabel("Search (ID / Name / Course):");
        searchPanel.add(searchLabel);
        searchField.setPreferredSize(new Dimension(220, 32));
        searchField.addActionListener(e -> applySearch(true));
        searchPanel.add(searchField);

        JButton searchButton = createRoundedButton("Search", PRIMARY_BLUE, PRIMARY_BLUE_HOVER, Color.WHITE);
        searchButton.addActionListener(e -> applySearch(true));
        searchPanel.add(searchButton);

        JButton showAllButton = createRoundedButton("View All", NEUTRAL_BTN, NEUTRAL_BTN_HOVER, TEXT_DARK);
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            refreshTable(manager.getAllStudents());
            setStatus("Showing all " + manager.count() + " student record(s).", false);
        });
        searchPanel.add(showAllButton);

        JButton deleteButton = createRoundedButton("Delete Selected", DANGER_RED, DANGER_RED_HOVER, Color.WHITE);
        deleteButton.addActionListener(e -> handleDeleteSelected());

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(deleteButton);

        toolbar.add(searchPanel, BorderLayout.WEST);
        toolbar.add(rightPanel, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        // Configure JTable
        studentTable.setFont(FONT_FAMILY);
        studentTable.setRowHeight(30);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.setShowHorizontalLines(true);
        studentTable.setShowVerticalLines(false);
        studentTable.setGridColor(new Color(226, 232, 240));
        studentTable.setFillsViewportHeight(true);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(tableModel);
        sorter.setComparator(0, Comparator.comparingInt(a -> (Integer) a));
        studentTable.setRowSorter(sorter);

        JTableHeader header = studentTable.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(TEXT_DARK);
        header.setPreferredSize(new Dimension(0, 34));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (isSelected) {
                    c.setBackground(TABLE_SELECTION);
                    c.setForeground(TEXT_DARK);
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_STRIPE);
                    c.setForeground(TEXT_DARK);
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(column == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);
                return c;
            }
        };
        for (int i = 0; i < studentTable.getColumnCount(); i++) {
            studentTable.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
        studentTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        studentTable.getColumnModel().getColumn(0).setMaxWidth(120);
        studentTable.getColumnModel().getColumn(1).setPreferredWidth(280);
        studentTable.getColumnModel().getColumn(2).setPreferredWidth(280);

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(new LineBorder(BORDER_COLOR, 1));
        scrollPane.getViewport().setBackground(Color.WHITE);
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COLOR),
                new EmptyBorder(8, 20, 8, 20)
        ));
        statusLabel.setFont(FONT_SUBTITLE);
        statusLabel.setForeground(TEXT_MUTED);
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    private void handleAddStudent() {
        String idText = idField.getText().trim();
        String name = nameField.getText().trim();
        String course = courseField.getText().trim();

        int id;
        try {
            id = Integer.parseInt(idText);
            if (id <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            showWarning("Please enter a valid positive numeric Student ID.");
            idField.requestFocusInWindow();
            return;
        }

        if (manager.findById(id) != null) {
            showWarning("A student with ID " + id + " already exists.");
            idField.requestFocusInWindow();
            idField.selectAll();
            return;
        }

        if (name.isEmpty()) {
            showWarning("Please enter the student's name.");
            nameField.requestFocusInWindow();
            return;
        }

        if (course.isEmpty()) {
            showWarning("Please enter the student's course.");
            courseField.requestFocusInWindow();
            return;
        }

        Student student = new Student(id, name, course);
        manager.addStudent(student);
        clearForm();
        searchField.setText("");
        refreshTable(manager.getAllStudents());
        setStatus("Added student: ID " + student.getId() + " — " + student.getName() + " (" + student.getCourse() + ").", false);
        idField.requestFocusInWindow();
    }

    private void handleDeleteSelected() {
        int viewRow = studentTable.getSelectedRow();
        if (viewRow < 0) {
            showWarning("Please select a student row in the table to delete.");
            return;
        }

        int modelRow = studentTable.convertRowIndexToModel(viewRow);
        int id = (Integer) tableModel.getValueAt(modelRow, 0);
        String name = (String) tableModel.getValueAt(modelRow, 1);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete student ID " + id + " (" + name + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        Student removed = manager.deleteById(id);
        if (removed != null) {
            applySearch(false);
            setStatus("Deleted student: ID " + removed.getId() + " — " + removed.getName() + ".", false);
        } else {
            setStatus("Student ID " + id + " was not found.", true);
        }
    }

    private void applySearch(boolean reportEmpty) {
        String query = searchField.getText().trim();
        List<Student> results = manager.search(query);
        refreshTable(results);

        if (query.isEmpty()) {
            setStatus("Showing all " + manager.count() + " student record(s).", false);
        } else if (results.isEmpty()) {
            setStatus("No students found matching \"" + query + "\".", true);
            if (reportEmpty) {
                JOptionPane.showMessageDialog(
                        this,
                        "No students found matching \"" + query + "\".",
                        "Search Results",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } else {
            setStatus("Found " + results.size() + " matching student(s) for \"" + query + "\".", false);
        }
    }

    private void refreshTable(List<Student> students) {
        tableModel.setRowCount(0);
        for (Student s : students) {
            tableModel.addRow(new Object[]{s.getId(), s.getName(), s.getCourse()});
        }
        int total = manager.count();
        countBadge.setText(total + (total == 1 ? " Student" : " Students"));
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        courseField.setText("");
    }

    private void showWarning(String message) {
        setStatus(message, true);
        JOptionPane.showMessageDialog(this, message, "Input Validation", JOptionPane.WARNING_MESSAGE);
    }

    private void setStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setForeground(isError ? DANGER_RED : TEXT_MUTED);
    }

    private static JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(12, 14, 12, 14)
        ));
        return card;
    }

    private static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_BOLD);
        label.setForeground(TEXT_MUTED);
        return label;
    }

    private static JTextField createStyledTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(FONT_FAMILY);
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 32));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(4, 8, 4, 8)
        ));
        return field;
    }

    private static JButton createRoundedButton(String text, Color bg, Color hoverBg, Color fg) {
        JButton button = new JButton(text) {
            private Color currentBg = bg;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        currentBg = hoverBg;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        currentBg = bg;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? hoverBg.darker() : currentBg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(FONT_BOLD);
        button.setForeground(fg);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(7, 14, 7, 14));
        return button;
    }
}
