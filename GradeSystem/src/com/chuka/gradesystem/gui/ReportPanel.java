package com.chuka.gradesystem.gui;

import com.chuka.gradesystem.model.*;
import com.chuka.gradesystem.service.*;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.text.DecimalFormat;
import java.util.List;

/**
 * ReportPanel - Modern Report Generation Interface
 *
 * Features:
 * - Glassmorphism design with frosted glass effects
 * - Modern controls with icons
 * - Enhanced text area with syntax highlighting
 * - Gradient buttons with hover effects
 * - Professional color scheme
 *
 * @author Charles David
 */
public class ReportPanel extends JPanel {
    private DataManager dataManager;
    private GradeService gradeService;
    
    // UI Components
    private JComboBox<Student> studentComboBox;
    private JButton generateButton;
    private JButton exportButton;
    private JButton printButton;
    private JTextArea reportTextArea;
    private JScrollPane reportScrollPane;
    private JLabel statusLabel;
    private JLabel statsLabel;
    
    // Current student and report
    private Student currentStudent;
    private String currentReport;
    
    // Modern Color Palette
    private final Color GLASS_BACKGROUND = new Color(255, 255, 255, 180);
    private final Color PRIMARY_BLUE = new Color(41, 128, 185);
    private final Color SECONDARY_TEAL = new Color(0, 150, 136);
    private final Color SUCCESS_COLOR = new Color(39, 174, 96);
    private final Color WARNING_COLOR = new Color(230, 126, 34);
    private final Color DANGER_COLOR = new Color(231, 76, 60);
    private final Color INFO_COLOR = new Color(155, 89, 182);
    private final Color DARK_COLOR = new Color(52, 73, 94);
    private final Color LIGHT_COLOR = new Color(236, 240, 241);
    private final Color BACKGROUND_COLOR = new Color(245, 245, 245);
    
    public ReportPanel(DataManager dataManager, GradeService gradeService) {
        this.dataManager = dataManager;
        this.gradeService = gradeService;
        this.currentReport = "";
        
        setLayout(new BorderLayout(20, 20));
        setBackground(BACKGROUND_COLOR);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        initializeComponents();
        buildUI();
        loadStudentData();
    }
    
