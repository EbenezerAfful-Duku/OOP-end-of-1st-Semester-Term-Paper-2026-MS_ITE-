package com.attendance.monitor.service;

import com.attendance.monitor.model.AttendanceRecord;
import com.attendance.monitor.model.AttendanceStatus;
import com.attendance.monitor.model.ClassGroup;
import com.attendance.monitor.model.Student;

public class ReportService {
    private final AttendanceService attendanceService;

    public ReportService(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    public String buildDailyReport() {
        StringBuilder report = new StringBuilder();
        report.append("STUDENT ATTENDANCE DAILY REPORT\n");
        report.append("===============================\n\n");
        report.append("Total records: ").append(attendanceService.getRecords().size()).append('\n');
        report.append("Present: ").append(attendanceService.countByStatus(AttendanceStatus.PRESENT)).append('\n');
        report.append("Late: ").append(attendanceService.countByStatus(AttendanceStatus.LATE)).append('\n');
        report.append("Absent: ").append(attendanceService.countByStatus(AttendanceStatus.ABSENT)).append('\n');
        report.append("Excused: ").append(attendanceService.countByStatus(AttendanceStatus.EXCUSED)).append("\n\n");
        for (AttendanceRecord record : attendanceService.getRecords()) {
            report.append(record.getDate()).append(" | ")
                    .append(record.getStudent().getId()).append(" | ")
                    .append(record.getStudent().getName()).append(" | ")
                    .append(record.getStatus().getLabel()).append(" | ")
                    .append(record.getRemarks()).append('\n');
        }
        return report.toString();
    }

    public String buildClassReport() {
        StringBuilder report = new StringBuilder();
        report.append("CLASS ATTENDANCE SUMMARY\n");
        report.append("========================\n\n");
        for (ClassGroup classGroup : attendanceService.getClasses()) {
            int studentCount = 0;
            for (Student student : attendanceService.getStudents()) {
                if (student.getClassGroup().getCode().equals(classGroup.getCode())) {
                    studentCount++;
                }
            }
            report.append(classGroup.getCode()).append(" | ")
                    .append(classGroup.getName()).append(" | Teacher: ")
                    .append(classGroup.getTeacher()).append(" | Students: ")
                    .append(studentCount).append('\n');
        }
        return report.toString();
    }

    public String buildStudentRateReport() {
        StringBuilder report = new StringBuilder();
        report.append("STUDENT ATTENDANCE RATE REPORT\n");
        report.append("==============================\n\n");
        for (Student student : attendanceService.getStudents()) {
            report.append(student.getId()).append(" | ")
                    .append(student.getName()).append(" | ")
                    .append(student.getClassGroup().getName()).append(" | Rate: ")
                    .append(String.format("%.1f%%", attendanceService.attendanceRate(student.getId()))).append('\n');
        }
        return report.toString();
    }
}
