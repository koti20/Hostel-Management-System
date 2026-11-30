package com.hostel.controller;

import com.hostel.dto.HostelStudentDTO;
import com.hostel.service.HostelService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/hostel-students")
public class HostelController {

    private final HostelService service;

    public HostelController(HostelService service) {
        this.service = service;
    }

    // StudentAdd - POST - 201
    @PostMapping
    public ResponseEntity<HostelStudentDTO> addStudent(@Valid @RequestBody HostelStudentDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addStudent(dto));
    }

    // StudentDisplay - GET - 200
    @GetMapping
    public ResponseEntity<List<HostelStudentDTO>> getAllStudents() {
        return ResponseEntity.ok(service.getAllStudents());
    }

    // StudentGetById - GET - 200
    @GetMapping("/{id}")
    public ResponseEntity<HostelStudentDTO> getStudentById(@PathVariable Integer id) {
        return ResponseEntity.ok(service.getStudentById(id));
    }

    // StudentUpdate - PUT - 200
    @PutMapping("/{id}")
    public ResponseEntity<HostelStudentDTO> updateStudent(@PathVariable Integer id,
                                                          @Valid @RequestBody HostelStudentDTO dto) {
        return ResponseEntity.ok(service.updateStudent(id, dto));
    }

    // StudentDelete - DELETE - 204
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Integer id) {
        service.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    // Rep: Pending - GET - 200
    @GetMapping("/reports/pending-fees")
    public ResponseEntity<List<HostelStudentDTO>> pendingFeesReport() {
        return ResponseEntity.ok(service.getStudentsWithPendingFees());
    }

    // Rep: Room - GET - 200   (?roomNo=A-101)
    @GetMapping("/reports/room")
    public ResponseEntity<List<HostelStudentDTO>> roomReport(@RequestParam("roomNo") String roomNo) {
        return ResponseEntity.ok(service.getStudentsByRoom(roomNo.toUpperCase()));
    }

    // Rep: DateRange - GET - 200   (?start=2025-01-01&end=2025-12-31)
    @GetMapping("/reports/admissions")
    public ResponseEntity<List<HostelStudentDTO>> admissionsReport(
            @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(service.getAdmissionsBetween(start, end));
    }
}
