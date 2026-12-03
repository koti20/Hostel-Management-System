package com.hostel.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class RootController {

    @GetMapping("/health")
    public Map<String, String> root() {
        return Map.of(
                "service", "Hostel Management System",
                "status", "UP",
                "students", "/api/v1/hostel-students");
    }
}
