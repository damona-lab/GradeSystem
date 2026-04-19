package com.chuka.gradesystem.gui;

import com.chuka.gradesystem.model.*;
import com.chuka.gradesystem.service.*;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.util.List;

/**
 * GradePanel - Modern Grade Management Interface
 *
 * Features:
 * - Glassmorphism design with frosted glass effects
 * - Modern table with gradient headers
 * - Enhanced form with visual feedback
 * - Animated buttons with hover effects
 * - Professional color scheme matching dashboard
 *
 * @author Charles David
 */
public class GradePanel extends JPanel {
    private DataManager dataManager;
    private GradeService gradeService;
    
    // Table components
    private JTable gradeTable;
    private DefaultTableModel tableModel;
    private JScrollPane tableScrollPane;
    
    // Form components
    private JComboBox<Student> studentComboBox;
    private JComboBox<Course> courseComboBox;
    private JTextField scoreField;
    private JComboBox<String> semesterComboBox;
    private JLabel letterGradeLabel;
    private JLabel gradePointLabel;
    private JLabel gpaLabel;
    
    // Buttons
    private JButton addButton;
    private JButton updateButton;
    private JButton deleteButton;
    private JButton calculateGPAButton;
    private JButton clearButton;
    
    // Current selection
    private int selectedRow = -1;
    
    // Modern Color Palette
    private final Color GLASS_BACKGROUND = new Color(255, 255, 255, 180);
    private final Color PRIMARY_BLUE = new Color(41, 128, 185);
    private final Color SECONDARY_TEAL = new Color(0, 150, 136);
    private final Color ACCENT_PURPLE = new Color(103, 58, 183);
    private final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private final Color WARNING_COLOR = new Color(230, 126, 34);
    private final Color DANGER_COLOR = new Color(231, 76, 60);
    private final Color INFO_COLOR = new Color(155, 89, 182);
    private final Color DARK_COLOR = new Color(52, 73, 94);
    private final Color LIGHT_COLOR = new Color(236, 240, 241);
    private final Color BACKGROUND_COLOR = new Color(245, 245, 245);
    
    public GradePanel(DataManager dataManager, GradeService gradeService) {
        this.dataManager = dataManager;
        this.gradeService = gradeService;
        
        setLayout(new BorderLayout(20, 20));
        setBackground(BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Initialize components
        initializeComponents();
        
        // Build UI
        buildUI();
        
        // Load initial data
        loadData();
        
        // Refresh table
        refreshTable();
    }
   private void initializeComponents() {
    // Create table model with columns
    String[] columns = {"Student", "Course", "Score", "Letter Grade", 
                       "Grade Point", "Semester", "Status"};
    tableModel = new DefaultTableModel(columns, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; // Make table non-editable
        }
    };
    
    // Create modern styled table
    gradeTable = new JTable(tableModel) {
        @Override
        public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
            Component c = super.prepareRenderer(renderer, row, column);
            
            // Alternate row colors
            if (!isRowSelected(row)) {
                c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 248, 248));
            }
            
            // Status column styling
            if (column == 6) {
                String status = (String) getValueAt(row, column);
                if ("PASS".equals(status)) {
                    c.setForeground(SUCCESS_COLOR);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                } else if ("FAIL".equals(status)) {
                    c.setForeground(DANGER_COLOR);
                    c.setFont(c.getFont().deriveFont(Font.BOLD));
                }
            }
            
