package com.chuka.gradesystem.gui;

import com.chuka.gradesystem.model.Student;
import com.chuka.gradesystem.service.DataManager;
import com.chuka.gradesystem.util.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * StudentPanel - Modern Student Management Interface with FlatLaf Styling
 * 
 * Features:
 * - Premium FlatLaf (FlatLightLaf) styling
 * - Rounded text fields and buttons
 * - Modern table with alternating row colors
 * - Card-style form sections with soft borders
 * - Professional spacing and typography
 * - Preserved business logic and functionality
 * 
 * @author Charles David
 * @course ACSC 223 - Object Oriented Programming (Java 1)
 */
public class StudentPanel extends JPanel {
    private DataManager dataManager;
    
    // Table components
    private JTable studentTable;
    private DefaultTableModel tableModel;
    
    // Form components
    private JTextField idField, nameField, emailField, phoneField, studentIdField, searchField;
    private JComboBox<String> departmentCombo;
    private JSpinner yearSpinner;
    
    // Buttons
    private JButton addButton, updateButton, deleteButton, clearButton, viewButton, refreshButton;
    
    // Status label
    private JLabel statusLabel;
    
    // Colors for consistent styling (FlatLaf compatible)
    private final Color CARD_BACKGROUND = UIManager.getColor("Panel.background");
    private final Color ACCENT_COLOR = new Color(41, 128, 185); // Modern blue
    private final Color SUCCESS_COLOR = new Color(39, 174, 96);  // Green
    private final Color WARNING_COLOR = new Color(230, 126, 34); // Orange
    private final Color DANGER_COLOR = new Color(231, 76, 60);   // Red
    
    public StudentPanel(DataManager dataManager) {
        this.dataManager = dataManager;
        setupFlatLafStyling();
        initializeUI();
        refreshData();
    }
    
    /**
     * Setup FlatLaf custom styling before creating components
     */
    private void setupFlatLafStyling() {
        // Apply custom FlatLaf styling [citation:6]
        UIManager.put("Component.arc", 8); // Rounded corners for components
        UIManager.put("TextComponent.arc", 6); // Rounded text fields [citation:6]
        UIManager.put("Button.arc", 8); // Rounded buttons
        UIManager.put("ScrollBar.width", 12); // Thinner scroll bars [citation:6]
        UIManager.put("ScrollBar.thumbArc", 6); // Rounded scroll bar thumb
        UIManager.put("Table.showHorizontalLines", false); // Clean table look [citation:1]
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.alternateRowColor", new Color(248, 248, 248)); // Alternate rows
        UIManager.put("Table.selectionBackground", new Color(220, 235, 252)); // Selection color
        UIManager.put("Table.rowHeight", 36); // Taller rows for better readability [citation:1]
        UIManager.put("Component.focusWidth", 1); // Thinner focus border [citation:6]
        UIManager.put("TitlePane.unifiedBackground", true);
    }
    
