import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.*;
import java.io.FileWriter;
import java.io.IOException;

public class Dashboard extends JFrame {
    private JTabbedPane tabbedPane;
    private AuthManager authManager;
    private dbConnect db;
    private Connection conn;
	
	// Card layouts (view separation)
	private CardLayout studentCardLayout;
	private JPanel studentCardPanel;
	private CardLayout courseCardLayout;
	private JPanel courseCardPanel;
	private CardLayout attendanceCardLayout;
	private JPanel attendanceCardPanel;
	
	// Attendance components
	private JTextField attStudentIdField, attDateField, attRemarksField;
	private JComboBox<String> attStatusCombo;
	private JTable attendanceTable;
	private DefaultTableModel attendanceTableModel;

	// Analytics components
	private JTable analyticsTable;
	private DefaultTableModel analyticsTableModel;
    
    // Student Management components
    private JTextField stdIdField, stdFirstNameField, stdLastNameField, stdMajorField;
    private JTextField stdPhoneField, stdGpaField, stdDobField, stdEmailField;
    private JTable studentTable;
    private DefaultTableModel studentTableModel;
    
    // Course Management components
    private JTextField courseIdField, courseNameField, courseCodeField;
    private JTextField instructorField, creditsField, capacityField;
    private JTable courseTable;
    private DefaultTableModel courseTableModel;
    
    // Admin Panel components
    private JTextField newUsernameField, newPasswordField, newEmailField;
    private JComboBox<String> roleComboBox;
    private JTable userTable;
    private DefaultTableModel userTableModel;
    
