package com.attendance.monitor;

import com.attendance.monitor.formatter.OfficialAttendanceFormatter;
import com.attendance.monitor.model.AttendanceRecord;
import com.attendance.monitor.model.AttendanceStatus;
import com.attendance.monitor.model.Student;
import com.attendance.monitor.service.AttendanceService;

import java.time.LocalDate;

public class TestHarness {
    public static void main(String[] args) throws Exception {
        AttendanceService service = new AttendanceService();
        AttendanceRecord record = service.markAttendance("SAM-2002", LocalDate.of(2026, 7, 8),
                AttendanceStatus.PRESENT, "Back in class");
        Student student = service.findStudent("SAM-2001").orElseThrow();

        System.out.println("Marked record: " + record.getId());
        System.out.println("Student: " + student.getName());
        System.out.println("Class: " + student.getClassGroup().getName());
        System.out.printf("Attendance rate: %.1f%%%n", service.attendanceRate(student.getId()));
        System.out.println(new OfficialAttendanceFormatter().format(student, service).split("\\n")[0]);
    }
}
