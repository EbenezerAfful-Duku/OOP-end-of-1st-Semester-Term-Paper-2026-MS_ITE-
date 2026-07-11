package com.attendance.monitor.service;

import com.attendance.monitor.exception.InvalidInputException;

public class AuthService {
    public void login(String username, String pin) throws InvalidInputException {
        if (username == null || username.trim().isEmpty()) {
            throw new InvalidInputException("Enter teacher username.");
        }
        if (pin == null || pin.trim().isEmpty()) {
            throw new InvalidInputException("Enter teacher PIN.");
        }
        if (!"teacher".equalsIgnoreCase(username.trim()) || !"0404".equals(pin.trim())) {
            throw new InvalidInputException("Invalid login. Use teacher / 0404.");
        }
    }
}