    public Dashboard(AuthManager authManager) {
        this.authManager = authManager;
        this.db = new dbConnect();
        
        try {
            this.conn = db.getConnection();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database connection failed!", "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
		
		// Create optional tables if they don't exist (attendance)
		ensureOptionalSchema();
        
        initializeGUI();
        loadStudentData();
        loadCourseData();
        if (authManager.isAdmin()) {
            loadUserData();
        }
    }
    
    private void initializeGUI() {
        setTitle("Student Management System - Dashboard (" + 
            authManager.getCurrentUser() + " - " + authManager.getCurrentRole() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
		
		// Modern Look & Feel (Nimbus if available)
		try {
			for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
				if ("Nimbus".equals(info.getName())) {
					UIManager.setLookAndFeel(info.getClassName());
					break;
				}
			}
		} catch (Exception ignore) {
			// Keep default if Nimbus is unavailable
		}
        
        // Menu Bar
        JMenuBar menuBar = new JMenuBar();
        
        JMenu fileMenu = new JMenu("File");
        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.addActionListener(e -> logout());
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        
        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
        
        // Tabbed Pane
        tabbedPane = new JTabbedPane();
        
        // Student Management Tab
        tabbedPane.addTab("Students", createStudentPanel());
        
        // Course Management Tab - only for admin and teacher
        if (authManager.isAdmin() || "teacher".equals(authManager.getCurrentRole())) {
            tabbedPane.addTab("Courses", createCoursePanel());
        }
        
        // Admin Panel - only for admin
        if (authManager.isAdmin()) {
            tabbedPane.addTab("Admin", createAdminPanel());
        }
        
        // Analytics Tab - admin and teacher
        if (authManager.isAdmin() || "teacher".equals(authManager.getCurrentRole())) {
            tabbedPane.addTab("Analytics", createAnalyticsPanel());
        }
        
        // Attendance Tab - admin and teacher
        if (authManager.isAdmin() || "teacher".equals(authManager.getCurrentRole())) {
            tabbedPane.addTab("Attendance", createAttendancePanel());
        }
        
        add(tabbedPane);
    }
    
    private JPanel createStudentPanel() {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        studentCardLayout = new CardLayout();
        studentCardPanel = new JPanel(studentCardLayout);

        // Form View (standalone)
        JPanel formView = new JPanel();
        formView.setLayout(new BoxLayout(formView, BoxLayout.Y_AXIS));
        formView.setBorder(new TitledBorder("Student Information"));

        String[] labels = {"Student ID:", "First Name:", "Last Name:", "Email:",
                "Phone:", "Major:", "GPA:", "Date of Birth:"};
        JTextField[] fields = {stdIdField = new JTextField(),
                stdFirstNameField = new JTextField(),
                stdLastNameField = new JTextField(),
                stdEmailField = new JTextField(),
                stdPhoneField = new JTextField(),
                stdMajorField = new JTextField(),
                stdGpaField = new JTextField(),
                stdDobField = new JTextField()};

        for (int i = 0; i < labels.length; i++) {
            JPanel fieldPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JLabel label = new JLabel(labels[i]);
            label.setPreferredSize(new Dimension(120, 25));
            fields[i].setPreferredSize(new Dimension(260, 25));
            fieldPanel.add(label);
            fieldPanel.add(fields[i]);
            formView.add(fieldPanel);
        }

		// Form buttons
        JPanel formButtons = new JPanel(new FlowLayout());
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JButton viewRecordsBtn = new JButton("View Records");

        boolean isStudent = "student".equals(authManager.getCurrentRole());
        addBtn.setEnabled(!isStudent && authManager.isAdmin());
        updateBtn.setEnabled(!isStudent && (authManager.isAdmin() || "teacher".equals(authManager.getCurrentRole())));
        deleteBtn.setEnabled(authManager.isAdmin());
        addBtn.addActionListener(e -> addStudent());
        updateBtn.addActionListener(e -> updateStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        clearBtn.addActionListener(e -> clearStudentForm());
        viewRecordsBtn.addActionListener(e -> { loadStudentData(); studentCardLayout.show(studentCardPanel, "list"); });

        formButtons.add(addBtn);
        formButtons.add(updateBtn);
        formButtons.add(deleteBtn);
        formButtons.add(clearBtn);
        formButtons.add(viewRecordsBtn);
        formView.add(Box.createVerticalStrut(10));
        formView.add(formButtons);

        // List View (separate page)
        JPanel listView = new JPanel(new BorderLayout(10, 10));
        JPanel listToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton backToFormBtn = new JButton("Back to Form");
        JButton searchBtn = new JButton("Search");
        JButton refreshBtn = new JButton("Refresh");
        JButton exportCsvBtn = new JButton("Export CSV");
        JButton editSelectedBtn = new JButton("Edit Selected");

        backToFormBtn.addActionListener(e -> studentCardLayout.show(studentCardPanel, "form"));
        searchBtn.addActionListener(e -> searchStudent());
        refreshBtn.addActionListener(e -> loadStudentData());
        exportCsvBtn.addActionListener(e -> exportTableToCSV(studentTable));
        editSelectedBtn.addActionListener(e -> {
            int row = studentTable.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a record to edit first.");
                return;
            }
            loadSelectedStudent();
            studentCardLayout.show(studentCardPanel, "form");
        });

        listToolbar.add(backToFormBtn);
        listToolbar.add(searchBtn);
        listToolbar.add(refreshBtn);
        listToolbar.add(exportCsvBtn);
        listToolbar.add(editSelectedBtn);
        listView.add(listToolbar, BorderLayout.NORTH);

        studentTableModel = new DefaultTableModel();
        studentTable = new JTable(studentTableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScrollPane = new JScrollPane(studentTable);
        tableScrollPane.setBorder(new TitledBorder("Student Records"));
        listView.add(tableScrollPane, BorderLayout.CENTER);

        // Assemble cards
        studentCardPanel.add(formView, "form");
        studentCardPanel.add(listView, "list");
        container.add(studentCardPanel, BorderLayout.CENTER);

        // Default to form view
        studentCardLayout.show(studentCardPanel, "form");
        return container;
    }
    
    private JPanel createCoursePanel() {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        courseCardLayout = new CardLayout();
        courseCardPanel = new JPanel(courseCardLayout);

        // Form View
        JPanel formView = new JPanel();
        formView.setLayout(new BoxLayout(formView, BoxLayout.Y_AXIS));
        formView.setBorder(new TitledBorder("Course Information"));

        String[] labels = {"Course ID:", "Course Name:", "Course Code:",
                "Instructor:", "Credits:", "Capacity:"};
        JTextField[] fields = {courseIdField = new JTextField(),
                courseNameField = new JTextField(),
                courseCodeField = new JTextField(),
                instructorField = new JTextField(),
                creditsField = new JTextField(),
                capacityField = new JTextField()};

        for (int i = 0; i < labels.length; i++) {
            JPanel fieldPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JLabel label = new JLabel(labels[i]);
            label.setPreferredSize(new Dimension(120, 25));
            fields[i].setPreferredSize(new Dimension(220, 25));
            fieldPanel.add(label);
            fieldPanel.add(fields[i]);
            formView.add(fieldPanel);
        }

        JPanel formButtons = new JPanel(new FlowLayout());
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton clearBtn = new JButton("Clear");
        JButton viewRecordsBtn = new JButton("View Records");

        boolean canManageCourses = authManager.isAdmin() || "teacher".equals(authManager.getCurrentRole());
        addBtn.setEnabled(canManageCourses);
        updateBtn.setEnabled(canManageCourses);
        deleteBtn.setEnabled(authManager.isAdmin());
        if (canManageCourses) addBtn.addActionListener(e -> addCourse());
        if (canManageCourses) updateBtn.addActionListener(e -> updateCourse());
        if (authManager.isAdmin()) deleteBtn.addActionListener(e -> deleteCourse());
        clearBtn.addActionListener(e -> clearCourseForm());
        viewRecordsBtn.addActionListener(e -> { loadCourseData(); courseCardLayout.show(courseCardPanel, "list"); });

        formButtons.add(addBtn);
        formButtons.add(updateBtn);
        formButtons.add(deleteBtn);
        formButtons.add(clearBtn);
        formButtons.add(viewRecordsBtn);
        formView.add(Box.createVerticalStrut(10));
        formView.add(formButtons);

        // List View
        JPanel listView = new JPanel(new BorderLayout(10, 10));
        JPanel listToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton backToFormBtn = new JButton("Back to Form");
        JButton refreshBtn = new JButton("Refresh");
        JButton exportCsvBtn = new JButton("Export CSV");
        JButton editSelectedBtn = new JButton("Edit Selected");

        backToFormBtn.addActionListener(e -> courseCardLayout.show(courseCardPanel, "form"));
        refreshBtn.addActionListener(e -> loadCourseData());
        exportCsvBtn.addActionListener(e -> exportTableToCSV(courseTable));
        editSelectedBtn.addActionListener(e -> { int row = courseTable.getSelectedRow(); if (row == -1) { JOptionPane.showMessageDialog(this, "Select a record to edit first."); return; } loadSelectedCourse(); courseCardLayout.show(courseCardPanel, "form"); });

        listToolbar.add(backToFormBtn);
        listToolbar.add(refreshBtn);
        listToolbar.add(exportCsvBtn);
        listToolbar.add(editSelectedBtn);
        listView.add(listToolbar, BorderLayout.NORTH);

        courseTableModel = new DefaultTableModel();
        courseTable = new JTable(courseTableModel);
        courseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScrollPane = new JScrollPane(courseTable);
        tableScrollPane.setBorder(new TitledBorder("Course Records"));
        listView.add(tableScrollPane, BorderLayout.CENTER);

        courseCardPanel.add(formView, "form");
        courseCardPanel.add(listView, "list");
        container.add(courseCardPanel, BorderLayout.CENTER);
        courseCardLayout.show(courseCardPanel, "form");

        return container;
    }

	private JPanel createAnalyticsPanel() {
		JPanel panel = new JPanel(new BorderLayout(10, 10));
		panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		
		analyticsTableModel = new DefaultTableModel();
		analyticsTable = new JTable(analyticsTableModel);
		JScrollPane scrollPane = new JScrollPane(analyticsTable);
		scrollPane.setBorder(new TitledBorder("GPA by Major"));
		panel.add(scrollPane, BorderLayout.CENTER);
		
		JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
		JButton refreshBtn = new JButton("Refresh Analytics");
		refreshBtn.addActionListener(e -> loadAnalytics());
		topPanel.add(refreshBtn);
		panel.add(topPanel, BorderLayout.NORTH);
		
		loadAnalytics();
		return panel;
	}

    private JPanel createAttendancePanel() {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        attendanceCardLayout = new CardLayout();
        attendanceCardPanel = new JPanel(attendanceCardLayout);

        // Form View
        JPanel formView = new JPanel();
        formView.setLayout(new BoxLayout(formView, BoxLayout.Y_AXIS));
        formView.setBorder(new TitledBorder("Attendance Entry"));

        String[] labels = {"Student ID:", "Date (YYYY-MM-DD):", "Status:", "Remarks:"};
        JComponent[] fields = {attStudentIdField = new JTextField(),
                attDateField = new JTextField(),
                attStatusCombo = new JComboBox<>(new String[]{"Present", "Absent", "Late"}),
                attRemarksField = new JTextField()};

        for (int i = 0; i < labels.length; i++) {
            JPanel fieldPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JLabel label = new JLabel(labels[i]);
            label.setPreferredSize(new Dimension(150, 25));
            fields[i].setPreferredSize(new Dimension(220, 25));
            fieldPanel.add(label);
            fieldPanel.add(fields[i]);
            formView.add(fieldPanel);
        }

        JPanel formButtons = new JPanel(new FlowLayout());
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton backToRecordsBtn = new JButton("View Records");

        boolean canManageAttendance = authManager.isAdmin() || "teacher".equals(authManager.getCurrentRole());
        addBtn.setEnabled(canManageAttendance);
        updateBtn.setEnabled(canManageAttendance);
        deleteBtn.setEnabled(authManager.isAdmin());
        if (canManageAttendance) addBtn.addActionListener(e -> addAttendance());
        if (canManageAttendance) updateBtn.addActionListener(e -> updateAttendance());
        if (authManager.isAdmin()) deleteBtn.addActionListener(e -> deleteAttendance());
        backToRecordsBtn.addActionListener(e -> { loadAttendanceData(); attendanceCardLayout.show(attendanceCardPanel, "list"); });

        formButtons.add(addBtn);
        formButtons.add(updateBtn);
        formButtons.add(deleteBtn);
        formButtons.add(backToRecordsBtn);
        formView.add(Box.createVerticalStrut(10));
        formView.add(formButtons);

        // List View
        JPanel listView = new JPanel(new BorderLayout(10, 10));
        JPanel listToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton backToFormBtn = new JButton("Back to Form");
        JButton refreshBtn = new JButton("Refresh");
        JButton editSelectedBtn = new JButton("Edit Selected");

        backToFormBtn.addActionListener(e -> attendanceCardLayout.show(attendanceCardPanel, "form"));
        refreshBtn.addActionListener(e -> loadAttendanceData());
        editSelectedBtn.addActionListener(e -> { int row = attendanceTable.getSelectedRow(); if (row == -1) { JOptionPane.showMessageDialog(this, "Select a record to edit first."); return; } loadSelectedAttendance(); attendanceCardLayout.show(attendanceCardPanel, "form"); });

        listToolbar.add(backToFormBtn);
        listToolbar.add(refreshBtn);
        listToolbar.add(editSelectedBtn);
        listView.add(listToolbar, BorderLayout.NORTH);

        attendanceTableModel = new DefaultTableModel();
        attendanceTable = new JTable(attendanceTableModel);
        attendanceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScrollPane = new JScrollPane(attendanceTable);
        tableScrollPane.setBorder(new TitledBorder("Attendance Records"));
        listView.add(tableScrollPane, BorderLayout.CENTER);

        attendanceCardPanel.add(formView, "form");
        attendanceCardPanel.add(listView, "list");
        container.add(attendanceCardPanel, BorderLayout.CENTER);
        attendanceCardLayout.show(attendanceCardPanel, "form");

        return container;
    }
    
    private JPanel createAdminPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBorder(new TitledBorder("User Management"));
        formPanel.setPreferredSize(new Dimension(300, 0));
        
        String[] labels = {"Username:", "Password:", "Email:", "Role:"};
        JComponent[] fields = {newUsernameField = new JTextField(),
                                newPasswordField = new JTextField(),
                                newEmailField = new JTextField(),
                                roleComboBox = new JComboBox<>(new String[]{"admin", "teacher", "student"})};
        
        for (int i = 0; i < labels.length; i++) {
            JPanel fieldPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JLabel label = new JLabel(labels[i]);
            label.setPreferredSize(new Dimension(80, 25));
            fields[i].setPreferredSize(new Dimension(150, 25));
            fieldPanel.add(label);
            fieldPanel.add(fields[i]);
            formPanel.add(fieldPanel);
        }
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addUserBtn = new JButton("Add User");
        JButton deleteUserBtn = new JButton("Delete");
        JButton refreshUserBtn = new JButton("Refresh");
        
        addUserBtn.addActionListener(e -> addUser());
        deleteUserBtn.addActionListener(e -> deleteUser());
        refreshUserBtn.addActionListener(e -> loadUserData());
        
        buttonPanel.add(addUserBtn);
        buttonPanel.add(deleteUserBtn);
        buttonPanel.add(refreshUserBtn);
        
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(buttonPanel);
        
        userTableModel = new DefaultTableModel();
        userTable = new JTable(userTableModel);
        
        JScrollPane tableScrollPane = new JScrollPane(userTable);
        tableScrollPane.setBorder(new TitledBorder("User Records"));
        
        mainPanel.add(formPanel, BorderLayout.WEST);
        mainPanel.add(tableScrollPane, BorderLayout.CENTER);
        
        return mainPanel;
    }
    
    // Student CRUD methods
    private void addStudent() {
        try {
            String sql = "INSERT INTO students (student_id, first_name, last_name, email, phone, major, gpa, date_of_birth) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, stdIdField.getText());
            pstmt.setString(2, stdFirstNameField.getText());
            pstmt.setString(3, stdLastNameField.getText());
            pstmt.setString(4, stdEmailField.getText());
            pstmt.setString(5, stdPhoneField.getText());
            pstmt.setString(6, stdMajorField.getText());
            pstmt.setString(7, stdGpaField.getText());
            pstmt.setString(8, stdDobField.getText());
            
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Student added successfully!");
                clearStudentForm();
                loadStudentData();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateStudent() {
        try {
            String sql = "UPDATE students SET first_name=?, last_name=?, email=?, phone=?, major=?, gpa=?, date_of_birth=? WHERE student_id=?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, stdFirstNameField.getText());
            pstmt.setString(2, stdLastNameField.getText());
            pstmt.setString(3, stdEmailField.getText());
            pstmt.setString(4, stdPhoneField.getText());
            pstmt.setString(5, stdMajorField.getText());
            pstmt.setString(6, stdGpaField.getText());
            pstmt.setString(7, stdDobField.getText());
            pstmt.setString(8, stdIdField.getText());
            
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, "Student updated successfully!");
                loadStudentData();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteStudent() {
        int row = studentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to delete!", 
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this student?", "Confirm Delete", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String studentId = studentTableModel.getValueAt(row, 0).toString();
                String sql = "DELETE FROM students WHERE student_id=?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, studentId);
                
                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Student deleted successfully!");
                    loadStudentData();
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void searchStudent() {
        String searchTerm = JOptionPane.showInputDialog(this, "Enter student ID or name:");
        if (searchTerm == null) return;
        
        try {
            String sql = "SELECT * FROM students WHERE student_id LIKE ? OR first_name LIKE ? OR last_name LIKE ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            String pattern = "%" + searchTerm + "%";
            pstmt.setString(1, pattern);
            pstmt.setString(2, pattern);
            pstmt.setString(3, pattern);
            
            ResultSet rs = pstmt.executeQuery();
            populateStudentTable(rs);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadStudentData() {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT student_id, first_name, last_name, email, phone, major, gpa, date_of_birth FROM students");
            populateStudentTable(rs);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void populateStudentTable(ResultSet rs) throws SQLException {
        studentTableModel.setRowCount(0);
        String[] columns = {"ID", "First Name", "Last Name", "Email", "Phone", "Major", "GPA", "Date of Birth"};
        studentTableModel.setColumnIdentifiers(columns);
        
        while (rs.next()) {
            Object[] row = {
                rs.getString("student_id"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("major"),
                rs.getDouble("gpa"),
                rs.getString("date_of_birth")
            };
            studentTableModel.addRow(row);
        }
    }
    
    private void loadSelectedStudent() {
        int row = studentTable.getSelectedRow();
        if (row != -1) {
            stdIdField.setText(studentTableModel.getValueAt(row, 0).toString());
            stdFirstNameField.setText(studentTableModel.getValueAt(row, 1).toString());
            stdLastNameField.setText(studentTableModel.getValueAt(row, 2).toString());
            stdEmailField.setText(studentTableModel.getValueAt(row, 3).toString());
            stdPhoneField.setText(studentTableModel.getValueAt(row, 4).toString());
            stdMajorField.setText(studentTableModel.getValueAt(row, 5).toString());
            stdGpaField.setText(studentTableModel.getValueAt(row, 6).toString());
            stdDobField.setText(studentTableModel.getValueAt(row, 7).toString());
        }
    }
    
    private void clearStudentForm() {
        stdIdField.setText("");
        stdFirstNameField.setText("");
        stdLastNameField.setText("");
        stdEmailField.setText("");
        stdPhoneField.setText("");
        stdMajorField.setText("");
        stdGpaField.setText("");
        stdDobField.setText("");
    }
    
    // Course CRUD methods (similar structure)
    private void addCourse() {
        try {
            String sql = "INSERT INTO courses (course_id, course_name, course_code, instructor, credits, max_capacity) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, courseIdField.getText());
            pstmt.setString(2, courseNameField.getText());
            pstmt.setString(3, courseCodeField.getText());
            pstmt.setString(4, instructorField.getText());
            pstmt.setString(5, creditsField.getText());
            pstmt.setString(6, capacityField.getText());
            
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Course added successfully!");
            clearCourseForm();
            loadCourseData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateCourse() {
        try {
            String sql = "UPDATE courses SET course_name=?, course_code=?, instructor=?, credits=?, max_capacity=? WHERE course_id=?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, courseNameField.getText());
            pstmt.setString(2, courseCodeField.getText());
            pstmt.setString(3, instructorField.getText());
            pstmt.setString(4, creditsField.getText());
            pstmt.setString(5, capacityField.getText());
            pstmt.setString(6, courseIdField.getText());
            
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Course updated successfully!");
            loadCourseData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteCourse() {
        int row = courseTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a course to delete!", 
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this course?", "Confirm Delete", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String courseId = courseTableModel.getValueAt(row, 0).toString();
                String sql = "DELETE FROM courses WHERE course_id=?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, courseId);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "Course deleted successfully!");
                loadCourseData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void loadCourseData() {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM courses");
            courseTableModel.setRowCount(0);
            String[] columns = {"Course ID", "Course Name", "Course Code", "Instructor", "Credits", "Capacity"};
            courseTableModel.setColumnIdentifiers(columns);
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("course_id"),
                    rs.getString("course_name"),
                    rs.getString("course_code"),
                    rs.getString("instructor"),
                    rs.getInt("credits"),
                    rs.getInt("max_capacity")
                };
                courseTableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }

	// (loadAnalytics is defined later in the file)

	// Attendance CRUD
	private void loadAttendanceData() {
		try {
			Statement stmt = conn.createStatement();
			ResultSet rs = stmt.executeQuery("SELECT attendance_id, student_id, date, status, remarks FROM attendance ORDER BY date DESC");
			attendanceTableModel.setRowCount(0);
			String[] cols = {"ID", "Student ID", "Date", "Status", "Remarks"};
			attendanceTableModel.setColumnIdentifiers(cols);
			while (rs.next()) {
				Object[] row = {
					rs.getInt("attendance_id"), rs.getString("student_id"), rs.getString("date"),
					rs.getString("status"), rs.getString("remarks")
				};
				attendanceTableModel.addRow(row);
			}
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", 
				JOptionPane.ERROR_MESSAGE);
		}
	}

	private void addAttendance() {
		try {
			String sql = "INSERT INTO attendance (student_id, date, status, remarks) VALUES (?, ?, ?, ?)";
			PreparedStatement pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, attStudentIdField.getText());
			pstmt.setString(2, attDateField.getText());
			pstmt.setString(3, attStatusCombo.getSelectedItem().toString());
			pstmt.setString(4, attRemarksField.getText());
			pstmt.executeUpdate();
			JOptionPane.showMessageDialog(this, "Attendance added!");
			loadAttendanceData();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", 
				JOptionPane.ERROR_MESSAGE);
		}
	}

	private void updateAttendance() {
		int row = attendanceTable.getSelectedRow();
		if (row == -1) {
			JOptionPane.showMessageDialog(this, "Select a record to update!", "No Selection", JOptionPane.WARNING_MESSAGE);
			return;
		}
		try {
			int id = Integer.parseInt(attendanceTableModel.getValueAt(row, 0).toString());
			String sql = "UPDATE attendance SET student_id=?, date=?, status=?, remarks=? WHERE attendance_id=?";
			PreparedStatement pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, attStudentIdField.getText());
			pstmt.setString(2, attDateField.getText());
			pstmt.setString(3, attStatusCombo.getSelectedItem().toString());
			pstmt.setString(4, attRemarksField.getText());
			pstmt.setInt(5, id);
			pstmt.executeUpdate();
			JOptionPane.showMessageDialog(this, "Attendance updated!");
			loadAttendanceData();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", 
				JOptionPane.ERROR_MESSAGE);
		}
	}

	private void deleteAttendance() {
		int row = attendanceTable.getSelectedRow();
		if (row == -1) {
			JOptionPane.showMessageDialog(this, "Select a record to delete!", "No Selection", JOptionPane.WARNING_MESSAGE);
			return;
		}
		int confirm = JOptionPane.showConfirmDialog(this, "Delete selected record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
		if (confirm != JOptionPane.YES_OPTION) return;
		try {
			int id = Integer.parseInt(attendanceTableModel.getValueAt(row, 0).toString());
			PreparedStatement pstmt = conn.prepareStatement("DELETE FROM attendance WHERE attendance_id=?");
			pstmt.setInt(1, id);
			pstmt.executeUpdate();
			JOptionPane.showMessageDialog(this, "Attendance deleted!");
			loadAttendanceData();
		} catch (SQLException e) {
			JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", 
				JOptionPane.ERROR_MESSAGE);
		}
	}

	private void loadSelectedAttendance() {
		int row = attendanceTable.getSelectedRow();
		if (row != -1) {
			attStudentIdField.setText(attendanceTableModel.getValueAt(row, 1).toString());
			attDateField.setText(attendanceTableModel.getValueAt(row, 2).toString());
			attStatusCombo.setSelectedItem(attendanceTableModel.getValueAt(row, 3).toString());
			attRemarksField.setText(attendanceTableModel.getValueAt(row, 4).toString());
		}
	}

	// Utilities
	private void exportTableToCSV(JTable table) {
		JFileChooser chooser = new JFileChooser();
		chooser.setDialogTitle("Save as CSV");
		int userSelection = chooser.showSaveDialog(this);
		if (userSelection != JFileChooser.APPROVE_OPTION) return;
		
		try (FileWriter csv = new FileWriter(chooser.getSelectedFile().getAbsolutePath())) {
			DefaultTableModel model = (DefaultTableModel) table.getModel();
			int colCount = model.getColumnCount();
			int rowCount = model.getRowCount();
			// Header
			for (int c = 0; c < colCount; c++) {
				csv.append(model.getColumnName(c));
				if (c < colCount - 1) csv.append(',');
			}
			csv.append('\n');
			// Rows
			for (int r = 0; r < rowCount; r++) {
				for (int c = 0; c < colCount; c++) {
					Object val = model.getValueAt(r, c);
					csv.append(val == null ? "" : val.toString().replaceAll(",", " "));
					if (c < colCount - 1) csv.append(',');
				}
				csv.append('\n');
			}
			JOptionPane.showMessageDialog(this, "Exported successfully.");
		} catch (IOException ex) {
			JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
		}
	}

    private void ensureOptionalSchema() {
		try (Statement stmt = conn.createStatement()) {
			stmt.executeUpdate(
				"CREATE TABLE IF NOT EXISTS attendance (" +
				"attendance_id INT PRIMARY KEY AUTO_INCREMENT, " +
				"student_id VARCHAR(20) NOT NULL, " +
				"date DATE NOT NULL, " +
				"status VARCHAR(20) NOT NULL, " +
				"remarks VARCHAR(255), " +
				"FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE" +
				")");
		} catch (SQLException e) {
			// Silently ignore; table may be created later via schema import
		}
    }
    
    private void loadAnalytics() {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT major AS Major, COUNT(*) AS Students, ROUND(AVG(gpa),2) AS Avg_GPA, " +
                "MIN(gpa) AS Min_GPA, MAX(gpa) AS Max_GPA FROM students GROUP BY major ORDER BY Avg_GPA DESC");
            analyticsTableModel.setRowCount(0);
            String[] cols = {"Major", "Students", "Avg GPA", "Min GPA", "Max GPA"};
            analyticsTableModel.setColumnIdentifiers(cols);
            while (rs.next()) {
                Object[] row = {
                    rs.getString("Major"), rs.getInt("Students"), rs.getDouble("Avg_GPA"),
                    rs.getDouble("Min_GPA"), rs.getDouble("Max_GPA")
                };
                analyticsTableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void loadSelectedCourse() {
        int row = courseTable.getSelectedRow();
        if (row != -1) {
            courseIdField.setText(courseTableModel.getValueAt(row, 0).toString());
            courseNameField.setText(courseTableModel.getValueAt(row, 1).toString());
            courseCodeField.setText(courseTableModel.getValueAt(row, 2).toString());
            instructorField.setText(courseTableModel.getValueAt(row, 3).toString());
            creditsField.setText(courseTableModel.getValueAt(row, 4).toString());
            capacityField.setText(courseTableModel.getValueAt(row, 5).toString());
        }
    }
    
    private void clearCourseForm() {
        courseIdField.setText("");
        courseNameField.setText("");
        courseCodeField.setText("");
        instructorField.setText("");
        creditsField.setText("");
        capacityField.setText("");
    }
    
    // User management methods
    private void addUser() {
        try {
            String sql = "INSERT INTO users (username, password, email, role) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, newUsernameField.getText());
            pstmt.setString(2, newPasswordField.getText());
            pstmt.setString(3, newEmailField.getText());
            pstmt.setString(4, roleComboBox.getSelectedItem().toString());
            
            pstmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "User added successfully!");
            clearUserForm();
            loadUserData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteUser() {
        int row = userTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user to delete!", 
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to delete this user?", "Confirm Delete", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                int userId = Integer.parseInt(userTableModel.getValueAt(row, 0).toString());
                String sql = "DELETE FROM users WHERE user_id=?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, userId);
                pstmt.executeUpdate();
                JOptionPane.showMessageDialog(this, "User deleted successfully!");
                loadUserData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void loadUserData() {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT user_id, username, email, role FROM users");
            userTableModel.setRowCount(0);
            String[] columns = {"User ID", "Username", "Email", "Role"};
            userTableModel.setColumnIdentifiers(columns);
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getString("role")
                };
                userTableModel.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Database Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void clearUserForm() {
        newUsernameField.setText("");
        newPasswordField.setText("");
        newEmailField.setText("");
        roleComboBox.setSelectedIndex(0);
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to logout?", "Confirm Logout", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            authManager.logout();
            dispose();
            new LoginWindow(role -> {
                new Dashboard(authManager);
            });
        }
    }
}

