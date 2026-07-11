package com.attendance.monitor.formatter;

import com.attendance.monitor.model.Student;
import com.attendance.monitor.service.AttendanceService;

public interface AttendanceFormatter {
    String format(Student student, AttendanceService service);
}
