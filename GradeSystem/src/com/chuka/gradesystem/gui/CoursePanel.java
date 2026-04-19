package com.chuka.gradesystem.gui;

import com.chuka.gradesystem.service.DataManager;
import com.chuka.gradesystem.model.Course;
import com.chuka.gradesystem.util.ValidationUtil;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import javax.swing.plaf.basic.BasicArrowButton;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

/**
 * CoursePanel - Modern Course Management Interface
 * Consistent with MainFrame Glassmorphism Design
 * 
 * Features:
 * - Glassmorphism design matching MainFrame
 * - Consistent color palette and typography
 * - Modern table with custom styling
 * - Smooth animations and transitions
 * - Responsive layout for better integration
 * 
 * @author Charles David
 * @course ACSC 223 - Object Oriented Programming (Java 1)
 */
public class CoursePanel extends JPanel {
    private DataManager dataManager;
    
    // GUI Components
    private JTable courseTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JTextField codeField, nameField, creditsField, instructorField;
    private JButton addButton, updateButton, deleteButton, clearButton, searchButton, clearSearchButton;
    private JLabel statusLabel;
    
    // Use same color palette as MainFrame for consistency
    private final Color PRIMARY_BLUE = new Color(26, 115, 232);
    private final Color SECONDARY_TEAL = new Color(0, 150, 136);
    private final Color SUCCESS_GREEN = new Color(46, 125, 50);
    private final Color WARNING_AMBER = new Color(255, 152, 0);
    private final Color DANGER_RED = new Color(220, 50, 47);
    private final Color GLASS_BACKGROUND = new Color(255, 255, 255, 180);
    private final Color LIGHT_TEXT = new Color(240, 240, 240);
    private final Color DARK_TEXT = new Color(50, 50, 55);
    private final Color TABLE_HEADER_BG = new Color(248, 249, 250);
    private final Color TABLE_ROW_ALT = new Color(250, 250, 250);
    private final Color BORDER_SUBTLE = new Color(232, 234, 237);
    
    // Track original course code for updates
    private String originalCourseCode = "";
    
    // Icon constants matching MainFrame
    private static final String ICON_ADD = "➕";
    private static final String ICON_UPDATE = "✏️";
    private static final String ICON_DELETE = "🗑️";
    private static final String ICON_CLEAR = "🗹";
    private static final String ICON_SEARCH = "🔍";
    private static final String ICON_CLEAR_SEARCH = "✕";
    private static final String ICON_COURSE = "📚";
    private static final String ICON_NAME = "📝";
    private static final String ICON_CREDITS = "⭐";
    private static final String ICON_INSTRUCTOR = "👨‍🏫";
    
    public CoursePanel(DataManager dataManager) {
        this.dataManager = dataManager;
        setOpaque(false); // Transparent to show MainFrame background
        initializeUI();
        loadCourseData();
    }
    
