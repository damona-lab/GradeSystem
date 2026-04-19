package com.chuka.gradesystem.gui;

import com.chuka.gradesystem.service.*;
import com.chuka.gradesystem.util.Constants;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * MainFrame - Premium Modern Application Window
 * 
 * Features:
 * - Glassmorphism design with frosted glass effects
 * - Modern tabbed interface with animated transitions
 * - Custom-styled menus and status bar
 * - Responsive layout with adaptive components
 * - Enhanced user experience with visual feedback
 * - Preserved all original functionality
 * 
 * @author Charles David
 * @course ACSC 223 - Object Oriented Programming (Java 1)
 * @institution Chuka University
 */
public class MainFrame extends JFrame {
    // Service objects - COMPOSITION
    private DataManager dataManager;
    private GradeService gradeService;
    
    // GUI Components
    private JTabbedPane tabbedPane;
    private StudentPanel studentPanel;
    private CoursePanel coursePanel;
    private GradePanel gradePanel;
    private ReportPanel reportPanel;
    private DashboardPanel dashboardPanel;
    
    // Menu components
    private JMenuBar menuBar;
    private JMenu fileMenu, editMenu, viewMenu, helpMenu;
    private JMenuItem exitItem, aboutItem, refreshItem, saveItem;
    
    // Modern Color Palette
    private final Color GLASS_BACKGROUND = new Color(255, 255, 255, 180);
    private final Color PRIMARY_BLUE = new Color(26, 115, 232);
    private final Color SECONDARY_TEAL = new Color(0, 150, 136);
    private final Color ACCENT_PURPLE = new Color(103, 58, 183);
    private final Color DARK_BACKGROUND = new Color(30, 30, 35);
    private final Color LIGHT_TEXT = new Color(240, 240, 240);
    private final Color DARK_TEXT = new Color(50, 50, 55);
    
    // Animation timer
    private Timer fadeTimer;
    private float fadeAlpha = 0.0f;
    
    // Icon constants (using Unicode for simplicity)
    private static final String ICON_DASHBOARD = "📊";
    private static final String ICON_STUDENTS = "👨‍🎓";
    private static final String ICON_COURSES = "📚";
    private static final String ICON_GRADES = "📝";
    private static final String ICON_REPORTS = "📈";
    private static final String ICON_REFRESH = "🔄";
    private static final String ICON_SAVE = "💾";
    private static final String ICON_EXIT = "🚪";
    private static final String ICON_ABOUT = "ℹ️";
    
