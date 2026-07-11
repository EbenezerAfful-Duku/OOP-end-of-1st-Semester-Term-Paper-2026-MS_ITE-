package com.attendance.monitor.formatter;

import com.attendance.monitor.model.Student;
import com.attendance.monitor.service.AttendanceService;

public class SummaryAttendanceFormatter implements AttendanceFormatter {
    @Override
    public String format(Student student, AttendanceService service) {
        return "ATTENDANCE SUMMARY\n"
                + "Student: " + student.getName() + "\n"
                + "Class: " + student.getClassGroup().getName() + "\n"
                + String.format("Attendance Rate: %.1f%%\n", service.attendanceRate(student.getId()));
    }
}
