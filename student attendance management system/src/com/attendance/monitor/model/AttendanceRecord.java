package com.attendance.monitor.model;

import com.attendance.monitor.exception.InvalidInputException;

import java.time.LocalDate;

public class AttendanceRecord {
    private final String id;
    private final Student student;
    private final LocalDate date;
    private final AttendanceStatus status;
    private final String remarks;

    public AttendanceRecord(String id, Student student, LocalDate date, AttendanceStatus status, String remarks)
            throws InvalidInputException {
        if (isBlank(id)) {
            throw new InvalidInputException("Attendance record ID is required.");
        }
        if (student == null) {
            throw new InvalidInputException("Student is required.");
        }
        if (date == null) {
            throw new InvalidInputException("Date is required.");
        }
        if (status == null) {
            throw new InvalidInputException("Attendance status is required.");
        }
        this.id = id.trim();
        this.student = student;
        this.date = date;
        this.status = status;
        this.remarks = remarks == null ? "" : remarks.trim();
    }

    public boolean countsAsPresent() {
        return status == AttendanceStatus.PRESENT || status == AttendanceStatus.LATE || status == AttendanceStatus.EXCUSED;
    }

    public String getId() {
        return id;
    }

    public Student getStudent() {
        return student;
    }

    public LocalDate getDate() {
        return date;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public String getRemarks() {
        return remarks;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