    /**
     * Constructor - Initialize the main frame
     */
    public MainFrame() {
        // Initialize services
        dataManager = new FileDataManager();
        gradeService = new GradeService();
        
        // Set up modern look and feel
        setupModernLookAndFeel();
        
        // Configure the frame with glass effect
        setTitle(Constants.WINDOW_TITLE);
        setSize(Constants.WINDOW_WIDTH + 100, Constants.WINDOW_HEIGHT + 100); // Slightly larger for modern UI
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        
        // Set glass-like background
        setContentPane(new GlassPanel());
        
        // Custom window decorations
        setUndecorated(true);
        getRootPane().setWindowDecorationStyle(JRootPane.FRAME);
        
        // Add window listener for close operation
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });
        
        // Initialize GUI components
        initializeComponents();
        
        // Start fade-in animation
        startFadeAnimation();
        
        // Set visible
        setVisible(true);
    }
    
    /**
     * Setup modern look and feel with custom styling
     */
    private void setupModernLookAndFeel() {
        try {
            // Use system look and feel as base
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            
            // Custom UI defaults for modern appearance
            UIManager.put("TabbedPane.background", new Color(0, 0, 0, 0));
            UIManager.put("TabbedPane.contentAreaColor", new Color(0, 0, 0, 0));
            UIManager.put("TabbedPane.selected", PRIMARY_BLUE);
            UIManager.put("TabbedPane.selectHighlight", PRIMARY_BLUE);
            UIManager.put("TabbedPane.tabAreaBackground", new Color(0, 0, 0, 50));
            UIManager.put("TabbedPane.borderHightlightColor", new Color(0, 0, 0, 0));
            UIManager.put("TabbedPane.focus", new Color(0, 0, 0, 0));
            
            // Menu styling
            UIManager.put("MenuBar.background", new Color(255, 255, 255, 180));
            UIManager.put("Menu.background", new Color(255, 255, 255, 180));
            UIManager.put("MenuItem.background", new Color(255, 255, 255, 180));
            UIManager.put("MenuItem.selectionBackground", new Color(PRIMARY_BLUE.getRed(), 
                                                                   PRIMARY_BLUE.getGreen(), 
                                                                   PRIMARY_BLUE.getBlue(), 100));
            
            // Ensure Swing components properly render custom painting
            UIManager.put("Button.background", new Color(255, 255, 255, 0));
            UIManager.put("Button.foreground", DARK_TEXT);
            UIManager.put("Button.border", BorderFactory.createEmptyBorder());
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Start fade-in animation for the entire window
     */
    private void startFadeAnimation() {
        fadeTimer = new Timer(20, e -> {
            if (fadeAlpha < 1.0f) {
                fadeAlpha += 0.05f;
                getContentPane().setBackground(new Color(0, 0, 0, (int)(fadeAlpha * 50)));
                repaint();
            } else {
                fadeTimer.stop();
            }
        });
        fadeTimer.start();
    }
    
    /**
     * Initialize all GUI components
     */
    private void initializeComponents() {
        // Create main container with glass effect
        JPanel mainContainer = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Frosted glass effect
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.92f));
                g2d.setColor(GLASS_BACKGROUND);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40);
                
                // Subtle border
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                g2d.setColor(new Color(200, 200, 200));
                g2d.setStroke(new BasicStroke(1));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 40, 40);
                
                g2d.dispose();
            }
        };
        mainContainer.setOpaque(false);
        mainContainer.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        // Create modern menu bar
        createModernMenuBar();
        
        // Create tabbed pane with custom UI
        createModernTabbedPane();
        
        // Add title bar with window controls
        mainContainer.add(createTitleBar(), BorderLayout.NORTH);
        mainContainer.add(tabbedPane, BorderLayout.CENTER);
        mainContainer.add(createEnhancedStatusBar(), BorderLayout.SOUTH);
        
        setContentPane(mainContainer);
    }
    
    /**
     * Create modern title bar with window controls
     */
    private JPanel createTitleBar() {
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setOpaque(false);
        titleBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        
        // Application title with gradient
        JLabel titleLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Gradient text
                Font titleFont = new Font("Segoe UI", Font.BOLD, 15);
                GradientPaint gradient = new GradientPaint(0, 0, PRIMARY_BLUE, 
                                                          getWidth(), 0, SECONDARY_TEAL);
                g2d.setFont(titleFont);
                g2d.setPaint(gradient);
                
                String title = Constants.APP_NAME;
                FontMetrics fm = g2d.getFontMetrics();
                int x = 0;
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                
                g2d.drawString(title, x, y);
                g2d.dispose();
            }
        };
        titleLabel.setPreferredSize(new Dimension(300, 40));
        
        // Window control buttons
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controlPanel.setOpaque(false);
        
        // Minimize button
        JButton minimizeBtn = createWindowControlButton("−", new Color(255, 193, 7));
        minimizeBtn.addActionListener(e -> setState(Frame.ICONIFIED));
        
        // Maximize/Restore button
        JButton maximizeBtn = createWindowControlButton("□", new Color(76, 175, 80));
        maximizeBtn.addActionListener(e -> {
            if (getExtendedState() == Frame.MAXIMIZED_BOTH) {
                setExtendedState(Frame.NORMAL);
                maximizeBtn.setText("□");
            } else {
                setExtendedState(Frame.MAXIMIZED_BOTH);
                maximizeBtn.setText("❐");
            }
        });
        
        // Close button
        JButton closeBtn = createWindowControlButton("×", new Color(244, 67, 54));
        closeBtn.addActionListener(e -> exitApplication());
        
        controlPanel.add(minimizeBtn);
        controlPanel.add(maximizeBtn);
        controlPanel.add(closeBtn);
        
        titleBar.add(titleLabel, BorderLayout.WEST);
        titleBar.add(controlPanel, BorderLayout.EAST);
        
        return titleBar;
    }
    
    /**
     * Create styled window control button
     */
    private JButton createWindowControlButton(String text, Color color) {
        return new JButton(text) {
            private float hoverAlpha = 0.0f;
            private Timer hoverTimer;
            
            {
                setFont(new Font("Segoe UI", Font.BOLD, 14));
                setForeground(Color.WHITE);
                setFocusPainted(false);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setCursor(new Cursor(Cursor.HAND_CURSOR));
                setPreferredSize(new Dimension(40, 30));
                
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
                
                // Base circle
                g2d.setColor(color);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                // Hover overlay
                if (hoverAlpha > 0) {
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, hoverAlpha * 0.3f));
                    g2d.setColor(Color.WHITE);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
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
    
    /**
     * Create modern menu bar with glass effect
     */
    private void createModernMenuBar() {
        menuBar = new JMenuBar() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Glass effect background
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.9f));
                g2d.setColor(GLASS_BACKGROUND);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                g2d.dispose();
            }
        };
        menuBar.setBorder(BorderFactory.createEmptyBorder(5, 20, 5, 20));
        
        // File Menu
        fileMenu = createStyledMenu("File", KeyEvent.VK_F);
        
        saveItem = createStyledMenuItem(ICON_SAVE + " Save All", KeyEvent.VK_S, 
                                       KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
        saveItem.addActionListener(e -> {
            dataManager.saveAllData();
            showNotification("All data saved successfully!");
        });
        
        refreshItem = createStyledMenuItem(ICON_REFRESH + " Refresh", KeyEvent.VK_R, 
                                         KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0));
        refreshItem.addActionListener(e -> {
            refreshCurrentPanel(tabbedPane.getSelectedIndex());
            showNotification("Data refreshed successfully!");
        });
        
        exitItem = createStyledMenuItem(ICON_EXIT + " Exit", KeyEvent.VK_X, 
                                       KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK));
        exitItem.addActionListener(e -> exitApplication());
        
        fileMenu.add(saveItem);
        fileMenu.add(refreshItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        // View Menu
        viewMenu = createStyledMenu("View", KeyEvent.VK_V);
        
        JMenuItem dashboardItem = createStyledMenuItem(ICON_DASHBOARD + " Dashboard", KeyEvent.VK_D, 
                                                      KeyStroke.getKeyStroke(KeyEvent.VK_1, InputEvent.CTRL_DOWN_MASK));
        JMenuItem studentsItem = createStyledMenuItem(ICON_STUDENTS + " Students", KeyEvent.VK_S, 
                                                     KeyStroke.getKeyStroke(KeyEvent.VK_2, InputEvent.CTRL_DOWN_MASK));
        JMenuItem coursesItem = createStyledMenuItem(ICON_COURSES + " Courses", KeyEvent.VK_C, 
                                                    KeyStroke.getKeyStroke(KeyEvent.VK_3, InputEvent.CTRL_DOWN_MASK));
        JMenuItem gradesItem = createStyledMenuItem(ICON_GRADES + " Grades", KeyEvent.VK_G, 
                                                   KeyStroke.getKeyStroke(KeyEvent.VK_4, InputEvent.CTRL_DOWN_MASK));
        JMenuItem reportsItem = createStyledMenuItem(ICON_REPORTS + " Reports", KeyEvent.VK_R, 
                                                    KeyStroke.getKeyStroke(KeyEvent.VK_5, InputEvent.CTRL_DOWN_MASK));
        
        dashboardItem.addActionListener(e -> tabbedPane.setSelectedIndex(0));
        studentsItem.addActionListener(e -> tabbedPane.setSelectedIndex(1));
        coursesItem.addActionListener(e -> tabbedPane.setSelectedIndex(2));
        gradesItem.addActionListener(e -> tabbedPane.setSelectedIndex(3));
        reportsItem.addActionListener(e -> tabbedPane.setSelectedIndex(4));
        
        viewMenu.add(dashboardItem);
        viewMenu.add(studentsItem);
        viewMenu.add(coursesItem);
        viewMenu.add(gradesItem);
        viewMenu.add(reportsItem);
        
        // Help Menu
        helpMenu = createStyledMenu("Help", KeyEvent.VK_H);
        aboutItem = createStyledMenuItem(ICON_ABOUT + " About", KeyEvent.VK_A, null);
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);
        
        // Add menus to menu bar
        menuBar.add(fileMenu);
        menuBar.add(viewMenu);
        menuBar.add(Box.createHorizontalGlue()); // Push help menu to right
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    /**
     * Create styled menu
     */
    private JMenu createStyledMenu(String text, int mnemonic) {
        JMenu menu = new JMenu(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Transparent background
                g2d.setColor(new Color(0, 0, 0, 0));
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        menu.setMnemonic(mnemonic);
        menu.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        menu.setForeground(DARK_TEXT);
        menu.setOpaque(false);
        return menu;
    }
    
    /**
     * Create styled menu item
     */
    private JMenuItem createStyledMenuItem(String text, int mnemonic, KeyStroke accelerator) {
        JMenuItem item = new JMenuItem(text, mnemonic) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getModel().isRollover()) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    
                    g2d.setColor(new Color(PRIMARY_BLUE.getRed(), 
                                          PRIMARY_BLUE.getGreen(), 
                                          PRIMARY_BLUE.getBlue(), 50));
                    g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 8, 8);
                    
                    g2d.dispose();
                }
            }
        };
        item.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        item.setForeground(DARK_TEXT);
        if (accelerator != null) {
            item.setAccelerator(accelerator);
        }
        item.setOpaque(false);
        item.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        return item;
    }
    
    /**
     * Create modern tabbed pane with custom styling
     */
    private void createModernTabbedPane() {
        tabbedPane = new JTabbedPane(JTabbedPane.TOP) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Transparent background
                g2d.setColor(new Color(0, 0, 0, 0));
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                g2d.dispose();
            }
        };
        
        // Custom tab UI
        tabbedPane.setUI(new ModernTabbedPaneUI());
        tabbedPane.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
        tabbedPane.setOpaque(false);
        
        // Create panels with modern styling
        dashboardPanel = new DashboardPanel(dataManager, gradeService);
        studentPanel = new StudentPanel(dataManager);
        coursePanel = new CoursePanel(dataManager);
        gradePanel = new GradePanel(dataManager, gradeService);
        reportPanel = new ReportPanel(dataManager, gradeService);
        
        // Add tabs with string titles
        tabbedPane.addTab("Dashboard", dashboardPanel);
        tabbedPane.addTab("Students", studentPanel);
        tabbedPane.addTab("Courses", coursePanel);
        tabbedPane.addTab("Grades", gradePanel);
        tabbedPane.addTab("Reports", reportPanel);
        
        // Set custom tab components with icons AFTER adding tabs
        for (int i = 0; i < tabbedPane.getTabCount(); i++) {
            String[] tabIcons = {ICON_DASHBOARD, ICON_STUDENTS, ICON_COURSES, ICON_GRADES, ICON_REPORTS};
            String[] tabNames = {"Dashboard", "Students", "Courses", "Grades", "Reports"};
            
            JPanel tabPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
            tabPanel.setOpaque(false);
            
            JLabel tabLabel = new JLabel(tabIcons[i] + " " + tabNames[i]);
            tabLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            tabLabel.setForeground(new Color(100, 100, 100));
            
            tabPanel.add(tabLabel);
            tabbedPane.setTabComponentAt(i, tabPanel);
        }
        
        // Add change listener with animation
        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            refreshCurrentPanel(selectedIndex);
            
            // Animate tab change
            animateTabChange(selectedIndex);
        });
    }
    
    /**
     * Animate tab change
     */
    private void animateTabChange(int newIndex) {
        Timer animationTimer = new Timer(10, null);
        animationTimer.addActionListener(new ActionListener() {
            private float progress = 0.0f;
            private final Color startColor = tabbedPane.getForegroundAt(newIndex);
            
            @Override
            public void actionPerformed(ActionEvent e) {
                if (progress < 1.0f) {
                    progress += 0.1f;
                    Color animatedColor = blendColors(Color.WHITE, startColor, progress);
                    tabbedPane.setForegroundAt(newIndex, animatedColor);
                    tabbedPane.repaint();
                } else {
                    animationTimer.stop();
                    tabbedPane.setForegroundAt(newIndex, startColor);
                }
            }
        });
        animationTimer.start();
    }
    
    /**
     * Blend two colors
     */
    private Color blendColors(Color c1, Color c2, float ratio) {
        int r = (int) (c1.getRed() * (1 - ratio) + c2.getRed() * ratio);
        int g = (int) (c1.getGreen() * (1 - ratio) + c2.getGreen() * ratio);
        int b = (int) (c1.getBlue() * (1 - ratio) + c2.getBlue() * ratio);
        return new Color(r, g, b);
    }
    
    /**
     * Create enhanced status bar with glass effect
     */
    private JPanel createEnhancedStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Glass effect
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.9f));
                g2d.setColor(GLASS_BACKGROUND);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Top border
                g2d.setColor(new Color(200, 200, 200, 100));
                g2d.setStroke(new BasicStroke(1));
                g2d.drawLine(0, 0, getWidth(), 0);
                
                g2d.dispose();
            }
        };
        statusBar.setOpaque(false);
        statusBar.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        // Status label
        JLabel statusLabel = new JLabel(Constants.APP_NAME + " • Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(100, 100, 100));
        
        // System info
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        infoPanel.setOpaque(false);
        
        JLabel memoryLabel = new JLabel("Memory: " + 
            (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024 * 1024) + "MB");
        memoryLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        memoryLabel.setForeground(new Color(150, 150, 150));
        
        JLabel timeLabel = new JLabel();
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        timeLabel.setForeground(new Color(150, 150, 150));
        
        // Update time every second
        Timer clockTimer = new Timer(1000, e -> {
            timeLabel.setText(java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")));
        });
        clockTimer.start();
        
        infoPanel.add(memoryLabel);
        infoPanel.add(timeLabel);
        
        statusBar.add(statusLabel, BorderLayout.WEST);
        statusBar.add(infoPanel, BorderLayout.EAST);
        
        return statusBar;
    }
    
    /**
     * Refresh the current panel
     */
    private void refreshCurrentPanel(int index) {
        switch (index) {
            case 0:
                dashboardPanel.refreshData();
                break;
            case 1:
                studentPanel.refreshData();
                break;
            case 2:
                coursePanel.refreshData();
                break;
            case 3:
                gradePanel.refreshData();
                break;
            case 4:
                reportPanel.refreshData();
                break;
        }
    }
    
    /**
     * Show notification with modern styling
     */
    private void showNotification(String message) {
        JDialog notification = new JDialog(this, "", true);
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
                
                // Border
                g2d.setColor(PRIMARY_BLUE);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 20, 20);
                
                g2d.dispose();
            }
        };
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel messageLabel = new JLabel("✓ " + message);
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        content.add(messageLabel, BorderLayout.CENTER);
        
        notification.add(content);
        
        // Auto-close after 2 seconds
        Timer closeTimer = new Timer(2000, e -> notification.dispose());
        closeTimer.setRepeats(false);
        closeTimer.start();
        
        notification.setVisible(true);
    }
    
    /**
     * Exit application with modern confirmation dialog
     */
    private void exitApplication() {
        JDialog confirmDialog = new JDialog(this, "Confirm Exit", true);
        confirmDialog.setSize(400, 200);
        confirmDialog.setLocationRelativeTo(this);
        confirmDialog.setUndecorated(true);
        
        JPanel content = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Glass background
                g2d.setColor(GLASS_BACKGROUND);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                
                // Border
                g2d.setColor(PRIMARY_BLUE);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 30, 30);
                
                g2d.dispose();
            }
        };
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        
        // Message
        JLabel message = new JLabel("<html><div style='text-align: center;'>" +
                                   "<h3>Exit Application?</h3>" +
                                   "<p style='color: #666;'>All data will be saved automatically.</p>" +
                                   "</div></html>");
        message.setHorizontalAlignment(SwingConstants.CENTER);
        message.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setOpaque(false);
        
        JButton yesButton = createDialogButton("Yes", PRIMARY_BLUE);
        yesButton.addActionListener(e -> {
            dataManager.saveAllData();
            confirmDialog.dispose();
            System.exit(0);
        });
        
        JButton noButton = createDialogButton("No", new Color(150, 150, 150));
        noButton.addActionListener(e -> confirmDialog.dispose());
        
        buttonPanel.add(yesButton);
        buttonPanel.add(noButton);
        
        content.add(message, BorderLayout.CENTER);
        content.add(buttonPanel, BorderLayout.SOUTH);
        
        confirmDialog.add(content);
        confirmDialog.setVisible(true);
    }
    
    /**
     * Create styled dialog button
     */
    private JButton createDialogButton(String text, Color color) {
        JButton button = new JButton(text) {
            private float hoverAlpha = 0.0f;
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Background
                g2d.setColor(color);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                // Hover effect
                if (getModel().isRollover()) {
                    g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
                    g2d.setColor(Color.WHITE);
                    g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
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
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        button.setPreferredSize(new Dimension(100, 40));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    /**
     * Show modern about dialog
     */
    private void showAboutDialog() {
        JDialog aboutDialog = new JDialog(this, "About", true);
        aboutDialog.setSize(500, 400);
        aboutDialog.setLocationRelativeTo(this);
        aboutDialog.setUndecorated(true);
        
        JPanel content = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Gradient background
                GradientPaint gradient = new GradientPaint(0, 0, PRIMARY_BLUE, 
                                                          getWidth(), getHeight(), SECONDARY_TEAL);
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                
                g2d.dispose();
            }
        };
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        
        // About content
        JPanel aboutContent = new JPanel();
        aboutContent.setLayout(new BoxLayout(aboutContent, BoxLayout.Y_AXIS));
        aboutContent.setOpaque(false);
        
        JLabel title = new JLabel(Constants.APP_NAME);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel version = new JLabel("Version " + Constants.APP_VERSION);
        version.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        version.setForeground(new Color(240, 240, 240));
        version.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JTextArea info = new JTextArea(
            Constants.UNIVERSITY_NAME + "\n" +
            Constants.DEPARTMENT + "\n\n" +
            "Course: ACSC 223 - Object Oriented Programming (Java 1)\n" +
            "Instructor: Charles David\n\n" +
            "© 2024 Chuka University. All rights reserved."
        );
        info.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        info.setForeground(new Color(240, 240, 240));
        info.setOpaque(false);
        info.setEditable(false);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);
        info.setAlignmentX(Component.CENTER_ALIGNMENT);
        info.setBorder(BorderFactory.createEmptyBorder(20, 0, 30, 0));
        
        JButton closeButton = createDialogButton("Close", Color.WHITE);
        closeButton.setForeground(PRIMARY_BLUE);
        closeButton.addActionListener(e -> aboutDialog.dispose());
        closeButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        aboutContent.add(title);
        aboutContent.add(Box.createVerticalStrut(10));
        aboutContent.add(version);
        aboutContent.add(Box.createVerticalStrut(30));
        aboutContent.add(info);
        aboutContent.add(Box.createVerticalStrut(20));
        aboutContent.add(closeButton);
        
        content.add(aboutContent, BorderLayout.CENTER);
        
        // Close button in top right
        JButton closeBtn = new JButton("×");
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 20));
        closeBtn.setForeground(Color.WHITE);
        closeBtn.setContentAreaFilled(false);
        closeBtn.setBorderPainted(false);
        closeBtn.setFocusPainted(false);
        closeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> aboutDialog.dispose());
        
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        topPanel.setOpaque(false);
        topPanel.add(closeBtn);
        
        content.add(topPanel, BorderLayout.NORTH);
        
        aboutDialog.add(content);
        aboutDialog.setVisible(true);
    }
    
    /**
     * Custom tabbed pane UI for modern appearance
     */
    private class ModernTabbedPaneUI extends javax.swing.plaf.basic.BasicTabbedPaneUI {
        @Override
        protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, 
                                         int x, int y, int w, int h, boolean isSelected) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            if (isSelected) {
                // Selected tab - gradient background
                GradientPaint gradient = new GradientPaint(x, y, PRIMARY_BLUE, 
                                                          x, y + h, PRIMARY_BLUE.darker());
                g2d.setPaint(gradient);
                g2d.fillRoundRect(x + 5, y + 2, w - 10, h - 2, 15, 15);
                
                // Tab text color
                tabPane.setForegroundAt(tabIndex, Color.WHITE);
            } else {
                // Unselected tab - glass effect
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
                g2d.setColor(GLASS_BACKGROUND);
                g2d.fillRoundRect(x + 5, y + 2, w - 10, h - 2, 15, 15);
                
                // Tab text color
                tabPane.setForegroundAt(tabIndex, new Color(100, 100, 100));
            }
            
            g2d.dispose();
        }
        
        @Override
        protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, 
                                     int x, int y, int w, int h, boolean isSelected) {
            // No borders for modern look
        }
        
        @Override
        protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
            // No content border
        }
        
        @Override
        protected int calculateTabWidth(int tabPlacement, int tabIndex, FontMetrics metrics) {
            return super.calculateTabWidth(tabPlacement, tabIndex, metrics) + 40;
        }
        
        @Override
        protected int calculateTabHeight(int tabPlacement, int tabIndex, int fontHeight) {
            return super.calculateTabHeight(tabPlacement, tabIndex, fontHeight) + 15;
        }
    }
    
    /**
     * Glass panel for background effect
     */
    private class GlassPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g.create();
            
            // Apply fade alpha
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, fadeAlpha));
            
            // Subtle gradient background
            GradientPaint gradient = new GradientPaint(0, 0, new Color(240, 245, 255), 
                                                      getWidth(), getHeight(), new Color(230, 240, 255));
            g2d.setPaint(gradient);
            g2d.fillRect(0, 0, getWidth(), getHeight());
            
            // Add noise texture for glass effect
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.03f));
            g2d.setColor(Color.WHITE);
            for (int i = 0; i < getWidth(); i += 3) {
                for (int j = 0; j < getHeight(); j += 3) {
                    if (Math.random() > 0.5) {
                        g2d.fillRect(i, j, 1, 1);
                    }
                }
            }
            
            g2d.dispose();
        }
    }
    
    /**
     * Main method - Application entry point
     */
    public static void main(String[] args) {
        // Use SwingUtilities.invokeLater for thread safety
        SwingUtilities.invokeLater(() -> {
            try {
                // Enable hardware acceleration if available
                System.setProperty("sun.java2d.opengl", "true");
                System.setProperty("sun.java2d.d3d", "true");
                
                // Set better font rendering
                System.setProperty("awt.useSystemAAFontSettings", "on");
                System.setProperty("swing.aatext", "true");
                
                // Create and show the main frame
                new MainFrame();
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, 
                    "Error starting application: " + e.getMessage(),
                    "Startup Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}