    /**
     * Main UI initialization
     */
    private void initializeUI() {
        setLayout(new BorderLayout(0, 0));
        
        // Main container with glass effect
        JPanel mainContainer = new JPanel(new BorderLayout(20, 20)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Glass effect background
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.9f));
                g2d.setColor(GLASS_BACKGROUND);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                
                g2d.dispose();
            }
        };
        mainContainer.setOpaque(false);
        mainContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Add all UI components
        mainContainer.add(createHeaderPanel(), BorderLayout.NORTH);
        mainContainer.add(createContentPanel(), BorderLayout.CENTER);
        mainContainer.add(createStatusBar(), BorderLayout.SOUTH);
        
        add(mainContainer);
    }
    
    /**
     * Create header panel with search
     */
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout(20, 0));
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Title with icon
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titlePanel.setOpaque(false);
        
        JLabel iconLabel = new JLabel(ICON_COURSE);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        iconLabel.setForeground(PRIMARY_BLUE);
        
        JLabel titleLabel = new JLabel("Course Management");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(DARK_TEXT);
        
        titlePanel.add(iconLabel);
        titlePanel.add(Box.createHorizontalStrut(10));
        titlePanel.add(titleLabel);
        
        // Search panel
        JPanel searchPanel = createSearchPanel();
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(searchPanel, BorderLayout.EAST);
        
        return headerPanel;
    }
    
    /**
     * Create search panel
     */
    private JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchPanel.setOpaque(false);
        
        // Search container
        JPanel searchContainer = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Glass effect
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.9f));
                g2d.setColor(GLASS_BACKGROUND);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                // Border
                g2d.setColor(BORDER_SUBTLE);
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
                
                g2d.dispose();
            }
        };
        searchContainer.setOpaque(false);
        searchContainer.setPreferredSize(new Dimension(350, 40));
        searchContainer.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        
        // Search icon
        JLabel searchIcon = new JLabel(ICON_SEARCH);
        searchIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        searchIcon.setForeground(new Color(100, 100, 100));
        
        // Search field
        searchField = createStyledTextField();
        searchField.putClientProperty("JTextField.placeholderText", "Search courses...");
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                filterCourses(searchField.getText());
            }
        });
        
        // Search button
        searchButton = createStyledButton(ICON_SEARCH, PRIMARY_BLUE, 35, 35);
        searchButton.addActionListener(e -> filterCourses(searchField.getText()));
        
        // Clear search button
        clearSearchButton = createStyledButton(ICON_CLEAR_SEARCH, new Color(150, 150, 150), 35, 35);
        clearSearchButton.addActionListener(e -> {
            searchField.setText("");
            loadCourseData();
        });
        
        searchContainer.add(searchIcon, BorderLayout.WEST);
        searchContainer.add(searchField, BorderLayout.CENTER);
        
        searchPanel.add(searchContainer);
        searchPanel.add(searchButton);
        searchPanel.add(clearSearchButton);
        
        return searchPanel;
    }
    
    /**
     * Create main content panel
     */
    private JPanel createContentPanel() {
    JPanel contentPanel = new JPanel(new BorderLayout(0, 20));
    contentPanel.setOpaque(false);
    
    // Create a panel for the main content (table + form side by side)
    JPanel mainContentPanel = new JPanel(new GridLayout(1, 2, 20, 0));
    mainContentPanel.setOpaque(false);
    
    // Add table and form panels
    mainContentPanel.add(createTablePanel());
    mainContentPanel.add(createFormPanel());
    
    // Create buttons panel for the bottom
    JPanel buttonsPanel = createActionButtonsPanel();
    
    // Add components to content panel
    contentPanel.add(mainContentPanel, BorderLayout.CENTER);
    contentPanel.add(buttonsPanel, BorderLayout.SOUTH);
    
    return contentPanel;
}

    /**
     * Create table panel
     */
    private JPanel createTablePanel() {
    JPanel tablePanel = new JPanel(new BorderLayout());
    tablePanel.setOpaque(false);
    tablePanel.setBorder(BorderFactory.createCompoundBorder(
        new RoundBorder(15, new Color(240, 240, 240)),
        BorderFactory.createEmptyBorder(20, 20, 20, 20)
    ));
    
    // Table title
    JLabel tableTitle = new JLabel("Course Catalog");
    tableTitle.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 18));
    tableTitle.setForeground(PRIMARY_BLUE);
    tableTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
    
    // Create table
    createModernTable();
    JScrollPane scrollPane = new JScrollPane(courseTable);
    scrollPane.setBorder(BorderFactory.createEmptyBorder());
    scrollPane.setOpaque(false);
    scrollPane.getViewport().setOpaque(false);
    
    // Custom scrollbar
    JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
    verticalScrollBar.setUI(new ModernScrollBarUI());
    
    tablePanel.add(tableTitle, BorderLayout.NORTH);
    tablePanel.add(scrollPane, BorderLayout.CENTER);
    
    return tablePanel;
}
    
    /**
     * Create and style modern table
     */
    private void createModernTable() {
        String[] columns = {"Course Code", "Course Name", "Credits", "Instructor"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 2 ? Integer.class : String.class;
            }
        };
        
        courseTable = new JTable(tableModel);
        
        // Table styling
        courseTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        courseTable.setRowHeight(45);
        courseTable.setShowGrid(false);
        courseTable.setIntercellSpacing(new Dimension(0, 0));
        courseTable.setSelectionBackground(new Color(PRIMARY_BLUE.getRed(), 
                                                   PRIMARY_BLUE.getGreen(), 
                                                   PRIMARY_BLUE.getBlue(), 20));
        courseTable.setSelectionForeground(PRIMARY_BLUE);
        courseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        courseTable.getTableHeader().setReorderingAllowed(false);
        
        // Custom renderer
        courseTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ROW_ALT);
                }
                
                if (column == 2) {
                    ((JLabel) c).setHorizontalAlignment(SwingConstants.CENTER);
                }
                
                ((JLabel) c).setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
                
                return c;
            }
        });
        
        // Header styling
        JTableHeader header = courseTable.getTableHeader();
        header.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(new Color(70, 70, 70));
        header.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 0, 1, 0, BORDER_SUBTLE),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        
        // Add selection listener
        courseTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && courseTable.getSelectedRow() != -1) {
                populateFormFromSelectedRow();
            }
        });
    }
  private JPanel createFormPanel() {
    JPanel formPanel = new JPanel();
    formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
    formPanel.setOpaque(false);
    formPanel.setBorder(BorderFactory.createCompoundBorder(
        new RoundBorder(15, new Color(240, 240, 240)),
        BorderFactory.createEmptyBorder(20, 20, 20, 20)
    ));
    
    // Form title
    JLabel formTitle = new JLabel("Course Details");
    formTitle.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 18));
    formTitle.setForeground(PRIMARY_BLUE);
    formTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
    formTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
    
    // Form fields
    JPanel fieldsPanel = new JPanel(new GridBagLayout());
    fieldsPanel.setOpaque(false);
    fieldsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
    
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(8, 0, 8, 15);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.anchor = GridBagConstraints.WEST;
    
    int row = 0;
    
    // Course Code
    gbc.gridx = 0; gbc.gridy = row;
    fieldsPanel.add(createFieldLabel(ICON_COURSE + " Course Code *"), gbc);
    gbc.gridx = 1; gbc.weightx = 1.0;
    codeField = createStyledTextField();
    fieldsPanel.add(codeField, gbc);
    
    // Course Name
    gbc.gridx = 0; gbc.gridy = ++row; gbc.weightx = 0;
    fieldsPanel.add(createFieldLabel(ICON_NAME + " Course Name *"), gbc);
    gbc.gridx = 1; gbc.weightx = 1.0;
    nameField = createStyledTextField();
    fieldsPanel.add(nameField, gbc);
    
    // Credits
    gbc.gridx = 0; gbc.gridy = ++row; gbc.weightx = 0;
    fieldsPanel.add(createFieldLabel(ICON_CREDITS + " Credits *"), gbc);
    gbc.gridx = 1; gbc.weightx = 1.0;
    creditsField = createStyledTextField();
    fieldsPanel.add(creditsField, gbc);
    
    // Instructor
    gbc.gridx = 0; gbc.gridy = ++row; gbc.weightx = 0;
    fieldsPanel.add(createFieldLabel(ICON_INSTRUCTOR + " Instructor *"), gbc);
    gbc.gridx = 1; gbc.weightx = 1.0;
    instructorField = createStyledTextField();
    fieldsPanel.add(instructorField, gbc);
    
    // Assemble form panel
    formPanel.add(formTitle);
    formPanel.add(fieldsPanel);
    formPanel.add(Box.createVerticalGlue()); // Push content to top
    
    return formPanel;
}
   
  private JPanel createActionButtonsPanel() {
    JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
    buttonsPanel.setOpaque(false);
    buttonsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
    
    // Create glass effect background for buttons panel
    JPanel glassPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15)) {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Glass effect background
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.9f));
            g2d.setColor(GLASS_BACKGROUND);
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
            
            // Border
            g2d.setColor(BORDER_SUBTLE);
            g2d.setStroke(new BasicStroke(1));
            g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);
            
            g2d.dispose();
        }
    };
    glassPanel.setOpaque(false);
    glassPanel.setBorder(BorderFactory.createEmptyBorder(15, 30, 15, 30));
    
    // Create buttons
    addButton = createBottomActionButton(ICON_ADD + " Add Course", SUCCESS_GREEN);
    updateButton = createBottomActionButton(ICON_UPDATE + " Update Course", PRIMARY_BLUE);
    deleteButton = createBottomActionButton(ICON_DELETE + " Delete Course", DANGER_RED);
    clearButton = createBottomActionButton(ICON_CLEAR + " Clear Form", WARNING_AMBER);
    
    // Set initial button states
    updateButton.setEnabled(false);
    deleteButton.setEnabled(false);
    
    // Set tooltips
    updateButton.setToolTipText("Select a course from the table to enable");
    deleteButton.setToolTipText("Select a course from the table to enable");
    
    // Add action listeners
    addButton.addActionListener(e -> addCourse());
    updateButton.addActionListener(e -> updateCourse());
    deleteButton.addActionListener(e -> deleteCourse());
    clearButton.addActionListener(e -> clearForm());
    
    // Add buttons to glass panel
    glassPanel.add(addButton);
    glassPanel.add(updateButton);
    glassPanel.add(deleteButton);
    glassPanel.add(clearButton);
    
    // Add glass panel to buttons panel
    buttonsPanel.add(glassPanel);
    
    return buttonsPanel;
}
private JButton createBottomActionButton(String text, Color color) {
    JButton button = new JButton(text) {
        private boolean isHovering = false;
        private boolean isPressed = false;
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int arc = 12;
            int shadowOffset = 2;
            
            // Determine button color based on enabled state
            Color buttonColor = isEnabled() ? color : new Color(
                Math.min(color.getRed() + 60, 255),
                Math.min(color.getGreen() + 60, 255),
                Math.min(color.getBlue() + 60, 255)
            );
            
            // Draw shadow for enabled buttons
            if (isEnabled()) {
                g2d.setColor(new Color(0, 0, 0, 30));
                g2d.fillRoundRect(shadowOffset, shadowOffset, 
                                getWidth() - shadowOffset, getHeight() - shadowOffset, 
                                arc, arc);
            }
            
            // Fill background with rounded corners
            g2d.setColor(buttonColor);
            g2d.fillRoundRect(0, 0, getWidth() - shadowOffset, getHeight() - shadowOffset, arc, arc);
            
            // Pressed effect
            if (isPressed && isEnabled()) {
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                g2d.setColor(Color.BLACK);
                g2d.fillRoundRect(0, 0, getWidth() - shadowOffset, getHeight() - shadowOffset, arc, arc);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
            }
            
            // Hover effect
            if (isHovering && isEnabled()) {
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.15f));
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth() - shadowOffset, getHeight() - shadowOffset, arc, arc);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
            }
            
            // Border
            g2d.setColor(buttonColor.darker());
            g2d.setStroke(new BasicStroke(isEnabled() ? 2.0f : 1.0f));
            g2d.drawRoundRect(0, 0, getWidth() - shadowOffset - 1, getHeight() - shadowOffset - 1, arc, arc);
            
            // Draw text with icon
            g2d.setColor(Color.WHITE);
            g2d.setFont(getFont());
            FontMetrics fm = g2d.getFontMetrics();
            String buttonText = getText();
            int x = (getWidth() - shadowOffset - fm.stringWidth(buttonText)) / 2;
            int y = (getHeight() - shadowOffset - fm.getHeight()) / 2 + fm.getAscent();
            g2d.drawString(buttonText, x, y);
            
            g2d.dispose();
        }
        
        {
            // Add mouse listeners
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovering = true;
                    repaint();
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    isHovering = false;
                    repaint();
                }
                
                @Override
                public void mousePressed(MouseEvent e) {
                    isPressed = true;
                    repaint();
                }
                
                @Override
                public void mouseReleased(MouseEvent e) {
                    isPressed = false;
                    repaint();
                }
            });
        }
    };
    
    button.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
    button.setPreferredSize(new Dimension(180, 50));
    button.setFocusPainted(false);
    button.setBorderPainted(false);
    button.setContentAreaFilled(false);
    button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    button.setOpaque(false);
    
    return button;
}
    /**
     * Custom button class for consistent styling
     */
    private class CustomButton extends JButton {
        private boolean isHovering = false;
        private boolean isPressed = false;
        private final Color baseColor;
        
        public CustomButton(String text, Color color) {
            super(text);
            this.baseColor = color;
            
            setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
            setPreferredSize(new Dimension(125, 45));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(true);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setOpaque(false);
            
            // Mouse listeners for hover and pressed states
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    isHovering = true;
                    repaint();
                }
                
                @Override
                public void mouseExited(MouseEvent e) {
                    isHovering = false;
                    repaint();
                }
                
                @Override
                public void mousePressed(MouseEvent e) {
                    isPressed = true;
                    repaint();
                }
                
                @Override
                public void mouseReleased(MouseEvent e) {
                    isPressed = false;
                    repaint();
                }
            });
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int arc = 12;
            
            // Determine button color based on enabled state
            Color buttonColor = isEnabled() ? baseColor : new Color(
                Math.min(baseColor.getRed() + 60, 255),
                Math.min(baseColor.getGreen() + 60, 255),
                Math.min(baseColor.getBlue() + 60, 255)
            );
            
            // Fill background with rounded corners
            g2d.setColor(buttonColor);
            g2d.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
            
            // Pressed effect
            if (isPressed && isEnabled()) {
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                g2d.setColor(Color.BLACK);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
            }
            
            // Hover effect
            if (isHovering && isEnabled()) {
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.15f));
                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
            }
            
            // Border
            g2d.setColor(buttonColor.darker());
            g2d.setStroke(new BasicStroke(isEnabled() ? 2.0f : 1.0f));
            g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
            
            // Draw text
            g2d.setColor(Color.WHITE);
            FontMetrics fm = g2d.getFontMetrics();
            String buttonText = getText();
            int x = (getWidth() - fm.stringWidth(buttonText)) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2d.drawString(buttonText, x, y);
            
            g2d.dispose();
        }
    }
    
    /**
     * Create status bar
     */
    private JPanel createStatusBar() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setOpaque(false);
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(1, 0, 0, 0, BORDER_SUBTLE),
            BorderFactory.createEmptyBorder(15, 0, 0, 0)
        ));
        
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(100, 100, 100));
        
        // Course count
        JLabel countLabel = new JLabel("0 courses");
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        countLabel.setForeground(new Color(150, 150, 150));
        
        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(countLabel, BorderLayout.EAST);
        
        return statusPanel;
    }
    
    // ========== HELPER METHODS ==========
    
    /**
     * Create styled text field
     */
    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        field.setBackground(Color.WHITE);
        
        // Focus effect
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_BLUE, 1),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)
                ));
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)
                ));
            }
        });
        
        return field;
    }
    
    /**
     * Create styled button
     */
    private JButton createStyledButton(String text, Color color, int width, int height) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                int arc = 8;
                
                // Button background
                g2d.setColor(color);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
                
                // Hover effect
                if (getModel().isRollover()) {
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.2f));
                    g2d.setColor(Color.WHITE);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);
                }
                
                // Text
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                g2d.setColor(Color.WHITE);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2d.drawString(getText(), x, y);
                
                g2d.dispose();
            }
        };
        
        button.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        button.setPreferredSize(new Dimension(width, height));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }
    
    /**
     * Create field label with icon
     */
    private JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(DARK_TEXT);
        return label;
    }
    
    /**
     * Rounded border for cards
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
    }
    
    // ========== BUSINESS LOGIC ==========
    
    private void addCourse() {
        if (!validateForm()) return;
        
        try {
            String courseCode = codeField.getText().trim();
            String courseName = nameField.getText().trim();
            int credits = Integer.parseInt(creditsField.getText().trim());
            String instructor = instructorField.getText().trim();
            
            if (isCourseCodeExists(courseCode)) {
                showErrorDialog("Course Code Exists", 
                    "Course code '" + courseCode + "' already exists!");
                return;
            }
            
            Course course = new Course(courseCode, courseName, credits, instructor);
            if (dataManager.saveCourse(course)) {
                dataManager.saveAllData();
                loadCourseData();
                clearForm();
                showSuccessMessage("Course '" + courseCode + "' added successfully!");
                statusLabel.setText("✓ Course added successfully!");
            } else {
                showErrorDialog("Save Failed", "Failed to save course.");
            }
        } catch (NumberFormatException e) {
            showErrorDialog("Invalid Input", "Please enter valid numeric value for credits!");
        } catch (Exception e) {
            showErrorDialog("Error", "Error adding course: " + e.getMessage());
        }
    }
    
    private void updateCourse() {
        if (originalCourseCode.isEmpty()) {
            showErrorDialog("No Selection", "No course selected for update!");
            return;
        }
        
        if (!validateForm()) return;
        
        try {
            String newCourseCode = codeField.getText().trim();
            String courseName = nameField.getText().trim();
            int credits = Integer.parseInt(creditsField.getText().trim());
            String instructor = instructorField.getText().trim();
            
            if (!originalCourseCode.equals(newCourseCode)) {
                if (hasGradesForCourse(originalCourseCode)) {
                    showErrorDialog("Course Code Change Not Allowed",
                        "Cannot change course code for '" + originalCourseCode + "'!\n" +
                        "This course has grades assigned to it.\n" +
                        "Changing the course code would delete all grades and affect GPA calculations.\n\n" +
                        "Please keep the same course code or create a new course instead.");
                    codeField.setText(originalCourseCode);
                    codeField.requestFocus();
                    return;
                }
                
                if (isCourseCodeExists(newCourseCode)) {
                    showErrorDialog("Course Code Exists", 
                        "Course code '" + newCourseCode + "' already exists!");
                    return;
                }
            }
            
            Course updatedCourse = new Course(newCourseCode, courseName, credits, instructor);
            if (dataManager.updateCourse(updatedCourse)) {
                dataManager.saveAllData();
                loadCourseData();
                clearForm();
                showSuccessMessage("Course '" + newCourseCode + "' updated successfully!");
                statusLabel.setText("✓ Course updated successfully!");
            } else {
                showErrorDialog("Update Failed", "Failed to update course.");
            }
        } catch (NumberFormatException e) {
            showErrorDialog("Invalid Input", "Please enter valid numeric value for credits!");
        } catch (Exception e) {
            showErrorDialog("Error", "Error updating course: " + e.getMessage());
        }
    }
    
    private void deleteCourse() {
        if (originalCourseCode.isEmpty()) {
            showErrorDialog("No Selection", "Please select a course to delete!");
            return;
        }
        
        String courseName = nameField.getText().trim();
        boolean hasGrades = hasGradesForCourse(originalCourseCode);
        
        String warningMessage = hasGrades ? 
            "<html><div style='width: 350px;'>" +
            "<b>⚠️ WARNING: This course has grades assigned!</b><br><br>" +
            "Course: " + originalCourseCode + " - " + courseName + "<br><br>" +
            "Deleting this course will also delete all grades for it,<br>" +
            "which will affect GPA calculations!<br><br>" +
            "<b>Are you absolutely sure you want to proceed?</b></div></html>" :
            "Are you sure you want to delete course:\n" + 
            originalCourseCode + " - " + courseName + "?";
        
        int confirm = JOptionPane.showConfirmDialog(this,
            warningMessage,
            "Confirm Delete", 
            JOptionPane.YES_NO_OPTION, 
            hasGrades ? JOptionPane.WARNING_MESSAGE : JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                if (dataManager.deleteCourse(originalCourseCode)) {
                    dataManager.saveAllData();
                    loadCourseData();
                    clearForm();
                    showSuccessMessage("Course '" + originalCourseCode + "' deleted successfully!");
                    statusLabel.setText("✓ Course deleted successfully!");
                } else {
                    showErrorDialog("Delete Failed", "Failed to delete course.");
                }
            } catch (Exception e) {
                showErrorDialog("Error", "Error deleting course: " + e.getMessage());
            }
        }
    }
    
    private void clearForm() {
        codeField.setText("");
        nameField.setText("");
        creditsField.setText("");
        instructorField.setText("");
        originalCourseCode = "";
        
        courseTable.clearSelection();
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        addButton.setEnabled(true);
        
        statusLabel.setText("Ready");
        codeField.requestFocus();
    }
    
    private void populateFormFromSelectedRow() {
        int selectedRow = courseTable.getSelectedRow();
        if (selectedRow != -1) {
            originalCourseCode = (String) tableModel.getValueAt(selectedRow, 0);
            codeField.setText(originalCourseCode);
            nameField.setText((String) tableModel.getValueAt(selectedRow, 1));
            creditsField.setText(tableModel.getValueAt(selectedRow, 2).toString());
            instructorField.setText((String) tableModel.getValueAt(selectedRow, 3));
            
            updateButton.setEnabled(true);
            deleteButton.setEnabled(true);
            addButton.setEnabled(false);
            
            boolean hasGrades = hasGradesForCourse(originalCourseCode);
            codeField.setEditable(!hasGrades);
            if (hasGrades) {
                codeField.setBackground(new Color(255, 250, 205));
                codeField.setToolTipText("Course code cannot be changed because this course has grades assigned");
            } else {
                codeField.setBackground(Color.WHITE);
                codeField.setToolTipText(null);
            }
        }
    }
    
    private void filterCourses(String searchText) {
        if (searchText == null || searchText.trim().isEmpty()) {
            loadCourseData();
            return;
        }
        
        String searchLower = searchText.toLowerCase();
        List<Course> allCourses = dataManager.getAllCourses();
        tableModel.setRowCount(0);
        
        for (Course course : allCourses) {
            if (course.getCourseCode().toLowerCase().contains(searchLower) ||
                course.getCourseName().toLowerCase().contains(searchLower) ||
                course.getInstructor().toLowerCase().contains(searchLower)) {
                
                tableModel.addRow(new Object[]{
                    course.getCourseCode(),
                    course.getCourseName(),
                    course.getCredits(),
                    course.getInstructor()
                });
            }
        }
        
        statusLabel.setText("Found " + tableModel.getRowCount() + " courses matching: " + searchText);
    }
    
    private void loadCourseData() {
        tableModel.setRowCount(0);
        List<Course> courses = dataManager.getAllCourses();
        
        for (Course course : courses) {
            tableModel.addRow(new Object[]{
                course.getCourseCode(),
                course.getCourseName(),
                course.getCredits(),
                course.getInstructor()
            });
        }
        
        statusLabel.setText("Loaded " + courses.size() + " courses");
    }
    
    private boolean validateForm() {
        String courseCode = codeField.getText().trim();
        String courseName = nameField.getText().trim();
        String creditsText = creditsField.getText().trim();
        String instructor = instructorField.getText().trim();
        
        if (courseCode.isEmpty()) {
            showValidationError("Course code is required!");
            codeField.requestFocus();
            return false;
        }
        
        if (!ValidationUtil.isValidCourseCode(courseCode)) {
            showValidationError("Invalid course code format! (e.g., CS101)");
            codeField.requestFocus();
            return false;
        }
        
        if (courseName.isEmpty()) {
            showValidationError("Course name is required!");
            nameField.requestFocus();
            return false;
        }
        
        if (creditsText.isEmpty()) {
            showValidationError("Credits are required!");
            creditsField.requestFocus();
            return false;
        }
        
        try {
            int credits = Integer.parseInt(creditsText);
            if (!ValidationUtil.isValidCredits(credits)) {
                showValidationError("Credits must be between 1 and 6!");
                creditsField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showValidationError("Credits must be a valid number!");
            creditsField.requestFocus();
            return false;
        }
        
        if (instructor.isEmpty()) {
            showValidationError("Instructor name is required!");
            instructorField.requestFocus();
            return false;
        }
        
        return true;
    }
    
    private void showValidationError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
        statusLabel.setText("✗ " + message);
    }
    
    private void showSuccessMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void showErrorDialog(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.ERROR_MESSAGE);
    }
    
    private boolean isCourseCodeExists(String courseCode) {
        Course existing = dataManager.findCourseByCode(courseCode);
        return existing != null;
    }
    
    private boolean hasGradesForCourse(String courseCode) {
        List<com.chuka.gradesystem.model.Grade> grades = dataManager.getGradesByCourse(courseCode);
        return grades != null && !grades.isEmpty();
    }
    
    public void refreshData() {
        loadCourseData();
        clearForm();
    }
    
    /**
     * Modern scrollbar UI
     */
    private class ModernScrollBarUI extends javax.swing.plaf.basic.BasicScrollBarUI {
        private static final int THUMB_SIZE = 8;
        private static final Color THUMB_COLOR = new Color(180, 180, 180);
        
        @Override
        protected JButton createDecreaseButton(int orientation) {
            return new BasicArrowButton(orientation) {
                @Override
                public void paint(Graphics g) {
                    // Hide default buttons
                }
            };
        }
        
        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createDecreaseButton(orientation);
        }
        
        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
            // Transparent track
        }
        
        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            int alpha = isThumbRollover() ? 100 : 50;
            g2.setColor(new Color(THUMB_COLOR.getRed(), THUMB_COLOR.getGreen(), 
                                 THUMB_COLOR.getBlue(), alpha));
            
            g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2,
                           thumbBounds.width - 4, thumbBounds.height - 4,
                           THUMB_SIZE, THUMB_SIZE);
            
            g2.dispose();
        }
        
        @Override
        protected Dimension getMinimumThumbSize() {
            return new Dimension(THUMB_SIZE, 40);
        }
    }
}