    private void initializeComponents() {
        // Student selection combobox with modern styling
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
                            setText("👨‍🎓 " + ((Student) value).getName() + " (" + ((Student) value).getStudentId() + ")");
                        }
                        return this;
                    }
                });
            }
        };
        
        studentComboBox.addActionListener(e -> {
            currentStudent = (Student) studentComboBox.getSelectedItem();
            if (currentStudent != null && !"No Students".equals(currentStudent.getName())) {
                statusLabel.setText("📋 Selected: " + currentStudent.getName());
            }
        });
        
        // Create modern buttons with icons
        generateButton = createModernButton("📄 Generate Transcript", INFO_COLOR);
        generateButton.addActionListener(e -> generateTranscript());
        
        exportButton = createModernButton("💾 Export to File", SUCCESS_COLOR);
        exportButton.addActionListener(e -> exportReportToFile());
        exportButton.setEnabled(false);
        
        printButton = createModernButton("🖨️ Print Report", WARNING_COLOR);
        printButton.addActionListener(e -> printReport());
        printButton.setEnabled(false);
        
        // Report text area with modern styling
        reportTextArea = new JTextArea() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Glass background
                g2d.setColor(GLASS_BACKGROUND);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        
        reportTextArea.setEditable(false);
        reportTextArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        reportTextArea.setForeground(DARK_COLOR);
        reportTextArea.setLineWrap(true);
        reportTextArea.setWrapStyleWord(true);
        reportTextArea.setMargin(new Insets(15, 15, 15, 15));
        reportTextArea.setCaretColor(PRIMARY_BLUE);
        
        // Glass scroll pane
        reportScrollPane = new JScrollPane(reportTextArea) {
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
        reportScrollPane.setOpaque(false);
        reportScrollPane.getViewport().setOpaque(false);
        reportScrollPane.setBorder(BorderFactory.createEmptyBorder());
        
        // Status label with modern styling
        statusLabel = new JLabel("📊 Select a student and generate transcript");
        statusLabel.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
        statusLabel.setForeground(PRIMARY_BLUE);
        
        // Stats label
        statsLabel = new JLabel();
        statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statsLabel.setForeground(new Color(100, 100, 100));
    }
    
    private void buildUI() {
        // Create main container with glass effect
        JPanel mainContainer = new JPanel(new BorderLayout(20, 20)) {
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
        mainContainer.setOpaque(false);
        
        // Top panel for controls with glass effect
        JPanel topPanel = createGlassPanel();
        topPanel.setLayout(new GridBagLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200, 100), 1),
            "🎯 Report Controls"
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Row 1: Student selection
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel studentLabel = new JLabel("👨‍🎓 Select Student:");
        studentLabel.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
        studentLabel.setForeground(new Color(80, 80, 80));
        topPanel.add(studentLabel, gbc);
        
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        topPanel.add(studentComboBox, gbc);
        
        // Row 2: Buttons
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.weightx = 0;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(generateButton);
        buttonPanel.add(exportButton);
        buttonPanel.add(printButton);
        topPanel.add(buttonPanel, gbc);
        
        // Row 3: Status
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        topPanel.add(statusLabel, gbc);
        
        // Report panel with glass effect
        JPanel reportContainer = new JPanel(new BorderLayout()) {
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
        reportContainer.setOpaque(false);
        reportContainer.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        reportContainer.add(reportScrollPane, BorderLayout.CENTER);
        
        // Statistics panel with glass effect
        JPanel statsPanel = createGlassPanel();
        statsPanel.setLayout(new BorderLayout());
        statsPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        updateStatistics();
        
        statsPanel.add(statsLabel, BorderLayout.CENTER);
        
        // Assemble main container
        mainContainer.add(topPanel, BorderLayout.NORTH);
        mainContainer.add(reportContainer, BorderLayout.CENTER);
        mainContainer.add(statsPanel, BorderLayout.SOUTH);
        
        add(mainContainer);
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
    
    private void loadStudentData() {
        // Load students from DataManager
        List<Student> students = dataManager.loadAllStudents();
        studentComboBox.removeAllItems();
        
        if (students.isEmpty()) {
            // Add a placeholder item
            studentComboBox.addItem(new Student() {
                @Override
                public String toString() {
                    return "📭 No Students Found";
                }
                
                @Override
                public String getName() {
                    return "No Students";
                }
                
                @Override
                public String getStudentId() {
                    return "N/A";
                }
                
                @Override
                public String getDepartment() {
                    return "N/A";
                }
            });
            generateButton.setEnabled(false);
            statusLabel.setText("📭 No students available. Please add students first.");
        } else {
            for (Student student : students) {
                studentComboBox.addItem(student);
            }
            generateButton.setEnabled(true);
            
            // Select first student if available
            if (studentComboBox.getItemCount() > 0) {
                studentComboBox.setSelectedIndex(0);
                currentStudent = (Student) studentComboBox.getSelectedItem();
                statusLabel.setText("✅ Ready - " + currentStudent.getName() + " selected");
            }
        }
        
        updateStatistics();
    }
    
    private void updateStatistics() {
        // Load statistics
        List<Student> students = dataManager.loadAllStudents();
        List<Course> courses = dataManager.getAllCourses();
        List<Grade> grades = dataManager.loadAllGrades();
        
        String statsText = String.format("📊 Students: %d | 📚 Courses: %d | 📝 Grades: %d",
                students.size(), courses.size(), grades.size());
        
        if (currentStudent != null && !"No Students".equals(currentStudent.getName())) {
            List<Grade> studentGrades = dataManager.getGradesByStudent(currentStudent.getStudentId());
            if (studentGrades != null && !studentGrades.isEmpty()) {
                double gpa = gradeService.calculateCGPA(currentStudent);
                statsText += String.format(" | 🎯 Current Student GPA: %.2f", gpa);
            }
        }
        
        statsLabel.setText(statsText);
    }
    
    private void generateTranscript() {
        if (currentStudent == null) {
            showNotification("Please select a student first", WARNING_COLOR);
            return;
        }
        
        // Check if this is the placeholder "No Students Found" item
        if ("No Students".equals(currentStudent.getName())) {
            showNotification("No students available. Please add students first.", WARNING_COLOR);
            return;
        }
        
        try {
            // Get student's grades using DataManager
            List<Grade> studentGrades = dataManager.getGradesByStudent(currentStudent.getStudentId());
            
            if (studentGrades == null || studentGrades.isEmpty()) {
                String noGradesReport = 
                    "=".repeat(60) + "\n" +
                    "           NO GRADES TRANSCRIPT\n" +
                    "=".repeat(60) + "\n\n" +
                    "STUDENT INFORMATION\n" +
                    "-".repeat(40) + "\n" +
                    "Name: " + currentStudent.getName() + "\n" +
                    "ID: " + currentStudent.getStudentId() + "\n" +
                    "Department: " + currentStudent.getDepartment() + "\n\n" +
                    "STATUS\n" +
                    "-".repeat(40) + "\n" +
                    "This student has no recorded grades yet.\n" +
                    "Please add grades through the Grades tab.\n\n" +
                    "=".repeat(60) + "\n" +
                    "Generated on: " + new java.util.Date() + "\n" +
                    "=".repeat(60);
                
                currentReport = noGradesReport;
                reportTextArea.setText(currentReport);
                exportButton.setEnabled(false);
                printButton.setEnabled(false);
                return;
            }
            
            // Generate report with enhanced formatting
            currentReport = generateEnhancedReportContent(currentStudent, studentGrades);
            reportTextArea.setText(currentReport);
            
            // Enable export and print buttons
            exportButton.setEnabled(true);
            printButton.setEnabled(true);
            
            // Update status
            statusLabel.setText("✅ Transcript generated for " + currentStudent.getName());
            showNotification("Transcript generated successfully!", SUCCESS_COLOR);
            
            // Update statistics
            updateStatistics();
            
        } catch (Exception e) {
            showNotification("Error generating transcript: " + e.getMessage(), DANGER_COLOR);
            statusLabel.setText("❌ Error generating transcript");
        }
    }
    
    private String generateEnhancedReportContent(Student student, List<Grade> grades) {
        StringBuilder report = new StringBuilder();
        DecimalFormat df = new DecimalFormat("0.00");
        
        // Calculate statistics
        double cgpa = gradeService.calculateCGPA(student);
        int totalCredits = gradeService.calculateTotalCredits(grades);
        boolean isHonorRoll = gradeService.isHonorRoll(student);
        String classStanding = gradeService.getClassStanding(cgpa);
        
        // Enhanced Header with visual elements
        report.append("╔══════════════════════════════════════════════════════════╗\n");
        report.append("║                  ACADEMIC TRANSCRIPT                      ║\n");
        report.append("╠══════════════════════════════════════════════════════════╣\n\n");
        
        // Student Information Box
        report.append("┌──────────────────────────────────────────────────────────┐\n");
        report.append("│                     STUDENT INFORMATION                   │\n");
        report.append("├──────────────────────────────────────────────────────────┤\n");
        report.append(String.format("│ %-56s │\n", "Name: " + student.getName()));
        report.append(String.format("│ %-56s │\n", "ID: " + student.getStudentId()));
        report.append(String.format("│ %-56s │\n", "Department: " + student.getDepartment()));
        report.append("└──────────────────────────────────────────────────────────┘\n\n");
        
        // Academic Summary Box
        report.append("┌──────────────────────────────────────────────────────────┐\n");
        report.append("│                     ACADEMIC SUMMARY                     │\n");
        report.append("├──────────────────────────────────────────────────────────┤\n");
        report.append(String.format("│ %-56s │\n", "Cumulative GPA (CGPA): " + String.format("%.2f", cgpa)));
        report.append(String.format("│ %-56s │\n", "Class Standing: " + classStanding));
        report.append(String.format("│ %-56s │\n", "Total Credits: " + totalCredits));
        report.append(String.format("│ %-56s │\n", "Honor Roll Status: " + (isHonorRoll ? "★ YES ★" : "NO")));
        report.append(String.format("│ %-56s │\n", "Courses Completed: " + grades.size()));
        report.append("└──────────────────────────────────────────────────────────┘\n\n");
        
        // Course Grades Table
        report.append("┌─────────────────────────────────────────────────────────────────────────────────────┐\n");
        report.append("│                                  COURSE GRADES                                      │\n");
        report.append("├──────────┬───────────────────────────┬─────────┬───────┬────────┬────────┬─────────┤\n");
        report.append(String.format("│ %-8s │ %-25s │ %-7s │ %-5s │ %-6s │ %-6s │ %-7s │\n",
            "Code", "Course Name", "Credits", "Score", "Grade", "Point", "Status"));
        report.append("├──────────┼───────────────────────────┼─────────┼───────┼────────┼────────┼─────────┤\n");
        
        double totalPoints = 0;
        int totalCourses = 0;
        for (Grade grade : grades) {
            Course course = grade.getCourse();
            if (course != null) {
                String status = grade.getScore() >= 40 ? "PASS" : "FAIL";
                String statusSymbol = status.equals("PASS") ? "✓" : "✗";
                
                report.append(String.format("│ %-8s │ %-25s │ %-7d │ %-5.1f │ %-6s │ %-6.1f │ %-5s %-1s │\n",
                    course.getCourseCode(),
                    truncate(course.getCourseName(), 23),
                    course.getCredits(),
                    grade.getScore(),
                    grade.getLetterGrade(),
                    grade.getGradePoint(),
                    statusSymbol,
                    status
                ));
                totalPoints += grade.getGradePoint() * course.getCredits();
                totalCourses++;
            }
        }
        report.append("└──────────┴───────────────────────────┴─────────┴───────┴────────┴────────┴─────────┘\n\n");
        
        // Grade Distribution Chart
        report.append("┌──────────────────────────────────────────────────────────┐\n");
        report.append("│                     GRADE DISTRIBUTION                   │\n");
        report.append("├──────────────────────────────────────────────────────────┤\n");
        
        int countA = 0, countB = 0, countC = 0, countD = 0, countF = 0;
        for (Grade grade : grades) {
            switch (grade.getLetterGrade()) {
                case "A": countA++; break;
                case "B": countB++; break;
                case "C": countC++; break;
                case "D": countD++; break;
                case "F": countF++; break;
            }
        }
        
        int[] counts = {countA, countB, countC, countD, countF};
        String[] gradesLabel = {"A", "B", "C", "D", "F"};
        String[] bars = {"██████████", "████████", "██████", "████", "██"};
        
        for (int i = 0; i < 5; i++) {
            if (counts[i] > 0) {
                double percentage = (counts[i] * 100.0) / totalCourses;
                report.append(String.format("│ %s: %2d (%5.1f%%) %-40s │\n",
                    gradesLabel[i], counts[i], percentage, bars[i].substring(0, Math.min(bars[i].length(), (int)(percentage/2.5)))));
            } else {
                report.append(String.format("│ %s: %2d (%5.1f%%)                                     │\n",
                    gradesLabel[i], counts[i], 0.0));
            }
        }
        report.append("└──────────────────────────────────────────────────────────┘\n\n");
        
        // Footer
        report.append("╔══════════════════════════════════════════════════════════╗\n");
        report.append(String.format("║ Generated: %-44s ║\n", new java.util.Date()));
        report.append("║ University Academic System - Official Transcript         ║\n");
        report.append("╚══════════════════════════════════════════════════════════╝\n");
        
        return report.toString();
    }
    
    private String truncate(String text, int maxLength) {
        if (text == null) return "";
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }
    
    private void exportReportToFile() {
        if (currentReport.isEmpty()) {
            showNotification("No report to export. Generate a transcript first.", WARNING_COLOR);
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser() {
            @Override
            protected JDialog createDialog(Component parent) throws HeadlessException {
                JDialog dialog = super.createDialog(parent);
                dialog.setIconImage(null);
                return dialog;
            }
        };
        fileChooser.setDialogTitle("📁 Export Transcript Report");
        fileChooser.setSelectedFile(new File(currentStudent.getName().replaceAll("\\s+", "_") + "_Transcript.txt"));
        
        // Set file filter for text files
        FileNameExtensionFilter filter = new FileNameExtensionFilter(
            "Text Files (*.txt)", "txt");
        fileChooser.setFileFilter(filter);
        
        // Show save dialog
        int userSelection = fileChooser.showSaveDialog(this);
        
        if (userSelection == JFileChooser.APPROVE_OPTION) {
            File fileToSave = fileChooser.getSelectedFile();
            
            // Ensure .txt extension
            if (!fileToSave.getName().toLowerCase().endsWith(".txt")) {
                fileToSave = new File(fileToSave.getAbsolutePath() + ".txt");
            }
            
            // Check if file exists and confirm overwrite
            if (fileToSave.exists()) {
                int confirm = JOptionPane.showConfirmDialog(this,
                    "File already exists. Overwrite?", "Confirm Overwrite",
                    JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileToSave))) {
                writer.write(currentReport);
                writer.flush();
                
                showNotification("✅ Report exported successfully!", SUCCESS_COLOR);
                statusLabel.setText("📤 Report exported: " + fileToSave.getName());
                
            } catch (IOException e) {
                showNotification("❌ Error exporting report: " + e.getMessage(), DANGER_COLOR);
                statusLabel.setText("❌ Export failed");
            }
        }
    }
    
    private void printReport() {
        if (currentReport.isEmpty()) {
            showNotification("No report to print. Generate a transcript first.", WARNING_COLOR);
            return;
        }
        
        try {
            reportTextArea.print();
            showNotification("✅ Report sent to printer!", SUCCESS_COLOR);
        } catch (Exception e) {
            showNotification("❌ Error printing report: " + e.getMessage(), DANGER_COLOR);
        }
    }
    
    private void showNotification(String message, Color color) {
        JDialog notification = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "", true);
        notification.setUndecorated(true);
        notification.setSize(350, 60);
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
    
    public void refreshData() {
        loadStudentData();
        reportTextArea.setText("");
        currentReport = "";
        exportButton.setEnabled(false);
        printButton.setEnabled(false);
        statusLabel.setText("🔄 Data refreshed. Select a student to generate transcript.");
        showNotification("Report data refreshed successfully!", INFO_COLOR);
    }
}