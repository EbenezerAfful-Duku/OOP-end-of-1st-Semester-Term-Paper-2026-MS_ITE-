package com.attendance.monitor.service;

import com.attendance.monitor.exception.InvalidInputException;
import com.attendance.monitor.model.AttendanceRecord;
import com.attendance.monitor.model.AttendanceStatus;
import com.attendance.monitor.model.ClassGroup;
import com.attendance.monitor.model.Student;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class AttendanceService {
    private final List<ClassGroup> classes = new ArrayList<>();
    private final List<Student> students = new ArrayList<>();
    private final List<AttendanceRecord> records = new ArrayList<>();
    private int recordSequence = 7008;

    public AttendanceService() {
        seedData();
    }

    public List<ClassGroup> getClasses() {
        return Collections.unmodifiableList(classes);
    }

    public List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }

    public List<AttendanceRecord> getRecords() {
        return Collections.unmodifiableList(records);
    }

    public ClassGroup addClassGroup(String code, String name, String teacher) throws InvalidInputException {
        if (findClass(code).isPresent()) {
            throw new InvalidInputException("Class code already exists.");
        }
        ClassGroup classGroup = new ClassGroup(code, name, teacher);
        classes.add(classGroup);
        return classGroup;
    }

    public Student addStudent(String id, String name, String contact, String classCode, String guardian)
            throws InvalidInputException {
        if (findStudent(id).isPresent()) {
            throw new InvalidInputException("Student ID already exists.");
        }
        ClassGroup classGroup = findClass(classCode)
                .orElseThrow(() -> new InvalidInputException("Class code was not found."));
        Student student = new Student(id, name, contact, classGroup, guardian);
        students.add(student);
        return student;
    }

    public AttendanceRecord markAttendance(String studentId, LocalDate date, AttendanceStatus status, String remarks)
            throws InvalidInputException {
        Student student = findStudent(studentId)
                .orElseThrow(() -> new InvalidInputException("Student ID was not found."));
        for (AttendanceRecord record : records) {
            if (record.getStudent().getId().equalsIgnoreCase(studentId.trim()) && record.getDate().equals(date)) {
                throw new InvalidInputException("Attendance has already been marked for this student on this date.");
            }
        }
        AttendanceRecord record = new AttendanceRecord("ATT-" + recordSequence++, student, date, status, remarks);
        records.add(record);
        return record;
    }

    public Optional<Student> findStudent(String id) {
        if (id == null) {
            return Optional.empty();
        }
        for (Student student : students) {
            if (student.getId().equalsIgnoreCase(id.trim())) {
                return Optional.of(student);
            }
        }
        return Optional.empty();
    }

    public Optional<ClassGroup> findClass(String code) {
        if (code == null) {
            return Optional.empty();
        }
        for (ClassGroup classGroup : classes) {
            if (classGroup.getCode().equalsIgnoreCase(code.trim())) {
                return Optional.of(classGroup);
            }
        }
        return Optional.empty();
    }

    public List<AttendanceRecord> recordsForStudent(String studentId) {
        List<AttendanceRecord> matches = new ArrayList<>();
        for (AttendanceRecord record : records) {
            if (record.getStudent().getId().equalsIgnoreCase(studentId)) {
                matches.add(record);
            }
        }
        return matches;
    }

    public double attendanceRate(String studentId) {
        List<AttendanceRecord> matches = recordsForStudent(studentId);
        if (matches.isEmpty()) {
            return 0.0;
        }
        int present = 0;
        for (AttendanceRecord record : matches) {
            if (record.countsAsPresent()) {
                present++;
            }
        }
        return ((double) present / matches.size()) * 100.0;
    }

    public int countByStatus(AttendanceStatus status) {
        int count = 0;
        for (AttendanceRecord record : records) {
            if (record.getStatus() == status) {
                count++;
            }
        }
        return count;
    }

    private void seedData() {
        try {
            addClassGroup("SCI4", "Applied Science Level 400", "Dr. Samuel Ofori");
            addClassGroup("BUS3", "Business Administration Level 300", "Mrs. Lydia Ansah");
            addClassGroup("MED2", "Media Studies Level 200", "Mr. Kofi Agyenim");

            addStudent("SAM-2001", "Maame Efua Koomson", "efua.koomson@example.com", "SCI4", "Mr. Koomson");
            addStudent("SAM-2002", "Isaac Yeboah Danquah", "isaac.danquah@example.com", "SCI4", "Mrs. Danquah");
            addStudent("SAM-2003", "Ruth Abena Mireku", "ruth.mireku@example.com", "BUS3", "Ms. Mireku");
            addStudent("SAM-2004", "Kweku Owusu Appiah", "kweku.appiah@example.com", "MED2", "Mr. Appiah");

            markAttendance("SAM-2001", LocalDate.of(2026, 7, 6), AttendanceStatus.PRESENT, "Morning session");
            markAttendance("SAM-2001", LocalDate.of(2026, 7, 7), AttendanceStatus.LATE, "Reported after roll call");
            markAttendance("SAM-2002", LocalDate.of(2026, 7, 6), AttendanceStatus.EXCUSED, "Approved clinic visit");
            markAttendance("SAM-2003", LocalDate.of(2026, 7, 6), AttendanceStatus.ABSENT, "Guardian informed");
            markAttendance("SAM-2004", LocalDate.of(2026, 7, 6), AttendanceStatus.PRESENT, "On time");
        } catch (InvalidInputException ex) {
            throw new IllegalStateException("Seed data failed: " + ex.getMessage(), ex);
        }
    }
}
