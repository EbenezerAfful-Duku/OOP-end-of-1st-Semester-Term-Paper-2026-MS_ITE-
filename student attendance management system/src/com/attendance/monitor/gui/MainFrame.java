package com.attendance.monitor.gui;

import com.attendance.monitor.exception.InvalidInputException;
import com.attendance.monitor.formatter.AttendanceFormatter;
import com.attendance.monitor.formatter.OfficialAttendanceFormatter;
import com.attendance.monitor.formatter.SummaryAttendanceFormatter;
import com.attendance.monitor.model.AttendanceRecord;
import com.attendance.monitor.model.AttendanceStatus;
import com.attendance.monitor.model.ClassGroup;
import com.attendance.monitor.model.Student;
import com.attendance.monitor.service.AttendanceService;
import com.attendance.monitor.service.AuthService;
import com.attendance.monitor.service.ReportService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class MainFrame extends JFrame {
    private final AuthService authService = new AuthService();
    private final AttendanceService attendanceService = new AttendanceService();
    private final ReportService reportService = new ReportService(attendanceService);
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    private DefaultTableModel studentModel;
    private DefaultTableModel recordModel;
    private DefaultTableModel markStudentModel;
    private JTable studentTable;
    private JTable markStudentTable;
    private JTextField selectedStudentField;
    private JComboBox<ClassGroup> studentClassCombo;
    private JComboBox<ClassGroup> markClassCombo;
    private JComboBox<Student> markStudentCombo;
    private JTextArea profileArea;
    private JTextArea reportArea;
    private JRadioButton officialRadio;

    public MainFrame() {
        super("Student Attendance Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);
        root.add(buildLogin(), "login");
        root.add(buildWorkspace(), "workspace");
        setContentPane(root);
        cards.show(root, "login");
    }

    private JPanel buildLogin() {
        JPanel page = AppTheme.page();
        page.setLayout(new GridBagLayout());
        JPanel box = new JPanel(new GridBagLayout());
        box.setBackground(Color.WHITE);
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(219, 229, 238)),
                BorderFactory.createEmptyBorder(34, 44, 34, 44)));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        JLabel title = AppTheme.title("Student Attendance Management System");
        title.setHorizontalAlignment(SwingConstants.CENTER);
        box.add(title, gbc);
        gbc.gridy++;
        JLabel sub = AppTheme.muted("Teacher login for class attendance management and reports");
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        sub.setBorder(BorderFactory.createEmptyBorder(8, 0, 24, 0));
        box.add(sub, gbc);

        JTextField username = new JTextField("teacher", 24);
        JPasswordField pin = new JPasswordField("0404", 24);
        styleInput(username);
        styleInput(pin);
        gbc.gridy++;
        box.add(labeled("Username", username), gbc);
        gbc.gridy++;
        box.add(Box.createVerticalStrut(10), gbc);
        gbc.gridy++;
        box.add(labeled("PIN", pin), gbc);
        gbc.gridy++;
        box.add(Box.createVerticalStrut(18), gbc);
        JButton login = AppTheme.primaryButton("Login to Attendance Desk");
        login.setFont(new Font("Segoe UI", Font.BOLD, 16));
        login.addActionListener(event -> {
            try {
                authService.login(username.getText(), new String(pin.getPassword()));
                refreshAll();
                cards.show(root, "workspace");
            } catch (InvalidInputException ex) {
                showError(ex.getMessage());
            }
        });
        gbc.gridy++;
        box.add(login, gbc);
        page.add(box);
        return page;
    }

    private JPanel buildWorkspace() {
        JPanel page = new JPanel(new BorderLayout());
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.PRIMARY_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        JLabel title = new JLabel("Attendance Management Desk");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        JLabel sub = new JLabel("Register classes, manage attendance, and review student attendance rates");
        sub.setForeground(new Color(226, 236, 247));
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JPanel stack = new JPanel(new GridLayout(2, 1));
        stack.setOpaque(false);
        stack.add(title);
        stack.add(sub);
        JButton logout = AppTheme.warningButton("Logout");
        logout.addActionListener(event -> cards.show(root, "login"));
        header.add(stack, BorderLayout.WEST);
        header.add(logout, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.addTab("Student Register", buildRegisterTab());
        tabs.addTab("Mark Attendance", buildMarkTab());
        tabs.addTab("Reports", buildReportsTab());

        page.add(header, BorderLayout.NORTH);
        page.add(tabs, BorderLayout.CENTER);
        return page;
    }

    private JPanel buildRegisterTab() {
        JPanel panel = AppTheme.page();
        panel.setLayout(new BorderLayout(12, 12));
        studentModel = new DefaultTableModel(new Object[] { "Student ID", "Name", "Class", "Teacher", "Guardian", "Rate" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(studentModel);
        configureTable(studentTable);
        panel.add(tablePanel("Student Register", studentTable), BorderLayout.CENTER);

        JPanel forms = new JPanel(new GridLayout(1, 2, 16, 0));
        forms.setOpaque(false);
        forms.add(buildClassForm());
        forms.add(buildStudentForm());
        panel.add(forms, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildClassForm() {
        JPanel panel = whitePanel("Add Class");
        JPanel form = new JPanel(new GridLayout(3, 1, 8, 8));
        form.setOpaque(false);
        JTextField code = new JTextField();
        JTextField name = new JTextField();
        JTextField teacher = new JTextField();
        JTextField[] fields = { code, name, teacher };
        for (JTextField field : fields) {
            styleInput(field);
        }
        form.add(labeled("Class Code", code));
        form.add(labeled("Class Name", name));
        form.add(labeled("Class Teacher", teacher));
        JButton save = AppTheme.accentButton("Save Class");
        save.addActionListener(event -> {
            try {
                attendanceService.addClassGroup(code.getText(), name.getText(), teacher.getText());
                clear(fields);
                refreshAll();
                JOptionPane.showMessageDialog(this, "Class saved.");
            } catch (InvalidInputException ex) {
                showError(ex.getMessage());
            }
        });
        panel.add(form, BorderLayout.CENTER);
        panel.add(save, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildStudentForm() {
        JPanel panel = whitePanel("Add Student");
        JPanel form = new JPanel(new GridLayout(5, 1, 8, 8));
        form.setOpaque(false);
        JTextField id = new JTextField();
        JTextField name = new JTextField();
        JTextField contact = new JTextField();
        studentClassCombo = new JComboBox<>();
        JTextField guardian = new JTextField();
        JTextField[] fields = { id, name, contact, guardian };
        for (JTextField field : fields) {
            styleInput(field);
        }
        styleCombo(studentClassCombo);
        form.add(labeled("Student ID", id));
        form.add(labeled("Full Name", name));
        form.add(labeled("Contact", contact));
        form.add(labeledComponent("Class", studentClassCombo));
        form.add(labeled("Guardian", guardian));
        JButton save = AppTheme.accentButton("Save Student");
        save.addActionListener(event -> {
            try {
                ClassGroup classGroup = (ClassGroup) studentClassCombo.getSelectedItem();
                if (classGroup == null) {
                    throw new InvalidInputException("Select a class before saving the student.");
                }
                attendanceService.addStudent(id.getText(), name.getText(), contact.getText(), classGroup.getCode(), guardian.getText());
                clear(fields);
                refreshAll();
                JOptionPane.showMessageDialog(this, "Student saved.");
            } catch (InvalidInputException ex) {
                showError(ex.getMessage());
            }
        });
        panel.add(form, BorderLayout.CENTER);
        panel.add(save, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildMarkTab() {
        JPanel panel = AppTheme.page();
        panel.setLayout(new BorderLayout(12, 12));
        recordModel = new DefaultTableModel(new Object[] { "Record ID", "Date", "Student", "Class", "Status", "Remarks" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable recordTable = new JTable(recordModel);
        configureTable(recordTable);
        markStudentModel = new DefaultTableModel(new Object[] { "Student ID", "Name", "Guardian", "Attendance Rate" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        markStudentTable = new JTable(markStudentModel);
        configureTable(markStudentTable);

        JPanel form = whitePanel("Select Class and Mark Attendance");
        JPanel fields = new JPanel(new GridLayout(2, 1, 0, 10));
        fields.setOpaque(false);
        JPanel selectorRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        selectorRow.setOpaque(false);
        JPanel markRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        markRow.setOpaque(false);
        markClassCombo = new JComboBox<>();
        markStudentCombo = new JComboBox<>();
        selectedStudentField = new JTextField(10);
        JTextField date = new JTextField(LocalDate.now().toString(), 12);
        JComboBox<AttendanceStatus> status = new JComboBox<>(AttendanceStatus.values());
        JTextField remarks = new JTextField("On time", 18);
        styleCombo(markClassCombo);
        styleCombo(markStudentCombo);
        styleInput(selectedStudentField);
        selectedStudentField.setEditable(false);
        styleInput(date);
        styleInput(remarks);
        markClassCombo.addActionListener(event -> refreshMarkStudentCombo());
        markStudentCombo.addActionListener(event -> {
            Student selected = (Student) markStudentCombo.getSelectedItem();
            if (selected != null) {
                selectedStudentField.setText(selected.getId());
                selectMarkStudentRow(selected.getId());
            }
        });
        markStudentTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                int row = markStudentTable.getSelectedRow();
                if (row >= 0) {
                    String studentId = markStudentModel.getValueAt(row, 0).toString();
                    selectMarkStudentCombo(studentId);
                }
            }
        });
        JButton mark = AppTheme.accentButton("Mark Attendance");
        mark.addActionListener(event -> {
            try {
                Student selected = (Student) markStudentCombo.getSelectedItem();
                if (selected == null) {
                    throw new InvalidInputException("Select a class and student before marking attendance.");
                }
                AttendanceRecord record = attendanceService.markAttendance(selected.getId(),
                        LocalDate.parse(date.getText().trim()), (AttendanceStatus) status.getSelectedItem(), remarks.getText());
                refreshAll();
                JOptionPane.showMessageDialog(this, "Attendance marked: " + record.getId());
            } catch (DateTimeParseException ex) {
                showError("Date must follow YYYY-MM-DD.");
            } catch (InvalidInputException ex) {
                showError(ex.getMessage());
            }
        });
        selectorRow.add(new JLabel("Class"));
        selectorRow.add(markClassCombo);
        selectorRow.add(new JLabel("Student"));
        selectorRow.add(markStudentCombo);
        selectorRow.add(new JLabel("Selected ID"));
        selectorRow.add(selectedStudentField);
        markRow.add(new JLabel("Date"));
        markRow.add(date);
        markRow.add(new JLabel("Status"));
        markRow.add(status);
        markRow.add(new JLabel("Remarks"));
        markRow.add(remarks);
        markRow.add(mark);
        fields.add(selectorRow);
        fields.add(markRow);
        form.add(fields, BorderLayout.CENTER);

        JPanel lists = new JPanel(new GridLayout(1, 2, 12, 0));
        lists.setOpaque(false);
        lists.add(tablePanel("Students in Selected Class", markStudentTable));
        lists.add(tablePanel("Attendance Records", recordTable));

        panel.add(form, BorderLayout.NORTH);
        panel.add(lists, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildReportsTab() {
        JPanel panel = AppTheme.page();
        panel.setLayout(new BorderLayout(12, 12));
        panel.add(AppTheme.title("Attendance Reports and Student Profile"), BorderLayout.NORTH);
        profileArea = textArea();
        reportArea = textArea();
        JPanel center = new JPanel(new GridLayout(1, 2, 12, 0));
        center.setOpaque(false);
        center.add(scrollPanel("Student Attendance Profile", profileArea));
        center.add(scrollPanel("Reports", reportArea));
        officialRadio = new JRadioButton("Official profile", true);
        JRadioButton summaryRadio = new JRadioButton("Summary profile");
        ButtonGroup group = new ButtonGroup();
        group.add(officialRadio);
        group.add(summaryRadio);
        JButton profile = AppTheme.primaryButton("Generate Profile");
        profile.addActionListener(event -> generateProfile());
        JButton daily = AppTheme.accentButton("Daily Report");
        daily.addActionListener(event -> reportArea.setText(reportService.buildDailyReport()));
        JButton classes = AppTheme.accentButton("Class Report");
        classes.addActionListener(event -> reportArea.setText(reportService.buildClassReport()));
        JButton rates = AppTheme.warningButton("Rate Report");
        rates.addActionListener(event -> reportArea.setText(reportService.buildStudentRateReport()));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        actions.add(officialRadio);
        actions.add(summaryRadio);
        actions.add(profile);
        actions.add(daily);
        actions.add(classes);
        actions.add(rates);
        panel.add(center, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void refreshAll() {
        if (studentModel != null) {
            studentModel.setRowCount(0);
            for (Student student : attendanceService.getStudents()) {
                studentModel.addRow(new Object[] {
                        student.getId(), student.getName(), student.getClassGroup().getName(),
                        student.getClassGroup().getTeacher(), student.getGuardianName(),
                        String.format("%.1f%%", attendanceService.attendanceRate(student.getId()))
                });
            }
        }
        if (recordModel != null) {
            recordModel.setRowCount(0);
            for (AttendanceRecord record : attendanceService.getRecords()) {
                recordModel.addRow(new Object[] {
                        record.getId(), record.getDate(), record.getStudent().getName(),
                        record.getStudent().getClassGroup().getName(), record.getStatus().getLabel(), record.getRemarks()
                });
            }
        }
        refreshClassCombos();
        if (reportArea != null) {
            reportArea.setText(reportService.buildDailyReport());
        }
    }

    private void generateProfile() {
        try {
            String studentId = selectedStudentField == null ? "" : selectedStudentField.getText();
            if ((studentId == null || studentId.trim().isEmpty()) && markStudentCombo != null) {
                Student selected = (Student) markStudentCombo.getSelectedItem();
                studentId = selected == null ? "" : selected.getId();
            }
            Student student = attendanceService.findStudent(studentId)
                    .orElseThrow(() -> new InvalidInputException("Enter or select a valid Student ID."));
            AttendanceFormatter formatter = officialRadio == null || officialRadio.isSelected()
                    ? new OfficialAttendanceFormatter()
                    : new SummaryAttendanceFormatter();
            if (profileArea != null) {
                profileArea.setText(formatter.format(student, attendanceService));
                profileArea.setCaretPosition(0);
            } else {
                JOptionPane.showMessageDialog(this, formatter.format(student, attendanceService));
            }
        } catch (InvalidInputException ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshClassCombos() {
        refreshClassCombo(studentClassCombo, null);
        String selectedCode = selectedClassCode(markClassCombo);
        refreshClassCombo(markClassCombo, selectedCode);
        refreshMarkStudentCombo();
    }

    private void refreshClassCombo(JComboBox<ClassGroup> combo, String preferredCode) {
        if (combo == null) {
            return;
        }
        String selectedCode = preferredCode == null ? selectedClassCode(combo) : preferredCode;
        combo.removeAllItems();
        ClassGroup fallback = null;
        ClassGroup selected = null;
        for (ClassGroup classGroup : attendanceService.getClasses()) {
            combo.addItem(classGroup);
            if (fallback == null) {
                fallback = classGroup;
            }
            if (selectedCode != null && classGroup.getCode().equals(selectedCode)) {
                selected = classGroup;
            }
        }
        if (selected != null) {
            combo.setSelectedItem(selected);
        } else if (fallback != null) {
            combo.setSelectedItem(fallback);
        }
    }

    private String selectedClassCode(JComboBox<ClassGroup> combo) {
        if (combo == null || combo.getSelectedItem() == null) {
            return null;
        }
        return ((ClassGroup) combo.getSelectedItem()).getCode();
    }

    private void refreshMarkStudentCombo() {
        if (markClassCombo == null || markStudentCombo == null) {
            return;
        }
        String selectedStudentId = null;
        if (markStudentCombo.getSelectedItem() instanceof Student) {
            selectedStudentId = ((Student) markStudentCombo.getSelectedItem()).getId();
        }
        ClassGroup selectedClass = (ClassGroup) markClassCombo.getSelectedItem();
        markStudentCombo.removeAllItems();
        if (markStudentModel != null) {
            markStudentModel.setRowCount(0);
        }
        if (selectedClass == null) {
            selectedStudentField.setText("");
            return;
        }
        Student fallback = null;
        Student selectedStudent = null;
        for (Student student : attendanceService.getStudents()) {
            if (student.getClassGroup().getCode().equals(selectedClass.getCode())) {
                markStudentCombo.addItem(student);
                if (markStudentModel != null) {
                    markStudentModel.addRow(new Object[] {
                            student.getId(),
                            student.getName(),
                            student.getGuardianName(),
                            String.format("%.1f%%", attendanceService.attendanceRate(student.getId()))
                    });
                }
                if (fallback == null) {
                    fallback = student;
                }
                if (selectedStudentId != null && selectedStudentId.equals(student.getId())) {
                    selectedStudent = student;
                }
            }
        }
        if (selectedStudent != null) {
            markStudentCombo.setSelectedItem(selectedStudent);
            selectMarkStudentRow(selectedStudent.getId());
        } else if (fallback != null) {
            markStudentCombo.setSelectedItem(fallback);
            selectMarkStudentRow(fallback.getId());
        } else {
            selectedStudentField.setText("");
        }
    }

    private void selectMarkStudentCombo(String studentId) {
        if (markStudentCombo == null || studentId == null) {
            return;
        }
        for (int i = 0; i < markStudentCombo.getItemCount(); i++) {
            Student student = markStudentCombo.getItemAt(i);
            if (student.getId().equals(studentId)) {
                markStudentCombo.setSelectedIndex(i);
                selectedStudentField.setText(studentId);
                return;
            }
        }
    }

    private void selectMarkStudentRow(String studentId) {
        if (markStudentTable == null || markStudentModel == null || studentId == null) {
            return;
        }
        for (int row = 0; row < markStudentModel.getRowCount(); row++) {
            if (studentId.equals(markStudentModel.getValueAt(row, 0).toString())) {
                if (markStudentTable.getSelectedRow() != row) {
                    markStudentTable.setRowSelectionInterval(row, row);
                }
                return;
            }
        }
    }

    private JPanel tablePanel(String title, JTable table) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(219, 229, 238)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        panel.add(AppTheme.section(title), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel scrollPanel(String title, JTextArea area) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panel.add(AppTheme.section(title), BorderLayout.NORTH);
        panel.add(new JScrollPane(area), BorderLayout.CENTER);
        return panel;
    }

    private JPanel whitePanel(String title) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(219, 229, 238)),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        panel.add(AppTheme.section(title), BorderLayout.NORTH);
        return panel;
    }

    private JPanel labeled(String label, JTextField field) {
        return labeledComponent(label, field);
    }

    private JPanel labeledComponent(String label, java.awt.Component field) {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setOpaque(false);
        JLabel text = new JLabel(label);
        text.setFont(new Font("Segoe UI", Font.BOLD, 13));
        text.setForeground(AppTheme.TEXT);
        panel.add(text, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private JTextArea textArea() {
        JTextArea area = new JTextArea();
        area.setFont(new Font("Consolas", Font.PLAIN, 13));
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        return area;
    }

    private void styleInput(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(AppTheme.TEXT);
        AppTheme.soften(field);
    }

    private void styleCombo(JComboBox<?> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setForeground(AppTheme.TEXT);
        combo.setBackground(Color.WHITE);
        AppTheme.soften(combo);
    }

    private void configureTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
    }

    private void clear(JTextField[] fields) {
        for (JTextField field : fields) {
            field.setText("");
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation", JOptionPane.ERROR_MESSAGE);
    }

    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new MainFrame().setVisible(true);
        });
    }
}
