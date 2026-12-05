package com.studentmanagement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.function.Consumer;

public class Main extends JFrame {
    // STUDENTS: matches students table: id, Name, Email, Phone, Course, Semester, City, Cgpa
    private final JTextField sId = field(7), sName = field(14), sEmail = field(14),
            sPhone = field(12), sCourse = field(12), sSemester = field(5),
            sCity = field(10), sCgpa = field(5);
    private final DefaultTableModel studentsModel = model("ID", "Name", "Email", "Phone", "Course", "Semester", "City", "CGPA");
    private final JTable studentsTable = new JTable(studentsModel);

    // ATTENDANCE: matches attendance_id, student_id, Name, Subject, Total_classes,
    // Attended_classes, Attendance_percentage
    private final JTextField aStudentId = field(7), aSubject = field(12),
            aTotal = field(6), aAttended = field(6);
    private final DefaultTableModel attendanceModel = model("Record ID", "Student ID", "Name", "Subject",
            "Total Classes", "Attended Classes", "Attendance %");
    private final JTable attendanceTable = new JTable(attendanceModel);

    // MARKS: matches Id, Name, Subject, Internal_marks, External_marks, Total_marks.
    // In this database, marks.Id stores the student's ID.
    private final JTextField mStudentId = field(7), mSubject = field(12),
            mInternal = field(6), mExternal = field(6);
    private final DefaultTableModel marksModel = model("Student ID", "Name", "Subject",
            "Internal Marks", "External Marks", "Total Marks");
    private final JTable marksTable = new JTable(marksModel);

    public Main() {
        super("Student Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 700);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Students", studentsPanel());
        tabs.addTab("Attendance", attendancePanel());
        tabs.addTab("Marks", marksPanel());
        setContentPane(tabs);
    }

