package com.chuka.gradesystem.gui;

import com.chuka.gradesystem.service.*;
import com.chuka.gradesystem.model.*;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * DashboardPanel - Modern Dashboard with Statistics and Visualizations
 *
 * Features:
 * - Card-based statistics with icons
 * - Interactive charts with smooth gradients
 * - Honor roll display with student photos placeholder
 * - Dark/Light mode friendly design
 * - Responsive layout
 *
 * @author Charles David
 * @course ACSC 223 - Object Oriented Programming (Java 1)
 */
public class DashboardPanel extends JPanel {

    private DataManager dataManager;
    private GradeService gradeService;
    private JPanel statsGridPanel;
    private JPanel honorRollPanel;
    private ChartPanel chartPanel;
    
    // Modern Color Scheme
    private final Color PRIMARY_COLOR = new Color(41, 128, 185);     // Blue
    private final Color SECONDARY_COLOR = new Color(52, 152, 219);   // Light Blue
    private final Color SUCCESS_COLOR = new Color(39, 174, 96);      // Green
    private final Color WARNING_COLOR = new Color(230, 126, 34);     // Orange
    private final Color DANGER_COLOR = new Color(231, 76, 60);       // Red
    private final Color INFO_COLOR = new Color(155, 89, 182);        // Purple
    private final Color DARK_COLOR = new Color(52, 73, 94);          // Dark Gray
    private final Color LIGHT_COLOR = new Color(236, 240, 241);      // Light Gray
    private final Color BACKGROUND_COLOR = new Color(245, 245, 245);
    
    // Fonts
    private Font titleFont;
    private Font cardTitleFont;
    private Font cardValueFont;
    private Font regularFont;
    
    public DashboardPanel(DataManager dataManager, GradeService gradeService) {
        this.dataManager = dataManager;
        this.gradeService = gradeService;
        initializeFonts();
        initializeUi();
        refreshData();
    }
    
    private void initializeFonts() {
        try {
            titleFont = new Font("Segoe UI", Font.BOLD, 28);
            cardTitleFont = new Font("Segoe UI Semibold", Font.PLAIN, 14);
            cardValueFont = new Font("Segoe UI", Font.BOLD, 36);
            regularFont = new Font("Segoe UI", Font.PLAIN, 13);
        } catch (Exception e) {
            titleFont = new Font("Arial", Font.BOLD, 28);
            cardTitleFont = new Font("Arial", Font.BOLD, 14);
            cardValueFont = new Font("Arial", Font.BOLD, 36);
            regularFont = new Font("Arial", Font.PLAIN, 13);
        }
    }
    
    private void initializeUi() {
        setLayout(new BorderLayout(0, 0));
        setBackground(BACKGROUND_COLOR);
        
        // Create main container with padding
        JPanel mainContainer = new JPanel(new BorderLayout(20, 20));
        mainContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        mainContainer.setBackground(BACKGROUND_COLOR);
        
        // Header Panel
        mainContainer.add(createHeaderPanel(), BorderLayout.NORTH);
        
        // Content Panel
        mainContainer.add(createContentPanel(), BorderLayout.CENTER);
        
        add(mainContainer);
        
        // Set minimum size
        setMinimumSize(new Dimension(1000, 700));
    }
    
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(BACKGROUND_COLOR);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        
        // Title with icon
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titlePanel.setBackground(BACKGROUND_COLOR);
        
        // Icon label (using emoji or unicode character)
        JLabel iconLabel = new JLabel("📊");
        iconLabel.setFont(new Font(titleFont.getName(), Font.PLAIN, 32));
        
        JLabel titleLabel = new JLabel("Academic Dashboard");
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(DARK_COLOR);
        
        JLabel subtitleLabel = new JLabel("Comprehensive Academic Performance Overview");
        subtitleLabel.setFont(regularFont);
        subtitleLabel.setForeground(new Color(100, 100, 100));
        
