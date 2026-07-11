package com.attendance.monitor.model;

import com.attendance.monitor.exception.InvalidInputException;

public class Student extends Person {
    private final ClassGroup classGroup;
    private final String guardianName;

    public Student(String id, String name, String contact, ClassGroup classGroup, String guardianName)
            throws InvalidInputException {
        super(id, name, contact);
        if (classGroup == null) {
            throw new InvalidInputException("Class group is required.");
        }
        if (blank(guardianName)) {
            throw new InvalidInputException("Guardian name is required.");
        }
        this.classGroup = classGroup;
        this.guardianName = guardianName.trim();
    }

    public ClassGroup getClassGroup() {
        return classGroup;
    }

    public String getGuardianName() {
        return guardianName;
    }

    @Override
    public String getRole() {
        return "Student";
    }

    @Override
    public String toString() {
        return getId() + " - " + getName();
    }
}