    private void initializeUI() {
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        
        // Create main container with proper spacing
        JPanel mainContainer = new JPanel(new BorderLayout(20, 20));
        
        // Add header with search
        mainContainer.add(createHeaderPanel(), BorderLayout.NORTH);
        
        // Add content area (table + form)
        mainContainer.add(createContentPanel(), BorderLayout.CENTER);
        
        // Add status bar
        mainContainer.add(createStatusBar(), BorderLayout.SOUTH);
        
        add(mainContainer);
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout(20, 0));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        
        // Title
        JLabel titleLabel = new JLabel("Student Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(33, 33, 33));
        
        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        searchPanel.setOpaque(false);
        
        // Search field with icon
        JPanel searchContainer = new JPanel(new BorderLayout(8, 0));
        searchContainer.setBackground(Color.WHITE);
        searchContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(0, 12, 0, 12)
        ));
        
        JLabel searchIcon = new JLabel("🔍");
        searchField = new JTextField(24);
        styleTextField(searchField);
        searchField.putClientProperty("JTextField.placeholderText", "Search students...");
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterStudents(searchField.getText());
            }
        });
        
        searchContainer.add(searchIcon, BorderLayout.WEST);
        searchContainer.add(searchField, BorderLayout.CENTER);
        
        // Refresh button
        refreshButton = new JButton("Refresh");
        styleButton(refreshButton, ACCENT_COLOR);
        refreshButton.addActionListener(e -> refreshData());
        
        searchPanel.add(searchContainer);
        searchPanel.add(Box.createHorizontalStrut(12));
        searchPanel.add(refreshButton);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(searchPanel, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    private JPanel createContentPanel() {
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 0, 0, 20);
        
        // Table panel (takes 60% width)
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.6;
        contentPanel.add(createTablePanel(), gbc);
        
        // Form panel (takes 40% width)
        gbc.gridx = 1;
        gbc.weightx = 0.4;
        gbc.insets = new Insets(0, 0, 0, 0);
        contentPanel.add(createFormPanel(), gbc);
        
        return contentPanel;
    }
    
    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(12, new Color(240, 240, 240)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Table title
        JLabel tableTitle = new JLabel("Student Records");
        tableTitle.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 18));
        tableTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        
        // Create table
        String[] columns = {"Student ID", "Name", "Email", "Phone", "Department", "Year", "GPA"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 5) return Integer.class;
                if (columnIndex == 6) return Double.class;
                return String.class;
            }
        };
        
        studentTable = new JTable(tableModel);
        styleTable(studentTable);
        
        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        tablePanel.add(tableTitle, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        return tablePanel;
    }
    
    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(12, new Color(240, 240, 240)),
            BorderFactory.createEmptyBorder(24, 24, 24, 24)
        ));
        
        // Form title
        JLabel formTitle = new JLabel("Student Information");
        formTitle.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 18));
        formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        formTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Form fields
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setBackground(Color.WHITE);
        fieldsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 0, 8, 16);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        
        int row = 0;
        
        // ID Field
        gbc.gridx = 0; gbc.gridy = row;
        fieldsPanel.add(createFieldLabel("ID *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        idField = new JTextField();
        styleTextField(idField);
        fieldsPanel.add(idField, gbc);
        
        // Student ID Field
        gbc.gridx = 0; gbc.gridy = ++row; gbc.weightx = 0;
        fieldsPanel.add(createFieldLabel("Student ID *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        studentIdField = new JTextField();
        styleTextField(studentIdField);
        fieldsPanel.add(studentIdField, gbc);
        
        // Name Field
        gbc.gridx = 0; gbc.gridy = ++row; gbc.weightx = 0;
        fieldsPanel.add(createFieldLabel("Full Name *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        nameField = new JTextField();
        styleTextField(nameField);
        fieldsPanel.add(nameField, gbc);
        
        // Email Field
        gbc.gridx = 0; gbc.gridy = ++row; gbc.weightx = 0;
        fieldsPanel.add(createFieldLabel("Email *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        emailField = new JTextField();
        styleTextField(emailField);
        fieldsPanel.add(emailField, gbc);
        
        // Phone Field
        gbc.gridx = 0; gbc.gridy = ++row; gbc.weightx = 0;
        fieldsPanel.add(createFieldLabel("Phone *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        phoneField = new JTextField();
        styleTextField(phoneField);
        fieldsPanel.add(phoneField, gbc);
        
        // Department Combo
        gbc.gridx = 0; gbc.gridy = ++row; gbc.weightx = 0;
        fieldsPanel.add(createFieldLabel("Department *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        departmentCombo = new JComboBox<>(Constants.DEPARTMENTS);
        styleComboBox(departmentCombo);
        fieldsPanel.add(departmentCombo, gbc);
        
        // Year Spinner
        gbc.gridx = 0; gbc.gridy = ++row; gbc.weightx = 0;
        fieldsPanel.add(createFieldLabel("Year of Study *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        yearSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 6, 1));
        styleSpinner(yearSpinner);
        fieldsPanel.add(yearSpinner, gbc);
        
        // Action buttons
        JPanel buttonPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(24, 0, 0, 0));
        
        addButton = new JButton("Add");
        styleButton(addButton, SUCCESS_COLOR);
        addButton.addActionListener(e -> addStudent());
        
        updateButton = new JButton("Update");
        styleButton(updateButton, ACCENT_COLOR);
        updateButton.addActionListener(e -> updateStudent());
        updateButton.setEnabled(false);
        
        deleteButton = new JButton("Delete");
        styleButton(deleteButton, DANGER_COLOR);
        deleteButton.addActionListener(e -> deleteStudent());
        deleteButton.setEnabled(false);
        
        clearButton = new JButton("Clear");
        styleButton(clearButton, WARNING_COLOR);
        clearButton.addActionListener(e -> clearForm());
        
        viewButton = new JButton("View");
        styleButton(viewButton, new Color(155, 89, 182));
        viewButton.addActionListener(e -> viewStudentDetails());
        viewButton.setEnabled(false);
        
        JButton exportButton = new JButton("Export");
        styleButton(exportButton, new Color(52, 152, 219));
        
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(exportButton);
        
        // Add double-click listener to table
        studentTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    loadSelectedStudent();
                }
            }
        });
        
        // Add selection listener
        studentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && studentTable.getSelectedRow() != -1) {
                loadSelectedStudent();
            }
        });
        
        // Assemble form panel
        formPanel.add(formTitle);
        formPanel.add(fieldsPanel);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(buttonPanel);
        
        return formPanel;
    }
    
    private JPanel createStatusBar() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(1, 0, 0, 0, new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(12, 0, 12, 0)
        ));
        
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(100, 100, 100));
        
        JLabel studentCount = new JLabel("0 students");
        studentCount.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        studentCount.setForeground(new Color(100, 100, 100));
        
        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(studentCount, BorderLayout.EAST);
        
        return statusPanel;
    }
    
    // ========== STYLING HELPER METHODS ==========
    
    /**
     * Styles a button with modern FlatLaf appearance [citation:6]
     */
    private void styleButton(JButton button, Color backgroundColor) {
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        button.setBackground(backgroundColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            Color originalColor = backgroundColor;
            
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(originalColor.brighter());
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(originalColor);
            }
        });
    }
    
    /**
     * Styles a text field with modern FlatLaf appearance [citation:5]
     */
    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        field.setBackground(Color.WHITE);
        
        // Add focus listener for better UX
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(ACCENT_COLOR, 1),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)
                ));
            }
        });
    }
    
    /**
     * Styles a table with modern FlatLaf appearance [citation:1]
     */
    private void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Style header [citation:9]
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
        header.setBackground(new Color(248, 248, 248));
        header.setForeground(new Color(66, 66, 66));
        header.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        header.setReorderingAllowed(false);
        
        // Custom renderer for better appearance
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                // Alternate row colors
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 248, 248));
                }
                
                // Center align numeric columns
                if (column == 5 || column == 6) {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                }
                
                // Style GPA column
                if (column == 6 && value instanceof Double) {
                    double gpa = (Double) value;
                    if (gpa >= 3.5) {
                        c.setForeground(SUCCESS_COLOR);
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else if (gpa < 2.0) {
                        c.setForeground(DANGER_COLOR);
                    }
                }
                
                // Padding
                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                
                return c;
            }
        });
    }
    
    private void styleComboBox(JComboBox<String> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setBackground(Color.WHITE);
        combo.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }
    
    private void styleSpinner(JSpinner spinner) {
        spinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        JSpinner.DefaultEditor editor = (JSpinner.DefaultEditor) spinner.getEditor();
        editor.getTextField().setFont(new Font("Segoe UI", Font.PLAIN, 13));
        editor.getTextField().setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        editor.getTextField().setBackground(Color.WHITE);
    }
    
    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(new Color(66, 66, 66));
        return label;
    }
    
    // ========== BUSINESS LOGIC (PRESERVED) ==========
    
    public void refreshData() {
        tableModel.setRowCount(0);
        List<Student> students = dataManager.loadAllStudents();
        
        for (Student student : students) {
            Object[] row = {
                student.getStudentId(),
                student.getName(),
                student.getEmail(),
                student.getPhone(),
                student.getDepartment(),
                student.getYearOfStudy(),
                student.calculateGPA()
            };
            tableModel.addRow(row);
        }
        
        statusLabel.setText("Loaded " + students.size() + " students");
        clearForm();
    }
    
    private void filterStudents(String query) {
        if (query.trim().isEmpty()) {
            refreshData();
            return;
        }
        
        tableModel.setRowCount(0);
        List<Student> students = dataManager.loadAllStudents();
        
        for (Student student : students) {
            if (student.getName().toLowerCase().contains(query.toLowerCase()) ||
                student.getStudentId().toLowerCase().contains(query.toLowerCase()) ||
                student.getEmail().toLowerCase().contains(query.toLowerCase())) {
                
                Object[] row = {
                    student.getStudentId(),
                    student.getName(),
                    student.getEmail(),
                    student.getPhone(),
                    student.getDepartment(),
                    student.getYearOfStudy(),
                    student.calculateGPA()
                };
                tableModel.addRow(row);
            }
        }
        
        statusLabel.setText("Found " + tableModel.getRowCount() + " students");
    }
    
    private void addStudent() {
        if (!validateForm()) {
            return;
        }
        
        Student student = new Student(
            idField.getText().trim(),
            nameField.getText().trim(),
            emailField.getText().trim(),
            phoneField.getText().trim(),
            studentIdField.getText().trim(),
            (String) departmentCombo.getSelectedItem(),
            (Integer) yearSpinner.getValue()
        );
        
        if (dataManager.saveStudent(student)) {
            showSuccessMessage("Student added successfully!");
            refreshData();
            clearForm();
        } else {
            showErrorDialog("Failed to add student!");
        }
    }
    
    private void updateStudent() {
        if (!validateForm()) {
            return;
        }
        
        Student student = dataManager.findStudentById(studentIdField.getText().trim());
        if (student == null) {
            showErrorDialog("Student not found!");
            return;
        }
        
        student.setId(idField.getText().trim());
        student.setName(nameField.getText().trim());
        student.setEmail(emailField.getText().trim());
        student.setPhone(phoneField.getText().trim());
        student.setDepartment((String) departmentCombo.getSelectedItem());
        student.setYearOfStudy((Integer) yearSpinner.getValue());
        
        if (dataManager.updateStudent(student)) {
            showSuccessMessage("Student updated successfully!");
            refreshData();
            clearForm();
        } else {
            showErrorDialog("Failed to update student!");
        }
    }
    
    private void deleteStudent() {
        int selectedRow = studentTable.getSelectedRow();
        
        if (selectedRow == -1) {
            showErrorDialog("Please select a student to delete!");
            return;
        }
        
        String studentId = (String) tableModel.getValueAt(selectedRow, 0);
        String studentName = (String) tableModel.getValueAt(selectedRow, 1);
        
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete student:\n" + studentName + " (" + studentId + ")?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = dataManager.deleteStudent(studentId);
            
            if (success) {
                showSuccessMessage("Student deleted successfully!");
                refreshData();
                clearForm();
            } else {
                showErrorDialog("Failed to delete student!");
            }
        }
    }
    
    private void viewStudentDetails() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            showErrorDialog("Please select a student to view details!");
            return;
        }
        
        String studentId = (String) tableModel.getValueAt(selectedRow, 0);
        Student student = dataManager.findStudentById(studentId);
        
        if (student != null) {
            JOptionPane.showMessageDialog(this, student.getDetails(), 
                "Student Details", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void loadSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            return;
        }
        
        String studentId = (String) tableModel.getValueAt(selectedRow, 0);
        Student student = dataManager.findStudentById(studentId);
        
        if (student != null) {
            idField.setText(student.getId());
            studentIdField.setText(student.getStudentId());
            nameField.setText(student.getName());
            emailField.setText(student.getEmail());
            phoneField.setText(student.getPhone());
            departmentCombo.setSelectedItem(student.getDepartment());
            yearSpinner.setValue(student.getYearOfStudy());
            
            updateButton.setEnabled(true);
            deleteButton.setEnabled(true);
            viewButton.setEnabled(true);
            addButton.setEnabled(false);
        }
    }
    
    private void clearForm() {
        idField.setText("");
        studentIdField.setText("");
        nameField.setText("");
        emailField.setText("");
        phoneField.setText("");
        departmentCombo.setSelectedIndex(0);
        yearSpinner.setValue(1);
        
        studentTable.clearSelection();
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        viewButton.setEnabled(false);
        addButton.setEnabled(true);
        
        statusLabel.setText("Ready");
    }
    
    private boolean validateForm() {
        if (ValidationUtil.isEmpty(idField.getText())) {
            showValidationError("Please enter ID!");
            idField.requestFocus();
            return false;
        }
        
        if (!ValidationUtil.isValidStudentId(studentIdField.getText())) {
            showValidationError("Invalid Student ID format!");
            studentIdField.requestFocus();
            return false;
        }
        
        if (!ValidationUtil.isValidName(nameField.getText())) {
            showValidationError("Invalid name!");
            nameField.requestFocus();
            return false;
        }
        
        if (!ValidationUtil.isValidEmail(emailField.getText())) {
            showValidationError("Invalid email address!");
            emailField.requestFocus();
            return false;
        }
        
        if (!ValidationUtil.isValidPhone(phoneField.getText())) {
            showValidationError("Invalid phone number!");
            phoneField.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, message,
            "Validation Error", JOptionPane.ERROR_MESSAGE);
        statusLabel.setText("Error: " + message);
    }
    
    private void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(this, message,
            "Success", JOptionPane.INFORMATION_MESSAGE);
        statusLabel.setText("Success: " + message);
    }
    
    private void showErrorDialog(String message) {
        JOptionPane.showMessageDialog(this, message,
            "Error", JOptionPane.ERROR_MESSAGE);
        statusLabel.setText("Error: " + message);
    }
    
    /**
     * Custom rounded border for card-style panels
     */
    private static class RoundBorder extends AbstractBorder {
        private final int radius;
        private final Color color;
        
        public RoundBorder(int radius, Color color) {
            this.radius = radius;
            this.color = color;
        }
        
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.drawRoundRect(x, y, width - 1, height - 1, radius, radius);
            g2.dispose();
        }
        
        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(radius/2, radius/2, radius/2, radius/2);
        }
        
        @Override
        public Insets getBorderInsets(Component c, Insets insets) {
            insets.left = insets.right = radius/2;
            insets.top = insets.bottom = radius/2;
            return insets;
        }
    }
}