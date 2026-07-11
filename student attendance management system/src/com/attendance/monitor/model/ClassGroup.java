package com.attendance.monitor.model;

import com.attendance.monitor.exception.InvalidInputException;

public class ClassGroup {
    private final String code;
    private final String name;
    private final String teacher;

    public ClassGroup(String code, String name, String teacher) throws InvalidInputException {
        if (isBlank(code)) {
            throw new InvalidInputException("Class code is required.");
        }
        if (isBlank(name)) {
            throw new InvalidInputException("Class name is required.");
        }
        if (isBlank(teacher)) {
            throw new InvalidInputException("Class teacher is required.");
        }
        this.code = code.trim();
        this.name = name.trim();
        this.teacher = teacher.trim();
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getTeacher() {
        return teacher;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}
