package com.attendance.monitor.formatter;

import com.attendance.monitor.model.AttendanceRecord;
import com.attendance.monitor.model.Student;
import com.attendance.monitor.service.AttendanceService;

import java.time.LocalDate;

public class OfficialAttendanceFormatter implements AttendanceFormatter {
    @Override
    public String format(Student student, AttendanceService service) {
        StringBuilder builder = new StringBuilder();
        builder.append("OFFICIAL STUDENT ATTENDANCE PROFILE\n");
        builder.append("===================================\n\n");
        builder.append("Generated On: ").append(LocalDate.now()).append("\n\n");
        builder.append("Student ID: ").append(student.getId()).append('\n');
        builder.append("Name: ").append(student.getName()).append('\n');
        builder.append("Class: ").append(student.getClassGroup().getName()).append('\n');
        builder.append("Class Teacher: ").append(student.getClassGroup().getTeacher()).append('\n');
        builder.append("Guardian: ").append(student.getGuardianName()).append('\n');
        builder.append(String.format("Attendance Rate: %.1f%%\n\n", service.attendanceRate(student.getId())));
        builder.append("Records\n");
        for (AttendanceRecord record : service.recordsForStudent(student.getId())) {
            builder.append(record.getDate()).append(" - ")
                    .append(record.getStatus().getLabel()).append(" - ")
                    .append(record.getRemarks()).append('\n');
        }
        return builder.toString();
    }
}