        titlePanel.add(iconLabel);
        titlePanel.add(titleLabel);
        
        // Refresh button
        JButton refreshButton = createIconButton("🔄 Refresh", PRIMARY_COLOR);
        refreshButton.addActionListener(e -> {
            refreshButton.setEnabled(false);
            SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    refreshData();
                    return null;
                }
                
                @Override
                protected void done() {
                    refreshButton.setEnabled(true);
                }
            };
            worker.execute();
        });
        
        headerPanel.add(titlePanel, BorderLayout.WEST);
        headerPanel.add(refreshButton, BorderLayout.EAST);
        
        return headerPanel;
    }
    
 private JPanel createContentPanel() {
    JPanel contentPanel = new JPanel(new GridBagLayout());
    contentPanel.setOpaque(false);

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.fill = GridBagConstraints.BOTH;
    gbc.weightx = 1.0;


    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.gridwidth = 2;
    gbc.weighty = 0.075; 
    gbc.insets = new Insets(0, 0, 10, 0);
    contentPanel.add(createStatsPanel(), gbc);


    gbc.gridx = 0;
    gbc.gridy = 1;
    gbc.gridwidth = 1;
    gbc.weightx = 0.6; // 60% width
    gbc.weighty = 3; 
    gbc.insets = new Insets(0, 0, 0, 5);
    contentPanel.add(createChartsPanel(), gbc);

  
    gbc.gridx = 1;
    gbc.gridy = 1;
    gbc.gridwidth = 1;
    gbc.weightx = 0.4; 
    gbc.weighty = 0.5; 
    gbc.insets = new Insets(0, 0, 0, 0);
    contentPanel.add(createHonorRollPanel(), gbc);

    return contentPanel;
}

    
    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 6, 15, 0));
        statsPanel.setBackground(BACKGROUND_COLOR);
        
        // Create stat cards
        statsGridPanel = new JPanel(new GridLayout(1, 6, 15, 0));
        statsGridPanel.setBackground(BACKGROUND_COLOR);
        
        // Add placeholder cards
        for (int i = 0; i < 6; i++) {
            statsGridPanel.add(createStatCardPlaceholder());
        }
        
        statsPanel.add(statsGridPanel);
        return statsPanel;
    }
    
    private JPanel createStatCard(String title, String value, String icon, Color color) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Icon and title panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        topPanel.setBackground(Color.WHITE);
        
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        iconLabel.setForeground(color);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(cardTitleFont);
        titleLabel.setForeground(new Color(100, 100, 100));
        
        topPanel.add(iconLabel);
        topPanel.add(Box.createHorizontalStrut(10));
        topPanel.add(titleLabel);
        
        // Value label
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(cardValueFont);
        valueLabel.setForeground(DARK_COLOR);
        
        // Trend indicator (placeholder)
        JLabel trendLabel = new JLabel("↗ +5%");
        trendLabel.setFont(regularFont);
        trendLabel.setForeground(SUCCESS_COLOR);
        
        card.add(topPanel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(trendLabel, BorderLayout.SOUTH);
        
        // Add hover effect
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(color, 2),
                    BorderFactory.createEmptyBorder(19, 19, 19, 19)
                ));
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                    BorderFactory.createEmptyBorder(20, 20, 20, 20)
                ));
            }
        });
        
        return card;
    }
    
    private JPanel createStatCardPlaceholder() {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel loadingLabel = new JLabel("Loading...", SwingConstants.CENTER);
        loadingLabel.setFont(regularFont);
        loadingLabel.setForeground(new Color(150, 150, 150));
        
        card.add(loadingLabel, BorderLayout.CENTER);
        return card;
    }
    
    private JPanel createChartsPanel() {
        JPanel chartsPanel = new JPanel(new BorderLayout());
        chartsPanel.setBackground(BACKGROUND_COLOR);
        
        // Chart container with shadow effect
        JPanel chartContainer = new JPanel(new BorderLayout());
        chartContainer.setBackground(Color.WHITE);
        chartContainer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Chart header
        JPanel chartHeader = new JPanel(new BorderLayout());
        chartHeader.setBackground(Color.WHITE);
        chartHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        
        JLabel chartTitle = new JLabel("Course Performance");
        chartTitle.setFont(new Font(titleFont.getName(), Font.BOLD, 18));
        chartTitle.setForeground(DARK_COLOR);
        
        JLabel chartSubtitle = new JLabel("Average scores across all courses");
        chartSubtitle.setFont(regularFont);
        chartSubtitle.setForeground(new Color(150, 150, 150));
        
        chartHeader.add(chartTitle, BorderLayout.WEST);
        chartHeader.add(chartSubtitle, BorderLayout.EAST);
        
        // Chart panel
        chartPanel = new ChartPanel();
        
        chartContainer.add(chartHeader, BorderLayout.NORTH);
        chartContainer.add(chartPanel, BorderLayout.CENTER);
        
        chartsPanel.add(chartContainer);
        return chartsPanel;
    }
    
    private JPanel createHonorRollPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BACKGROUND_COLOR);
        
        // Honor roll container
        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(Color.WHITE);
        container.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        
        JLabel titleLabel = new JLabel("🏆 Honor Roll");
        titleLabel.setFont(new Font(titleFont.getName(), Font.BOLD, 18));
        titleLabel.setForeground(DARK_COLOR);
        
        JLabel criteriaLabel = new JLabel("GPA ≥ 3.5");
        criteriaLabel.setFont(regularFont);
        criteriaLabel.setForeground(SUCCESS_COLOR);
        criteriaLabel.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));
        criteriaLabel.setBackground(new Color(39, 174, 96, 20));
        criteriaLabel.setOpaque(true);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(criteriaLabel, BorderLayout.EAST);
        
        // Honor roll content
        honorRollPanel = new JPanel();
        honorRollPanel.setLayout(new BoxLayout(honorRollPanel, BoxLayout.Y_AXIS));
        honorRollPanel.setBackground(Color.WHITE);
        
        JScrollPane scrollPane = new JScrollPane(honorRollPanel);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        container.add(headerPanel, BorderLayout.NORTH);
        container.add(scrollPane, BorderLayout.CENTER);
        
        mainPanel.add(container);
        return mainPanel;
    }
    
    private JButton createIconButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font(cardTitleFont.getName(), Font.PLAIN, 13));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 1),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    public void refreshData() {
        // Clear previous content
        statsGridPanel.removeAll();
        honorRollPanel.removeAll();
        
        try {
            // Fetch data
            List<Student> students = dataManager.loadAllStudents();
            List<Course> courses = dataManager.getAllCourses();
            List<Grade> grades = dataManager.loadAllGrades();
            
            int totalStudents = students.size();
            int totalCourses = courses.size();
            int totalGrades = grades.size();
            double averageGPA = calculateAverageGPA(students);
            
            // Calculate honor roll students
            List<Student> honorRollStudents = getHonorRollStudents(students);
            int honorRollCount = honorRollStudents.size();
            
            // Calculate course performance for chart
            Map<String, Double> courseAverages = calculateCourseAverages(grades);
            
            // Create stat cards with icons
            statsGridPanel.add(createStatCard("Total Students", 
                String.valueOf(totalStudents), "👥", PRIMARY_COLOR));
            
            statsGridPanel.add(createStatCard("Total Courses", 
                String.valueOf(totalCourses), "📚", SECONDARY_COLOR));
            
            statsGridPanel.add(createStatCard("Total Grades", 
                String.valueOf(totalGrades), "📝", INFO_COLOR));
            
            statsGridPanel.add(createStatCard("Average GPA", 
                String.format("%.2f", averageGPA), "⭐", SUCCESS_COLOR));
            
            statsGridPanel.add(createStatCard("Honor Roll", 
                String.valueOf(honorRollCount), "🏆", WARNING_COLOR));
            
            statsGridPanel.add(createStatCard("Active Courses", 
                String.valueOf(courseAverages.size()), "📊", DANGER_COLOR));
            
            // Update honor roll display
            updateHonorRollDisplay(honorRollStudents);
            
            // Update chart
            chartPanel.updateChartData(courseAverages);
            
            // Revalidate and repaint
            statsGridPanel.revalidate();
            statsGridPanel.repaint();
            honorRollPanel.revalidate();
            honorRollPanel.repaint();
            chartPanel.repaint();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error loading dashboard data: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private double calculateAverageGPA(List<Student> students) {
        if (students.isEmpty()) {
            return 0.0;
        }
        
        double totalGPA = 0.0;
        int count = 0;
        
        for (Student student : students) {
            try {
                double gpa = gradeService.calculateCGPA(student);
                if (gpa >= 0) {
                    totalGPA += gpa;
                    count++;
                }
            } catch (Exception e) {
                // Skip students with calculation errors
            }
        }
        
        return count > 0 ? totalGPA / count : 0.0;
    }
    
    private List<Student> getHonorRollStudents(List<Student> students) {
        List<Student> honorRoll = new java.util.ArrayList<>();
        
        for (Student student : students) {
            try {
                double gpa = gradeService.calculateCGPA(student);
                if (gpa >= 3.5) {
                    honorRoll.add(student);
                }
            } catch (Exception e) {
                // Skip students with calculation errors
            }
        }
        
        // Sort by GPA descending
        honorRoll.sort((s1, s2) -> {
            try {
                double gpa1 = gradeService.calculateCGPA(s1);
                double gpa2 = gradeService.calculateCGPA(s2);
                return Double.compare(gpa2, gpa1);
            } catch (Exception e) {
                return 0;
            }
        });
        
        return honorRoll;
    }
    
    private Map<String, Double> calculateCourseAverages(List<Grade> grades) {
        Map<String, CourseStats> stats = new HashMap<>();
        
        for (Grade grade : grades) {
            String courseCode = grade.getCourse().getCourseCode();
            CourseStats courseStat = stats.getOrDefault(courseCode, new CourseStats());
            courseStat.totalScore += grade.getScore();
            courseStat.count++;
            stats.put(courseCode, courseStat);
        }
        
        Map<String, Double> averages = new HashMap<>();
        for (Map.Entry<String, CourseStats> entry : stats.entrySet()) {
            averages.put(entry.getKey(), entry.getValue().getAverage());
        }
        
        return averages;
    }
    
    private void updateHonorRollDisplay(List<Student> honorRollStudents) {
        honorRollPanel.removeAll();
        
        if (honorRollStudents.isEmpty()) {
            JPanel emptyPanel = new JPanel(new BorderLayout());
            emptyPanel.setBackground(Color.WHITE);
            emptyPanel.setBorder(BorderFactory.createEmptyBorder(50, 0, 50, 0));
            
            JLabel emptyLabel = new JLabel("No honor roll students yet", SwingConstants.CENTER);
            emptyLabel.setFont(regularFont);
            emptyLabel.setForeground(new Color(150, 150, 150));
            
            JLabel subLabel = new JLabel("(GPA ≥ 3.5 required)", SwingConstants.CENTER);
            subLabel.setFont(regularFont);
            subLabel.setForeground(new Color(200, 200, 200));
            
            emptyPanel.add(emptyLabel, BorderLayout.CENTER);
            emptyPanel.add(subLabel, BorderLayout.SOUTH);
            honorRollPanel.add(emptyPanel);
            return;
        }
        
        for (Student student : honorRollStudents) {
            try {
                double gpa = gradeService.calculateCGPA(student);
                honorRollPanel.add(createStudentCard(student, gpa));
                honorRollPanel.add(Box.createVerticalStrut(10));
            } catch (Exception e) {
                // Skip students with calculation errors
            }
        }
    }
    
    private JPanel createStudentCard(Student student, double gpa) {
        JPanel card = new JPanel(new BorderLayout(15, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Avatar placeholder
        JLabel avatarLabel = new JLabel("👨‍🎓");
        avatarLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        avatarLabel.setPreferredSize(new Dimension(50, 50));
        
        // Student info
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        
        JLabel nameLabel = new JLabel(student.getName());
        nameLabel.setFont(new Font(cardTitleFont.getName(), Font.BOLD, 14));
        nameLabel.setForeground(DARK_COLOR);
        
        JLabel idLabel = new JLabel("ID: " + student.getStudentId());
        idLabel.setFont(regularFont);
        idLabel.setForeground(new Color(150, 150, 150));
        
        infoPanel.add(nameLabel);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(idLabel);
        
        // GPA badge
        JLabel gpaBadge = new JLabel(String.format("%.2f", gpa));
        gpaBadge.setFont(new Font(cardTitleFont.getName(), Font.BOLD, 16));
        gpaBadge.setForeground(Color.WHITE);
        gpaBadge.setBackground(SUCCESS_COLOR);
        gpaBadge.setOpaque(true);
        gpaBadge.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        
        card.add(avatarLabel, BorderLayout.WEST);
        card.add(infoPanel, BorderLayout.CENTER);
        card.add(gpaBadge, BorderLayout.EAST);
        
        // Add hover effect
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBackground(new Color(248, 248, 248));
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBackground(Color.WHITE);
            }
        });
        
        return card;
    }
    
    private static class CourseStats {
        double totalScore;
        int count;
        
        double getAverage() {
            return count == 0 ? 0 : totalScore / count;
        }
    }
    
    /**
     * Enhanced Chart Panel with Modern Design
     */
    private class ChartPanel extends JPanel {
        private Map<String, Double> courseAverages;
        private final Color[] CHART_COLORS = {
            new Color(41, 128, 185),   // Blue
            new Color(52, 152, 219),   // Light Blue
            new Color(39, 174, 96),    // Green
            new Color(230, 126, 34),   // Orange
            new Color(231, 76, 60),    // Red
            new Color(155, 89, 182),   // Purple
            new Color(52, 73, 94),     // Dark Gray
            new Color(236, 240, 241)   // Light Gray
        };
        
        public ChartPanel() {
            setBackground(Color.WHITE);
            courseAverages = new HashMap<>();
        }
        
        public void updateChartData(Map<String, Double> data) {
            this.courseAverages = data;
            repaint();
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            
            if (courseAverages.isEmpty()) {
                drawNoDataMessage(g2d);
                return;
            }
            
            drawBarChart(g2d);
        }
        
        private void drawNoDataMessage(Graphics2D g2d) {
            g2d.setColor(new Color(200, 200, 200));
            g2d.setFont(new Font(regularFont.getName(), Font.ITALIC, 14));
            String message = "No grade data available for visualization";
            FontMetrics fm = g2d.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(message)) / 2;
            int y = getHeight() / 2;
            g2d.drawString(message, x, y);
        }
        
        private void drawBarChart(Graphics2D g2d) {
            int width = getWidth();
            int height = getHeight();
            
            // Chart dimensions
            int marginLeft = 70;
            int marginRight = 40;
            int marginTop = 40;
            int marginBottom = 60;
            
            int chartWidth = width - marginLeft - marginRight;
            int chartHeight = height - marginTop - marginBottom;
            int chartBottom = height - marginBottom;
            int chartTop = marginTop;
            
            // Get course codes and values
            List<String> courseCodes = new java.util.ArrayList<>(courseAverages.keySet());
            int barCount = courseCodes.size();
            
            if (barCount == 0) return;
            
            int barWidth = Math.min(50, chartWidth / barCount - 15);
            int barSpacing = (chartWidth - (barCount * barWidth)) / (barCount + 1);
            
            // Find maximum value for scaling
            double maxValue = 0;
            for (Double value : courseAverages.values()) {
                if (value > maxValue) maxValue = value;
            }
            if (maxValue == 0) maxValue = 100;
            
            // Draw grid lines
            g2d.setColor(new Color(240, 240, 240));
            g2d.setStroke(new BasicStroke(1));
            for (int i = 0; i <= 5; i++) {
                int y = chartBottom - (i * chartHeight / 5);
                g2d.drawLine(marginLeft, y, width - marginRight, y);
            }
            
            // Draw bars
            int x = marginLeft + barSpacing;
            for (int i = 0; i < barCount; i++) {
                String courseCode = courseCodes.get(i);
                double value = courseAverages.get(courseCode);
                int barHeight = (int) ((value / maxValue) * chartHeight);
                
                // Draw bar with gradient
                Color barColor = CHART_COLORS[i % CHART_COLORS.length];
                GradientPaint gradient = new GradientPaint(
                    x, chartBottom, barColor.darker(),
                    x, chartBottom - barHeight, barColor.brighter()
                );
                g2d.setPaint(gradient);
                
                // Draw rounded bar
                int arc = 8;
                g2d.fillRoundRect(x, chartBottom - barHeight, barWidth, barHeight, arc, arc);
                
                // Draw value on top
                g2d.setColor(DARK_COLOR);
                g2d.setFont(new Font(regularFont.getName(), Font.BOLD, 11));
                String valueStr = String.format("%.1f", value);
                FontMetrics fm = g2d.getFontMetrics();
                int valueWidth = fm.stringWidth(valueStr);
                g2d.drawString(valueStr, x + (barWidth - valueWidth) / 2, 
                              chartBottom - barHeight - 5);
                
                // Draw course code label
                String displayCode = courseCode;
                if (courseCode.length() > 8) {
                    displayCode = courseCode.substring(0, 8) + "..";
                }
                int codeWidth = fm.stringWidth(displayCode);
                g2d.drawString(displayCode, x + (barWidth - codeWidth) / 2, 
                              chartBottom + 20);
                
                x += barWidth + barSpacing;
            }
            
            // Draw axes
            g2d.setColor(new Color(150, 150, 150));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawLine(marginLeft, chartTop, marginLeft, chartBottom);
            g2d.drawLine(marginLeft, chartBottom, width - marginRight, chartBottom);
            
            // Draw Y-axis labels
            g2d.setFont(new Font(regularFont.getName(), Font.PLAIN, 11));
            for (int i = 0; i <= 5; i++) {
                int y = chartBottom - (i * chartHeight / 5);
                g2d.setColor(new Color(150, 150, 150));
                g2d.drawLine(marginLeft - 5, y, marginLeft, y);
                
                String label = String.format("%.0f", (maxValue * i / 5));
                FontMetrics fm = g2d.getFontMetrics();
                int labelWidth = fm.stringWidth(label);
                g2d.drawString(label, marginLeft - labelWidth - 10, y + 4);
            }
            
            // Draw axis titles
            g2d.setColor(new Color(100, 100, 100));
            g2d.setFont(new Font(regularFont.getName(), Font.BOLD, 12));
            
            // X-axis title
            String xTitle = "Courses";
            FontMetrics fm = g2d.getFontMetrics();
            int xTitleWidth = fm.stringWidth(xTitle);
            g2d.drawString(xTitle, marginLeft + (chartWidth - xTitleWidth) / 2, height - 15);
            
            // Y-axis title (rotated)
            String yTitle = "Average Score";
            g2d.rotate(-Math.PI / 2);
            g2d.drawString(yTitle, -height + marginBottom + (chartHeight - fm.stringWidth(yTitle)) / 2, marginLeft - 25);
            g2d.rotate(Math.PI / 2);
        }
    }
}