            return c;
        }
    };
    
    gradeTable.setRowHeight(35);
    gradeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    gradeTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
    gradeTable.setForeground(DARK_COLOR);
    gradeTable.setGridColor(new Color(230, 230, 230));
    
    // Custom table header
    JTableHeader header = gradeTable.getTableHeader();
    header.setDefaultRenderer(new GradientTableHeaderRenderer());
    
    // Create glass scroll pane
    tableScrollPane = new JScrollPane(gradeTable) {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Glass effect
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.9f));
            g2d.setColor(GLASS_BACKGROUND);
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            
            g2d.dispose();
        }
    };
    tableScrollPane.setOpaque(false);
    tableScrollPane.getViewport().setOpaque(false);
    tableScrollPane.setBorder(BorderFactory.createEmptyBorder());
    
    // Create modern form components - Create them directly instead of using factory method
    studentComboBox = new JComboBox<Student>() {
        {
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setBackground(new Color(255, 255, 255, 200));
            setForeground(DARK_COLOR);
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, 
                        int index, boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof Student) {
                        setText(((Student) value).getName() + " (" + ((Student) value).getStudentId() + ")");
                    }
                    return this;
                }
            });
        }
    };
    
    courseComboBox = new JComboBox<Course>() {
        {
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setBackground(new Color(255, 255, 255, 200));
            setForeground(DARK_COLOR);
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
            setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, 
                        int index, boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof Course) {
                        setText(((Course) value).getCourseCode() + " - " + ((Course) value).getCourseName());
                    }
                    return this;
                }
            });
        }
    };
    
    scoreField = createStyledTextField();
    
    // Create semester combobox directly
    String[] semesters = { 
        "Semester 1 - 2024/2025",
        "Semester 2 - 2024/2025",
        "Semester 1 - 2025/2026",
        "Semester 2 - 2025/2026"
    };
    semesterComboBox = new JComboBox<String>(semesters) {
        {
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setBackground(new Color(255, 255, 255, 200));
            setForeground(DARK_COLOR);
            setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
            ));
        }
    };
    
    // Labels for calculated values with modern styling
    letterGradeLabel = createValueLabel("-");
    gradePointLabel = createValueLabel("-");
    
    gpaLabel = new JLabel("📊 Select a student to calculate GPA");
    gpaLabel.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 16));
    gpaLabel.setForeground(PRIMARY_BLUE);
    gpaLabel.setHorizontalAlignment(SwingConstants.CENTER);
    
    // Create modern buttons
    addButton = createModernButton("➕ Add Grade", SUCCESS_COLOR);
    updateButton = createModernButton("✏️ Update", WARNING_COLOR);
    deleteButton = createModernButton("🗑️ Delete", DANGER_COLOR);
    calculateGPAButton = createModernButton("📈 Calculate GPA", INFO_COLOR);
    clearButton = createModernButton("🗑️ Clear Form", new Color(150, 150, 150));
    
    // Add action listeners
    addButton.addActionListener(e -> addGrade());
    updateButton.addActionListener(e -> updateGrade());
    deleteButton.addActionListener(e -> deleteGrade());
    calculateGPAButton.addActionListener(e -> calculateGPA());
    clearButton.addActionListener(e -> clearForm());
    
    // Add key listener to score field for auto-calculation
    scoreField.addKeyListener(new KeyAdapter() {
        @Override
        public void keyReleased(KeyEvent e) {
            calculateGradeFromScore();
        }
    });
    
    // Add listener to student combobox to auto-calculate GPA
    studentComboBox.addActionListener(e -> {
        Student selected = (Student) studentComboBox.getSelectedItem();
        if (selected != null) {
            updateGpaLabel(selected);
        }
    });
    
    // Add table selection listener
    gradeTable.getSelectionModel().addListSelectionListener(e -> {
        if (!e.getValueIsAdjusting()) {
            handleTableSelection();
        }
    });
}
    
    private void buildUI() {
        // Create main panel with glass effect
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Subtle background
                g2d.setColor(BACKGROUND_COLOR);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                g2d.dispose();
            }
        };
        mainPanel.setOpaque(false);
        
        // Top panel for GPA display with glass effect
        JPanel topPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Glass effect
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.9f));
                g2d.setColor(GLASS_BACKGROUND);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                g2d.dispose();
            }
        };
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200, 100), 1),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));
        topPanel.add(gpaLabel, BorderLayout.CENTER);
        
        // Table panel with glass effect
        JPanel tablePanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Glass effect
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.9f));
                g2d.setColor(GLASS_BACKGROUND);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                // Border
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                g2d.setColor(new Color(200, 200, 200));
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                
                g2d.dispose();
            }
        };
        tablePanel.setOpaque(false);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        tablePanel.add(tableScrollPane, BorderLayout.CENTER);
        
        // Form panel with glass effect
        JPanel formPanel = createGlassPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200, 100), 1),
            "📝 Grade Entry Form"
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        
        // Row 1: Student
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(createFormLabel("👨‍🎓 Student:"), gbc);
        gbc.gridx = 1;
        formPanel.add(studentComboBox, gbc);
        
        // Row 2: Course
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(createFormLabel("📚 Course:"), gbc);
        gbc.gridx = 1;
        formPanel.add(courseComboBox, gbc);
        
        // Row 3: Score
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(createFormLabel("🎯 Score (0-100):"), gbc);
        gbc.gridx = 1;
        formPanel.add(scoreField, gbc);
        
        // Row 4: Semester
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(createFormLabel("📅 Semester:"), gbc);
        gbc.gridx = 1;
        formPanel.add(semesterComboBox, gbc);
        
        // Row 5: Letter Grade
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(createFormLabel("🔤 Letter Grade:"), gbc);
        gbc.gridx = 1;
        formPanel.add(letterGradeLabel, gbc);
        
        // Row 6: Grade Point
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(createFormLabel("⭐ Grade Point:"), gbc);
        gbc.gridx = 1;
        formPanel.add(gradePointLabel, gbc);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(calculateGPAButton);
        buttonPanel.add(clearButton);
        
        // Bottom container
        JPanel bottomContainer = new JPanel(new BorderLayout(20, 20));
        bottomContainer.setOpaque(false);
        bottomContainer.add(formPanel, BorderLayout.CENTER);
        bottomContainer.add(buttonPanel, BorderLayout.SOUTH);
        
        // Assemble main panel
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(tablePanel, BorderLayout.CENTER);
        mainPanel.add(bottomContainer, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    // Helper methods for creating styled components
    private JComboBox<?> createStyledComboBox() {
        return new JComboBox<Object>() {
            {
                setFont(new Font("Segoe UI", Font.PLAIN, 13));
                setBackground(new Color(255, 255, 255, 200));
                setForeground(DARK_COLOR);
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
                ));
                setRenderer(new DefaultListCellRenderer() {
                    @Override
                    public Component getListCellRendererComponent(JList<?> list, Object value, 
                            int index, boolean isSelected, boolean cellHasFocus) {
                        super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                        if (value instanceof Student) {
                            setText(((Student) value).getName() + " (" + ((Student) value).getStudentId() + ")");
                        } else if (value instanceof Course) {
                            setText(((Course) value).getCourseCode() + " - " + ((Course) value).getCourseName());
                        }
                        return this;
                    }
                });
            }
        };
    }
    
    private JTextField createStyledTextField() {
        return new JTextField() {
            {
                setFont(new Font("Segoe UI", Font.PLAIN, 13));
                setBackground(new Color(255, 255, 255, 200));
                setForeground(DARK_COLOR);
                setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    BorderFactory.createEmptyBorder(8, 10, 8, 10)
                ));
            }
        };
    }
    
    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (!getText().equals("-")) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    
                    // Background highlight
                    g2d.setColor(new Color(PRIMARY_BLUE.getRed(), 
                                          PRIMARY_BLUE.getGreen(), 
                                          PRIMARY_BLUE.getBlue(), 20));
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                    
                    g2d.dispose();
                }
            }
        };
        label.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
        label.setForeground(DARK_COLOR);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        return label;
    }
    
    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
        label.setForeground(new Color(80, 80, 80));
        return label;
    }
    
    private JPanel createGlassPanel() {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Glass effect
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.9f));
                g2d.setColor(GLASS_BACKGROUND);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                g2d.dispose();
            }
        };
    }
    
    private JButton createModernButton(String text, Color color) {
        return new JButton(text) {
            private float hoverAlpha = 0.0f;
            private Timer hoverTimer;
            
            {
                setFont(new Font("Segoe UI", Font.PLAIN, 13));
                setForeground(Color.WHITE);
                setBackground(color);
                setFocusPainted(false);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                setBorder(BorderFactory.createEmptyBorder(12, 25, 12, 25));
                
                hoverTimer = new Timer(16, e -> {
                    if (getModel().isRollover() && hoverAlpha < 1.0f) {
                        hoverAlpha += 0.2f;
                    } else if (!getModel().isRollover() && hoverAlpha > 0.0f) {
                        hoverAlpha -= 0.2f;
                    } else {
                        hoverTimer.stop();
                    }
                    repaint();
                });
                
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hoverTimer.start();
                    }
                    
                    @Override
                    public void mouseExited(MouseEvent e) {
                        hoverTimer.start();
                    }
                });
            }
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Base button with rounded corners
                g2d.setColor(getBackground());
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                
                // Hover overlay
                if (hoverAlpha > 0) {
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, hoverAlpha * 0.3f));
                    g2d.setColor(Color.WHITE);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                }
                
                // Text
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                g2d.setColor(getForeground());
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2d.drawString(getText(), x, y);
                
                g2d.dispose();
            }
        };
    }
    
    // Custom table header renderer with gradient
    private class GradientTableHeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            
            setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
            setHorizontalAlignment(SwingConstants.CENTER);
            setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            
            return this;
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Gradient background
            GradientPaint gradient = new GradientPaint(0, 0, PRIMARY_BLUE, 
                                                      0, getHeight(), PRIMARY_BLUE.darker());
            g2d.setPaint(gradient);
            g2d.fillRect(0, 0, getWidth(), getHeight());
            
            // Text
            g2d.setColor(Color.WHITE);
            g2d.setFont(getFont());
            FontMetrics fm = g2d.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(getText())) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2d.drawString(getText(), x, y);
            
            g2d.dispose();
        }
    }
    
    // Rest of the methods (loadData, calculateGradeFromScore, addGrade, updateGrade, 
    // deleteGrade, calculateGPA, updateGpaLabel, handleTableSelection, clearForm, refreshData, refreshTable)
    // remain exactly the same as your original code...
    
    private void loadData() {
        // Load students into combobox using DataManager interface
        List<Student> students = dataManager.loadAllStudents();
        studentComboBox.removeAllItems();
        for (Student student : students) {
            studentComboBox.addItem(student);
        }
        
        // Load courses into combobox using DataManager interface
        List<Course> courses = dataManager.getAllCourses();
        courseComboBox.removeAllItems();
        for (Course course : courses) {
            courseComboBox.addItem(course);
        }
    }
    
    private void calculateGradeFromScore() {
        try {
            String scoreText = scoreField.getText().trim();
            if (!scoreText.isEmpty()) {
                double score = Double.parseDouble(scoreText);
                if (score >= 0 && score <= 100) {
                    String letterGrade = gradeService.getLetterGrade(score);
                    double gradePoint = gradeService.getGradePoint(letterGrade);
                    
                    letterGradeLabel.setText(letterGrade);
                    gradePointLabel.setText(String.format("%.1f", gradePoint));
                    
                    // Update label colors based on grade
                    if (letterGrade.matches("[AB]")) {
                        letterGradeLabel.setForeground(SUCCESS_COLOR);
                        gradePointLabel.setForeground(SUCCESS_COLOR);
                    } else if (letterGrade.matches("[C]")) {
                        letterGradeLabel.setForeground(WARNING_COLOR);
                        gradePointLabel.setForeground(WARNING_COLOR);
                    } else {
                        letterGradeLabel.setForeground(DANGER_COLOR);
                        gradePointLabel.setForeground(DANGER_COLOR);
                    }
                } else {
                    letterGradeLabel.setText("Invalid");
                    gradePointLabel.setText("Invalid");
                    letterGradeLabel.setForeground(DANGER_COLOR);
                    gradePointLabel.setForeground(DANGER_COLOR);
                }
            }
        } catch (NumberFormatException e) {
            letterGradeLabel.setText("Invalid");
            gradePointLabel.setText("Invalid");
            letterGradeLabel.setForeground(DANGER_COLOR);
            gradePointLabel.setForeground(DANGER_COLOR);
        }
    }
    
    private void addGrade() {
        try {
            // Validate selection
            Student student = (Student) studentComboBox.getSelectedItem();
            Course course = (Course) courseComboBox.getSelectedItem();
            String semester = (String) semesterComboBox.getSelectedItem();
            
            if (student == null || course == null) {
                showNotification("Please select both student and course", DANGER_COLOR);
                return;
            }
            
            // Validate score
            double score;
            try {
                score = Double.parseDouble(scoreField.getText().trim());
                if (score < 0 || score > 100) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                showNotification("Please enter a valid score between 0 and 100", DANGER_COLOR);
                return;
            }
            
            // Create new grade
            Grade newGrade = new Grade(student, course, score, semester);
            
            // Save grade using DataManager interface
            boolean success = dataManager.saveGrade(newGrade);
            
            if (success) {
                // Save all data to persist changes
                dataManager.saveAllData();
                
                // Refresh table
                refreshTable();
                
                // Clear form
                clearForm();
                
                // Update GPA label
                updateGpaLabel(student);
                
                showNotification("✅ Grade added successfully!", SUCCESS_COLOR);
            } else {
                showNotification("Failed to add grade. Please try again.", DANGER_COLOR);
            }
            
        } catch (Exception e) {
            showNotification("Error adding grade: " + e.getMessage(), DANGER_COLOR);
        }
    }
    
    private void updateGrade() {
        if (selectedRow == -1) {
            showNotification("Please select a grade to update from the table", WARNING_COLOR);
            return;
        }
        
        try {
            Student student = (Student) studentComboBox.getSelectedItem();
            Course course = (Course) courseComboBox.getSelectedItem();
            String semester = (String) semesterComboBox.getSelectedItem();
            
            if (student == null || course == null) {
                showNotification("Please select both student and course", DANGER_COLOR);
                return;
            }
            
            // Validate score
            double score;
            try {
                score = Double.parseDouble(scoreField.getText().trim());
                if (score < 0 || score > 100) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                showNotification("Please enter a valid score between 0 and 100", DANGER_COLOR);
                return;
            }
            
            // Get selected grade information from table
            String studentName = (String) tableModel.getValueAt(selectedRow, 0);
            String courseCode = (String) tableModel.getValueAt(selectedRow, 1);
            
            // Find the student and course objects
            Student oldStudent = null;
            Course oldCourse = null;
            
            // Find the original student
            List<Student> allStudents = dataManager.loadAllStudents();
            for (Student s : allStudents) {
                if (s.getName().equals(studentName)) {
                    oldStudent = s;
                    break;
                }
            }
            
            // Find the original course
            List<Course> allCourses = dataManager.getAllCourses();
            for (Course c : allCourses) {
                if (c.getCourseCode().equals(courseCode)) {
                    oldCourse = c;
                    break;
                }
            }
            
            if (oldStudent == null || oldCourse == null) {
                showNotification("Could not find the original grade to update", DANGER_COLOR);
                return;
            }
            
            // Delete the old grade using DataManager interface
            boolean deleteSuccess = dataManager.deleteGrade(oldStudent, oldCourse);
            
            if (deleteSuccess) {
                // Create new grade with updated information
                Grade updatedGrade = new Grade(student, course, score, semester);
                
                // Save the updated grade using DataManager interface
                boolean saveSuccess = dataManager.saveGrade(updatedGrade);
                
                if (saveSuccess) {
                    // Save all data to persist changes
                    dataManager.saveAllData();
                    
                    // Refresh table
                    refreshTable();
                    
                    // Clear selection and form
                    gradeTable.clearSelection();
                    selectedRow = -1;
                    clearForm();
                    
                    // Update GPA label
                    updateGpaLabel(student);
                    
                    showNotification("✅ Grade updated successfully!", SUCCESS_COLOR);
                } else {
                    showNotification("Failed to save updated grade", DANGER_COLOR);
                }
            } else {
                showNotification("Failed to delete old grade", DANGER_COLOR);
            }
            
        } catch (Exception e) {
            showNotification("Error updating grade: " + e.getMessage(), DANGER_COLOR);
        }
    }
    
    private void deleteGrade() {
        if (selectedRow == -1) {
            showNotification("Please select a grade to delete from the table", WARNING_COLOR);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this grade?", 
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                // Get selected grade information from table
                String studentName = (String) tableModel.getValueAt(selectedRow, 0);
                String courseCode = (String) tableModel.getValueAt(selectedRow, 1);
                
                // Find the student and course objects
                Student studentToDelete = null;
                Course courseToDelete = null;
                
                // Find the student
                List<Student> allStudents = dataManager.loadAllStudents();
                for (Student s : allStudents) {
                    if (s.getName().equals(studentName)) {
                        studentToDelete = s;
                        break;
                    }
                }
                
                // Find the course
                List<Course> allCourses = dataManager.getAllCourses();
                for (Course c : allCourses) {
                    if (c.getCourseCode().equals(courseCode)) {
                        courseToDelete = c;
                        break;
                    }
                }
                
                if (studentToDelete == null || courseToDelete == null) {
                    showNotification("Could not find the grade to delete", DANGER_COLOR);
                    return;
                }
                
                // Delete grade using DataManager interface
                boolean success = dataManager.deleteGrade(studentToDelete, courseToDelete);
                
                if (success) {
                    // Save all data to persist changes
                    dataManager.saveAllData();
                    
                    // Refresh table
                    refreshTable();
                    
                    // Clear selection and form
                    gradeTable.clearSelection();
                    selectedRow = -1;
                    clearForm();
                    
                    // Update GPA label for current student
                    Student currentStudent = (Student) studentComboBox.getSelectedItem();
                    if (currentStudent != null) {
                        updateGpaLabel(currentStudent);
                    }
                    
                    showNotification("✅ Grade deleted successfully!", SUCCESS_COLOR);
                } else {
                    showNotification("Failed to delete grade. Please try again.", DANGER_COLOR);
                }
                
            } catch (Exception e) {
                showNotification("Error deleting grade: " + e.getMessage(), DANGER_COLOR);
            }
        }
    }
    
    private void calculateGPA() {
        Student student = (Student) studentComboBox.getSelectedItem();
        if (student == null) {
            showNotification("Please select a student", WARNING_COLOR);
            return;
        }
        
        try {
            // Get student's grades using DataManager interface
            List<Grade> studentGrades = dataManager.getGradesByStudent(student.getStudentId());
            
            if (studentGrades == null || studentGrades.isEmpty()) {
                showNotification("No grades found for this student", INFO_COLOR);
                return;
            }
            
            // Calculate GPA
            double gpa = gradeService.calculateGPA(studentGrades);
            DecimalFormat df = new DecimalFormat("0.00");
            
            // Update GPA label
            gpaLabel.setText(String.format("📊 GPA for %s: %s", student.getName(), df.format(gpa)));
            
            // Show detailed GPA info with modern dialog
            String message = String.format("<html><div style='font-family: Segoe UI;'>" +
                "<h3 style='color: %s;'>GPA Calculation Results</h3>" +
                "<p><b>Student:</b> %s</p>" +
                "<p><b>GPA:</b> <span style='font-size: 10px; color: %s;'>%.2f</span></p>" +
                "<p><b>Class Standing:</b> %s</p>" +
                "<p><b>Total Credits:</b> %d</p>",
                PRIMARY_BLUE.toString().replace("0x", "#"),
                student.getName(),
                gpa >= 3.5 ? SUCCESS_COLOR.toString().replace("0x", "#") : 
                           gpa >= 2.0 ? WARNING_COLOR.toString().replace("0x", "#") : 
                                      DANGER_COLOR.toString().replace("0x", "#"),
                gpa, gradeService.getClassStanding(gpa),
                gradeService.calculateTotalCredits(studentGrades));
            
            if (gradeService.isHonorRoll(student)) {
                message += "<p style='color: #27ae60; font-weight: bold;'>" +
                          "🎉 Congratulations! This student is on the Honor Roll!</p>";
            }
            
            message += "</div></html>";
            
            JOptionPane.showMessageDialog(this, message, 
                "GPA Calculation", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (Exception e) {
            showNotification("Error calculating GPA: " + e.getMessage(), DANGER_COLOR);
        }
    }
    
    private void updateGpaLabel(Student student) {
        if (student == null) {
            gpaLabel.setText("📊 Select a student to calculate GPA");
            return;
        }
        
        try {
            // Get student's grades using DataManager interface
            List<Grade> studentGrades = dataManager.getGradesByStudent(student.getStudentId());
            
            if (studentGrades == null || studentGrades.isEmpty()) {
                gpaLabel.setText(String.format("📊 GPA for %s: No grades yet", student.getName()));
                return;
            }
            
            // Calculate GPA
            double gpa = gradeService.calculateGPA(studentGrades);
            DecimalFormat df = new DecimalFormat("0.00");
            
            String gpaText = String.format("📊 GPA for %s: %s (Class: %s)", 
                student.getName(), df.format(gpa), gradeService.getClassStanding(gpa));
            
            gpaLabel.setText(gpaText);
            
        } catch (Exception e) {
            gpaLabel.setText("📊 Error calculating GPA for " + student.getName());
        }
    }
    
    private void handleTableSelection() {
        selectedRow = gradeTable.getSelectedRow();
        if (selectedRow != -1) {
            try {
                // Get values from selected row
                String studentName = (String) tableModel.getValueAt(selectedRow, 0);
                String courseCode = (String) tableModel.getValueAt(selectedRow, 1);
                double score = (Double) tableModel.getValueAt(selectedRow, 2);
                String semester = (String) tableModel.getValueAt(selectedRow, 5);
                
                // Find student in combobox
                for (int i = 0; i < studentComboBox.getItemCount(); i++) {
                    Student student = studentComboBox.getItemAt(i);
                    if (student.getName().equals(studentName)) {
                        studentComboBox.setSelectedIndex(i);
                        break;
                    }
                }
                
                // Find course in combobox
                for (int i = 0; i < courseComboBox.getItemCount(); i++) {
                    Course course = courseComboBox.getItemAt(i);
                    if (course.getCourseCode().equals(courseCode)) {
                        courseComboBox.setSelectedIndex(i);
                        break;
                    }
                }
                
                // Set other fields
                scoreField.setText(String.format("%.2f", score));
                semesterComboBox.setSelectedItem(semester);
                
                // Calculate and display grades
                calculateGradeFromScore();
                
            } catch (Exception e) {
                // Handle any errors in selection
                System.err.println("Error handling table selection: " + e.getMessage());
            }
        }
    }
    
    private void clearForm() {
        if (studentComboBox.getItemCount() > 0) {
            studentComboBox.setSelectedIndex(0);
        }
        if (courseComboBox.getItemCount() > 0) {
            courseComboBox.setSelectedIndex(0);
        }
        scoreField.setText("");
        if (semesterComboBox.getItemCount() > 0) {
            semesterComboBox.setSelectedIndex(0);
        }
        letterGradeLabel.setText("-");
        gradePointLabel.setText("-");
        letterGradeLabel.setForeground(DARK_COLOR);
        gradePointLabel.setForeground(DARK_COLOR);
        gradeTable.clearSelection();
        selectedRow = -1;
    }
    
    public void refreshData() {
        loadData();
        refreshTable();
        clearForm();
        
        // Update GPA label if a student is selected
        Student selectedStudent = (Student) studentComboBox.getSelectedItem();
        if (selectedStudent != null) {
            updateGpaLabel(selectedStudent);
        }
    }
    private void refreshTable() {
    tableModel.setRowCount(0);

    List<Grade> grades = dataManager.loadAllGrades();
    if (grades == null || grades.isEmpty()) return;

    for (Grade grade : grades) {
        Student student = grade.getStudent();
        Course course = grade.getCourse();

        // Calculate letter grade and grade point
        String letterGrade = gradeService.getLetterGrade(grade.getScore());
        double gradePoint = gradeService.getGradePoint(letterGrade);

        String status = grade.getScore() >= 40 ? "PASS" : "FAIL";

        Object[] row = {
            student != null ? student.getName() : "Unknown",
            course != null ? course.getCourseCode() + " - " + course.getCourseName() : "Unknown",
            grade.getScore(),
            letterGrade,
            gradePoint,
            grade.getSemester(),
            status
        };

        tableModel.addRow(row);
    }
}

    
    private void showNotification(String message, Color color) {
        JDialog notification = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "", true);
        notification.setUndecorated(true);
        notification.setSize(300, 60);
        notification.setLocationRelativeTo(this);
        notification.setAlwaysOnTop(true);
        
        JPanel content = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Glass background
                g2d.setColor(GLASS_BACKGROUND);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                // Border with notification color
                g2d.setColor(color);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 20, 20);
                
                g2d.dispose();
            }
        };
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel messageLabel = new JLabel(message);
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        content.add(messageLabel, BorderLayout.CENTER);
        
        notification.add(content);
        
        // Auto-close after 2 seconds
        Timer closeTimer = new Timer(2000, e -> notification.dispose());
        closeTimer.setRepeats(false);
        closeTimer.start();
        
        notification.setVisible(true);
    }
}