    private JPanel studentsPanel() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Student Details"));
        GridBagConstraints c = constraints();
        addField(form, c, 0, 0, "Student ID:", sId);
        addField(form, c, 2, 0, "Name:", sName);
        addField(form, c, 0, 1, "Email:", sEmail);
        addField(form, c, 2, 1, "Phone:", sPhone);
        addField(form, c, 0, 2, "Course:", sCourse);
        addField(form, c, 2, 2, "Semester:", sSemester);
        addField(form, c, 0, 3, "City:", sCity);
        addField(form, c, 2, 3, "CGPA:", sCgpa);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(button("Add Student", this::addStudent));
        buttons.add(button("Update Student", this::updateStudent));
        buttons.add(button("Delete Student", this::deleteStudent));
        buttons.add(button("Search Student", this::searchStudent));
        buttons.add(button("View Students", this::loadStudents));
        buttons.add(button("Clear", this::clearStudentFields));

        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        root.add(top, BorderLayout.NORTH);
        root.add(new JScrollPane(studentsTable), BorderLayout.CENTER);
        return root;
    }

    private JPanel attendancePanel() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 12));
        form.setBorder(BorderFactory.createTitledBorder("Attendance Details"));
        form.add(new JLabel("Student ID:")); form.add(aStudentId);
        form.add(new JLabel("Subject:")); form.add(aSubject);
        form.add(new JLabel("Total classes:")); form.add(aTotal);
        form.add(new JLabel("Attended:")); form.add(aAttended);
        form.add(button("Add Attendance", this::addAttendance));
        form.add(button("View Attendance", this::loadAttendance));
        form.add(button("Clear", this::clearAttendanceFields));
        root.add(form, BorderLayout.NORTH);
        root.add(new JScrollPane(attendanceTable), BorderLayout.CENTER);
        return root;
    }

    private JPanel marksPanel() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 12));
        form.setBorder(BorderFactory.createTitledBorder("Marks Details"));
        form.add(new JLabel("Student ID:")); form.add(mStudentId);
        form.add(new JLabel("Subject:")); form.add(mSubject);
        form.add(new JLabel("Internal:")); form.add(mInternal);
        form.add(new JLabel("External:")); form.add(mExternal);
        form.add(button("Add Marks", this::addMarks));
        form.add(button("View Marks", this::loadMarks));
        form.add(button("Clear", this::clearMarksFields));
        root.add(form, BorderLayout.NORTH);
        root.add(new JScrollPane(marksTable), BorderLayout.CENTER);
        return root;
    }

    private void addStudent() {
        Integer id = number(sId, "Enter Student ID as a whole number.");
        Integer semester = number(sSemester, "Enter semester as a whole number.");
        Double cgpa = decimal(sCgpa, "Enter a valid CGPA.");
        if (id == null || semester == null || cgpa == null) return;
        if (!required(sName, "Enter student name.") || !required(sEmail, "Enter email.")
                || !required(sPhone, "Enter phone.") || !required(sCourse, "Enter course.")
                || !required(sCity, "Enter city.")) return;
        if (cgpa < 0 || cgpa > 10) { message("CGPA must be between 0 and 10."); return; }

        String sql = "INSERT INTO students (id, Name, Email, Phone, Course, Semester, City, Cgpa) VALUES (?,?,?,?,?,?,?,?)";
        executeUpdate(sql, ps -> {
            ps.setInt(1, id); ps.setString(2, sName.getText().trim());
            ps.setString(3, sEmail.getText().trim()); ps.setString(4, sPhone.getText().trim());
            ps.setString(5, sCourse.getText().trim()); ps.setInt(6, semester);
            ps.setString(7, sCity.getText().trim()); ps.setDouble(8, cgpa);
        }, "Student added successfully.");
    }

    private void updateStudent() {
        Integer id = number(sId, "Enter Student ID.");
        Integer semester = number(sSemester, "Enter semester.");
        Double cgpa = decimal(sCgpa, "Enter a valid CGPA.");
        if (id == null || semester == null || cgpa == null) return;
        if (!required(sName, "Enter student name.") || !required(sEmail, "Enter email.")
                || !required(sPhone, "Enter phone.") || !required(sCourse, "Enter course.")
                || !required(sCity, "Enter city.")) return;
        if (cgpa < 0 || cgpa > 10) { message("CGPA must be between 0 and 10."); return; }
        String sql = "UPDATE students SET Name=?, Email=?, Phone=?, Course=?, Semester=?, City=?, Cgpa=? WHERE id=?";
        executeUpdate(sql, ps -> {
            ps.setString(1, sName.getText().trim()); ps.setString(2, sEmail.getText().trim());
            ps.setString(3, sPhone.getText().trim()); ps.setString(4, sCourse.getText().trim());
            ps.setInt(5, semester); ps.setString(6, sCity.getText().trim());
            ps.setDouble(7, cgpa); ps.setInt(8, id);
        }, "Student update command completed. Use View Students to check the table.");
    }

    private void deleteStudent() {
        Integer id = number(sId, "Enter Student ID to delete.");
        if (id == null) return;
        if (JOptionPane.showConfirmDialog(this, "Delete student ID " + id + "?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        executeUpdate("DELETE FROM students WHERE id=?", ps -> ps.setInt(1, id), "Delete command completed.");
    }

    private void searchStudent() {
        Integer id = number(sId, "Enter Student ID to search.");
        if (id == null) return;
        String sql = "SELECT id, Name, Email, Phone, Course, Semester, City, Cgpa FROM students WHERE id=?";
        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) { message("No student found with ID " + id); return; }
                sId.setText(rs.getString("id")); sName.setText(rs.getString("Name"));
                sEmail.setText(rs.getString("Email")); sPhone.setText(rs.getString("Phone"));
                sCourse.setText(rs.getString("Course")); sSemester.setText(rs.getString("Semester"));
                sCity.setText(rs.getString("City")); sCgpa.setText(rs.getString("Cgpa"));
            }
        } catch (SQLException ex) { showError(ex); }
    }

    private void loadStudents() {
        studentsModel.setRowCount(0);
        String sql = "SELECT id, Name, Email, Phone, Course, Semester, City, Cgpa FROM students ORDER BY id";
        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) studentsModel.addRow(new Object[]{
                    rs.getInt("id"), rs.getString("Name"), rs.getString("Email"), rs.getString("Phone"),
                    rs.getString("Course"), rs.getInt("Semester"), rs.getString("City"), rs.getBigDecimal("Cgpa")
            });
        } catch (SQLException ex) { showError(ex); }
    }

    private void addAttendance() {
        Integer sid = number(aStudentId, "Enter a valid Student ID.");
        Integer total = number(aTotal, "Enter total classes as a whole number.");
        Integer attended = number(aAttended, "Enter attended classes as a whole number.");
        if (sid == null || total == null || attended == null) return;
        if (!required(aSubject, "Enter subject.")) return;
        if (total <= 0 || attended < 0 || attended > total) {
            message("Classes must satisfy: total > 0 and 0 <= attended <= total."); return;
        }
        String studentName = findStudentName(sid);
        if (studentName == null) return;
        double pct = attended * 100.0 / total;
        String sql = "INSERT INTO attendance (student_id, Name, Subject, Total_classes, Attended_classes, Attendance_percentage) VALUES (?,?,?,?,?,?)";
        executeUpdate(sql, ps -> {
            ps.setInt(1, sid); ps.setString(2, studentName); ps.setString(3, aSubject.getText().trim());
            ps.setInt(4, total); ps.setInt(5, attended); ps.setDouble(6, pct);
        }, String.format("Attendance saved: %.2f%%. Click View Attendance to display it.", pct));
    }

    private void loadAttendance() {
        attendanceModel.setRowCount(0);
        String sql = "SELECT attendance_id, student_id, Name, Subject, Total_classes, Attended_classes, Attendance_percentage FROM attendance ORDER BY attendance_id";
        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) attendanceModel.addRow(new Object[]{
                    rs.getInt("attendance_id"), rs.getInt("student_id"), rs.getString("Name"),
                    rs.getString("Subject"), rs.getInt("Total_classes"), rs.getInt("Attended_classes"),
                    rs.getBigDecimal("Attendance_percentage")
            });
        } catch (SQLException ex) { showError(ex); }
    }

    private void addMarks() {
        Integer sid = number(mStudentId, "Enter a valid Student ID.");
        Double internal = decimal(mInternal, "Enter valid internal marks.");
        Double external = decimal(mExternal, "Enter valid external marks.");
        if (sid == null || internal == null || external == null) return;
        if (!required(mSubject, "Enter subject.")) return;
        if (internal < 0 || external < 0 || internal > 100 || external > 100) {
            message("Marks must be between 0 and 100."); return;
        }
        String studentName = findStudentName(sid);
        if (studentName == null) return;
        double total = internal + external;
        String sql = "INSERT INTO marks (Id, Name, Subject, Internal_marks, External_marks, Total_marks) VALUES (?,?,?,?,?,?)";
        executeUpdate(sql, ps -> {
            ps.setInt(1, sid); ps.setString(2, studentName); ps.setString(3, mSubject.getText().trim());
            ps.setDouble(4, internal); ps.setDouble(5, external); ps.setDouble(6, total);
        }, "Marks saved. Total = " + total + ". Click View Marks to display them.");
    }

    private void loadMarks() {
        marksModel.setRowCount(0);
        String sql = "SELECT Id, Name, Subject, Internal_marks, External_marks, Total_marks FROM marks ORDER BY Id";
        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) marksModel.addRow(new Object[]{
                    rs.getInt("Id"), rs.getString("Name"), rs.getString("Subject"),
                    rs.getBigDecimal("Internal_marks"), rs.getBigDecimal("External_marks"),
                    rs.getBigDecimal("Total_marks")
            });
        } catch (SQLException ex) { showError(ex); }
    }

    private String findStudentName(int id) {
        try (Connection con = DB.getConnection();
             PreparedStatement ps = con.prepareStatement("SELECT Name FROM students WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getString(1);
                message("Student ID " + id + " does not exist. Add the student first.");
                return null;
            }
        } catch (SQLException ex) { showError(ex); return null; }
    }

    private void executeUpdate(String sql, SqlBinder binder, String successMessage) {
        try (Connection con = DB.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            binder.bind(ps);
            int changed = ps.executeUpdate();
            if (changed == 0) message("No record was changed. Check the Student ID.");
            else message(successMessage);
        } catch (SQLException ex) { showError(ex); }
    }

    private void clearStudentFields() {
        for (JTextField f : new JTextField[]{sId,sName,sEmail,sPhone,sCourse,sSemester,sCity,sCgpa}) f.setText("");
    }
    private void clearAttendanceFields() {
        for (JTextField f : new JTextField[]{aStudentId,aSubject,aTotal,aAttended}) f.setText("");
    }
    private void clearMarksFields() {
        for (JTextField f : new JTextField[]{mStudentId,mSubject,mInternal,mExternal}) f.setText("");
    }

    private static Integer number(JTextField field, String error) {
        try {
            String value = field.getText().trim();
            if (value.isEmpty()) throw new NumberFormatException();
            return Integer.valueOf(value);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, error, "Input error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }
    private static Double decimal(JTextField field, String error) {
        try {
            String value = field.getText().trim();
            if (value.isEmpty()) throw new NumberFormatException();
            return Double.valueOf(value);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(null, error, "Input error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }
    private boolean required(JTextField field, String error) {
        if (field.getText().trim().isEmpty()) { message(error); return false; }
        return true;
    }
    private void message(String text) {
        JOptionPane.showMessageDialog(this, text, "Student Management System", JOptionPane.INFORMATION_MESSAGE);
    }
    private void showError(Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
    }

    private static JTextField field(int columns) { return new JTextField(columns); }
    private static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
    }
    private static JButton button(String title, Runnable action) {
        JButton b = new JButton(title);
        b.addActionListener(e -> action.run());
        return b;
    }
    private static GridBagConstraints constraints() {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 6, 5, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        return c;
    }
    private static void addField(JPanel panel, GridBagConstraints c, int x, int y,
                                 String label, JTextField field) {
        c.gridx = x; c.gridy = y; c.weightx = 0;
        panel.add(new JLabel(label), c);
        c.gridx = x + 1; c.weightx = 1;
        panel.add(field, c);
    }

    @FunctionalInterface
    private interface SqlBinder { void bind(PreparedStatement ps) throws SQLException; }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}
